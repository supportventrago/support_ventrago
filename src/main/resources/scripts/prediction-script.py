import pandas as pd
import numpy as np
import statsmodels.api as sm
from statsmodels.tsa.stattools import adfuller
import sys, warnings

warnings.filterwarnings("ignore")

# параметры файлов
DEFAULT_DATA_FILENAME = "balance-metrics.csv"
DATA_FILENAME = sys.argv[1] if len(sys.argv) > 1 else DEFAULT_DATA_FILENAME
DEFAULT_FORECAST_FILENAME = "forecast-metrics.csv"
FORECAST_FILENAME = sys.argv[2] if len(sys.argv) > 2 else DEFAULT_FORECAST_FILENAME

# попытка подключить автоматический подбор параметров
try:
    from pmdarima import auto_arima
    USE_AUTO_ARIMA = True
except ImportError:
    USE_AUTO_ARIMA = False
    ORDER = (1, 0, 1)
    SEASONAL_ORDER = (1, 0, 0, 24)

# вспомогательные функции
def clean_outliers(series):
    median = series.median()
    mad = np.median(np.abs(series - median))
    if mad == 0:
        return series
    z = 0.6745 * (series - median) / mad
    return series.where(np.abs(z) < 3, median)

def detect_holiday_outliers(series):
    Q1 = series.quantile(0.25)
    Q3 = series.quantile(0.75)
    IQR = Q3 - Q1
    median = series.median()
    if Q3 > median * 3:
        return series > series.quantile(0.85)
    else:
        upper_bound = Q3 + 1.5 * IQR
        return series > upper_bound

def classify_forecast(curr, need):
    return "UP_BALANCE" if need > 0 else "NOTHING"

def calculate_adaptive_buffer(df_balance, total_predicted, forecast_hours):
    hist_days = min(90, len(df_balance) // 24)
    recent = df_balance.tail(hist_days * 24)
    daily_spend = recent["Spending"].resample("D").sum()
    balance_chg = recent["Value"].resample("D").last().diff()
    tops = balance_chg[balance_chg > balance_chg.quantile(0.8)]
    if len(tops) == 0:
        return 0.15
    ratios = []
    for d in tops.index:
        spend = daily_spend[d:d + pd.Timedelta(days=7)].sum()
        if spend > 0:
            r = (tops[d] - spend) / spend
            if r > 0:
                ratios.append(r)
    if len(ratios) == 0:
        return 0.15
    hist_excess = np.median(ratios)
    ta = 0.6 if forecast_hours <= 24 else 0.8 if forecast_hours <= 48 else 1.0
    return max(0.05, min(0.25, hist_excess * ta))

def calculate_weekend_premium(df_balance, start, hrs, freq_str):
    """ИСПРАВЛЕНО: добавлен параметр freq_str"""
    dates = pd.date_range(start=start, periods=hrs, freq=freq_str)
    if not any(d.dayofweek >= 5 for d in dates):
        return 1.0
    w_sp = df_balance[df_balance.index.dayofweek >= 5]["Spending"].mean()
    wd_sp = df_balance[df_balance.index.dayofweek < 5]["Spending"].mean()
    if wd_sp == 0:
        return 1.0
    return min(2.0, max(1.0, w_sp / wd_sp))

def get_seasonal_periods(freq_str):
    """Определяет количество сезонных периодов для ARIMA"""
    if freq_str is None:
        return 24

    freq_lower = freq_str.lower()
    if 'h' in freq_lower or freq_str == 'H':  # Часовые данные
        return 24
    elif '15min' in freq_lower or '15t' in freq_lower:  # 15-минутные
        return 96  # 24 часа * 4 интервала в час
    elif '30min' in freq_lower or '30t' in freq_lower:  # 30-минутные
        return 48  # 24 часа * 2 интервала в час
    elif 'min' in freq_lower or 't' in freq_lower:  # Минутные
        # Пытаемся извлечь число минут
        import re
        match = re.search(r'(\d+)', freq_str)
        if match:
            minutes = int(match.group(1))
            return 1440 // minutes  # 1440 минут в сутках
        return 60  # По умолчанию для минутных данных
    elif 'd' in freq_lower:  # Дневные данные
        return 7  # Недельная сезонность
    else:
        return 24  # По умолчанию часовая сезонность

# загружаем исторические данные баланса
df_balance = pd.read_csv(DATA_FILENAME, parse_dates=["Time"])
df_balance.columns = [c.strip() for c in df_balance.columns]
df_balance.rename(columns={"Баланс": "Value"}, inplace=True)
df_balance["Value"] = pd.to_numeric(df_balance["Value"], errors="coerce")
df_balance["RiskCoefficient"] = pd.to_numeric(df_balance["RiskCoefficient"], errors="coerce").fillna(1.0)
df_balance.set_index("Time", inplace=True)
df_balance["Value"] = clean_outliers(df_balance["Value"])

# определяем фактический шаг времени
df_balance_sorted = df_balance.sort_index()
time_deltas = df_balance_sorted.index.to_series().diff().dropna()
inferred_step = time_deltas.mode()[0]
freq_str = pd.infer_freq(df_balance_sorted.index)

# ИСПРАВЛЕНО: более надежное определение частоты
if freq_str is None:
    print("Внимание: автоопределение частоты не сработало, пытаемся вручную...")
    # Пытаемся определить частоту по наиболее частому интервалу
    most_common_delta = time_deltas.mode()[0]

    if most_common_delta == pd.Timedelta(hours=1):
        freq_str = 'H'
    elif most_common_delta == pd.Timedelta(minutes=15):
        freq_str = '15T'
    elif most_common_delta == pd.Timedelta(minutes=30):
        freq_str = '30T'
    elif most_common_delta.total_seconds() % 60 == 0:  # Минутные интервалы
        minutes = int(most_common_delta.total_seconds() / 60)
        freq_str = f'{minutes}T'
    else:
        raise ValueError(f"Не удалось определить частоту данных. Найден интервал: {most_common_delta}")

print(f"Обнаружен шаг данных: {freq_str}, {inferred_step}")

# Определяем сезонность для модели
seasonal_periods = get_seasonal_periods(freq_str)
print(f"Сезонный период для модели: {seasonal_periods}")

# вычисляем списания из изменений баланса
df_balance["Balance_Diff"] = df_balance["Value"].diff()
df_balance["Spending"] = df_balance["Balance_Diff"].clip(upper=0).abs()

# обнаруживаем аномальные траты
outlier_mask = detect_holiday_outliers(df_balance["Spending"])
print(f"Обнаружено {outlier_mask.sum()} аномальных периодов из {len(df_balance)} записей")

# заменяем аномальные значения на медиану нормальных данных
normal_median = df_balance["Spending"][~outlier_mask].median()
print(f"Заменяем аномалии на медиану: {normal_median:.0f}")
df_balance["Spending"] = df_balance["Spending"].where(~outlier_mask, normal_median)

noise_std = max(0.01, min(df_balance["Spending"].std() * 0.05, df_balance["Spending"].median() * 0.5))
df_balance["Spending"] = (df_balance["Spending"] + np.random.normal(0, noise_std, len(df_balance))).clip(lower=0)
df_balance["Spending"] = clean_outliers(df_balance["Spending"])

current_balance = df_balance["Value"].resample(freq_str).mean().dropna().iloc[-1]

# загружаем данные для прогноза
df_forecast = pd.read_csv(FORECAST_FILENAME, parse_dates=["Time"])
df_forecast.columns = [c.strip() for c in df_forecast.columns]
df_forecast["RiskCoefficient"] = pd.to_numeric(df_forecast["RiskCoefficient"], errors="coerce").fillna(1.0)
df_forecast.set_index("Time", inplace=True)
forecast_hours = len(df_forecast)
print("Данные из csv файлов успешно загружены")

# создаем признаки времени
for df in (df_balance, df_forecast):
    df["is_weekend"] = (df.index.dayofweek >= 5).astype(float)
    df["hour"] = df.index.hour.astype(float)
    df["day_of_week"] = df.index.dayofweek.astype(float)
    df["monday_after_weekend"] = (df.index.dayofweek == 0).astype(float)
    df["transition_day"] = ((df.index.dayofweek == 0) | (df.index.dayofweek == 6)).astype(float)
    df["monday_early_hours"] = ((df.index.dayofweek == 0) & df.index.hour.isin([0, 1])).astype(float) * 0.5

# агрегируем данные по фактическому шагу
agg_fields = ["Spending", "RiskCoefficient", "is_weekend", "hour", "day_of_week", "monday_after_weekend", "transition_day", "monday_early_hours"]
agg_data = {}
for col in agg_fields:
    if col == "Spending":
        agg_data[col] = df_balance[col].resample(freq_str).median()
    else:
        agg_data[col] = df_balance[col].resample(freq_str).first()
combined = pd.concat([agg_data[col] for col in agg_fields], axis=1).dropna()
for i, col in enumerate(agg_fields):
    agg_data[col] = combined.iloc[:, i]
agg_data["Spending"] = clean_outliers(agg_data["Spending"])

print("Метрики списаний были агрегированы по интервалу", freq_str)

# генерация индекса прогноза future.index
date_start = df_balance.index.max() + inferred_step
future_index = pd.date_range(start=date_start, periods=forecast_hours, freq=freq_str)
print(f"Индекс прогноза будет с {future_index[0]} по {future_index[-1]} ({forecast_hours} шагов)")

# проверяем стационарность
spending_hourly = agg_data["Spending"]
diff_was_applied = False
if spending_hourly.std() > 1e-8 and len(spending_hourly.unique()) > 1:
    try:
        if adfuller(spending_hourly)[1] >= 0.05:
            print("Ряд нестационарен, применяем разностное преобразование")
            spending_hourly = spending_hourly.diff().dropna()
            for col in agg_fields[1:]:
                agg_data[col] = agg_data[col].loc[spending_hourly.index]
            diff_was_applied = True
        else:
            print("Ряд стационарен, преобразование не требуется")
    except ValueError:
        print("Пропускаем тест стационарности")

# разделяем на train/test
split = int(len(spending_hourly) * 0.8)
train, test = spending_hourly[:split], spending_hourly[split:]
train_exog = np.column_stack([agg_data[col][:split].values for col in agg_fields[1:]])
test_exog = np.column_stack([agg_data[col][split:].values for col in agg_fields[1:]])

# ИСПРАВЛЕНО: используем динамическую сезонность
if USE_AUTO_ARIMA:
    auto = auto_arima(train, exogenous=train_exog, seasonal=True,
                      m=seasonal_periods,  # Используем вычисленную сезонность
                      suppress_warnings=True, max_p=2, max_q=2, max_P=1, max_Q=1,
                      max_order=6, information_criterion='bic')
    ORDER, SEASONAL_ORDER = auto.order, auto.seasonal_order
    print(f"Оптимальные параметры: ARIMA{ORDER} x {SEASONAL_ORDER}")
else:
    # Обновляем сезонность для ручных параметров
    SEASONAL_ORDER = (1, 0, 0, seasonal_periods)

# обучение модели
model = sm.tsa.statespace.SARIMAX(train, exog=train_exog, order=ORDER,
                                  seasonal_order=SEASONAL_ORDER,
                                  enforce_stationarity=False, enforce_invertibility=False)
results = model.fit()
print("SARIMA модель обучена")

# тестовая точность
pred = results.get_forecast(len(test), exog=test_exog).predicted_mean
if diff_was_applied:
    pred = pred.cumsum() + train.iloc[-1]
pred = pred.clip(lower=0)
test_pos = test.clip(lower=0)
if test_pos.max() == 0:
    precision = 0
else:
    precision = 100 - np.mean(np.abs((pred - test_pos) / (test_pos + test_pos.mean() * 0.1))) * 100
precision = max(0, min(95, precision))

# финальное обучение на всех данных
full_series = (agg_data["Spending"] if not diff_was_applied else agg_data["Spending"].diff().dropna())
idx = full_series.index
full_exog = np.column_stack([agg_data[col].loc[idx].values for col in agg_fields[1:]])
model_full = sm.tsa.statespace.SARIMAX(full_series, exog=full_exog, order=ORDER,
                                       seasonal_order=SEASONAL_ORDER,
                                       enforce_stationarity=False, enforce_invertibility=False)
results_full = model_full.fit()
print("Финальное обучение модели завершено")

# прогноз future
future_exog = np.column_stack([df_forecast[col].values for col in agg_fields[1:]])
future = results_full.get_forecast(forecast_hours, exog=future_exog).predicted_mean
if diff_was_applied:
    future = future.cumsum() + full_series.iloc[-1]
future = future.clip(lower=0)
future.index = future_index

# проверяем разумность прогноза и корректируем при необходимости
normal_median = df_balance["Spending"][~outlier_mask].median()
predicted_avg = future.mean()
print(f"Медиана нормальных трат: {normal_median:.0f}, Прогноз: {predicted_avg:.0f}")

if predicted_avg > normal_median * 3:
    scaling_factor = normal_median * 1.5 / predicted_avg
    future = future * scaling_factor
    print(f"Применена коррекция прогноза с коэффициентом {scaling_factor:.2f}")

# сохранение в файл
future_file = f"forecast_spending_{forecast_hours}_{freq_str}.csv"
future.to_csv(future_file)
print(f"Файл прогноза сохранён: {future_file}")

# Расчёт total spending и буфера
total_spend = int(future.sum())
buf_rate = calculate_adaptive_buffer(df_balance, total_spend, forecast_hours)
# ИСПРАВЛЕНО: передаем freq_str в функцию
buf_weekend = calculate_weekend_premium(df_balance, future.index[0], forecast_hours, freq_str)
buffer_adaptive = int(total_spend * buf_rate * buf_weekend)

# Альтернативный гибридный буфер
recent = agg_data["Spending"].iloc[-forecast_hours:]
gamma, beta, alpha = 0.1, 2.0, 5.0
hybrid = max(total_spend * gamma,
             recent.mean() * forecast_hours * beta,
             recent.std() * alpha)

# Итоговый буфер
final_buffer = max(buffer_adaptive, int(hybrid))

# Итоговый delta и статус
delta = max(0, total_spend + final_buffer - current_balance)
pred_balance = int(current_balance - total_spend)
status = classify_forecast(current_balance, delta)

# Вывод outputXXX
print(f"outputCurrentBalance={int(current_balance)}")
print(f"outputPredictionBalance={pred_balance}")
print(f"outputTotalPredictedSpending={total_spend}")
print(f"outputDelta={int(delta)}")
print(f"outputDeltaReplenishment={int(delta)}")
print(f"outputDeltaTreshHold={int(delta)}")
print(f"outputCountHoursPrediction={forecast_hours}")
print(f"outputStatus={status}")
print(f"outputPrecision={int(precision)}")

# === Очистка CSV-файлов ===
for filename in glob.glob("*.csv"):
    os.remove(filename)
print("Промежуточные .csv файлы успешно удалены")