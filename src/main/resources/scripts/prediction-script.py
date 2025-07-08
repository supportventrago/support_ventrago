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
    dates = pd.date_range(start=start, periods=hrs, freq=freq_str)
    if not any(d.dayofweek >= 5 for d in dates):
        return 1.0
    w_sp = df_balance[df_balance.index.dayofweek >= 5]["Spending"].mean()
    wd_sp = df_balance[df_balance.index.dayofweek < 5]["Spending"].mean()
    if wd_sp == 0:
        return 1.0
    return min(2.0, max(1.0, w_sp / wd_sp))

def get_seasonal_periods(freq_str):
    if freq_str is None:
        return 24
    freq_lower = freq_str.lower()
    if 'h' in freq_lower or freq_str == 'H':
        return 24
    elif '15min' in freq_lower or '15t' in freq_lower:
        return 96
    elif '30min' in freq_lower or '30t' in freq_lower:
        return 48
    elif 'min' in freq_lower or 't' in freq_lower:
        import re
        match = re.search(r'(\d+)', freq_str)
        if match:
            minutes = int(match.group(1))
            return 1440 // minutes
        return 60
    elif 'd' in freq_lower:
        return 7
    else:
        return 24

# === Загрузка и предобработка данных ===
df_balance = pd.read_csv(DATA_FILENAME, parse_dates=["Time"])
df_balance.columns = [c.strip() for c in df_balance.columns]
df_balance.rename(columns={"Баланс": "Value"}, inplace=True)
df_balance["Value"] = pd.to_numeric(df_balance["Value"], errors="coerce")
df_balance["RiskCoefficient"] = pd.to_numeric(df_balance["RiskCoefficient"], errors="coerce").fillna(1.0)
df_balance.set_index("Time", inplace=True)
df_balance["Value"] = clean_outliers(df_balance["Value"])

df_balance_sorted = df_balance.sort_index()
time_deltas = df_balance_sorted.index.to_series().diff().dropna()
inferred_step = time_deltas.mode()[0]
freq_str = pd.infer_freq(df_balance_sorted.index)

if freq_str is None:
    print("Внимание: автоопределение частоты не сработало, пытаемся вручную...")
    most_common_delta = time_deltas.mode()[0]
    if most_common_delta == pd.Timedelta(hours=1):
        freq_str = 'H'
    elif most_common_delta == pd.Timedelta(minutes=15):
        freq_str = '15T'
    elif most_common_delta == pd.Timedelta(minutes=30):
        freq_str = '30T'
    elif most_common_delta.total_seconds() % 60 == 0:
        minutes = int(most_common_delta.total_seconds() / 60)
        freq_str = f'{minutes}T'
    else:
        raise ValueError(f"Не удалось определить частоту данных. Найден интервал: {most_common_delta}")

print(f"Обнаружен шаг данных: {freq_str}, {inferred_step}")

seasonal_periods = get_seasonal_periods(freq_str)
print(f"Сезонный период для модели: {seasonal_periods}")

df_balance["Balance_Diff"] = df_balance["Value"].diff()
df_balance["Spending"] = df_balance["Balance_Diff"].clip(upper=0).abs()

outlier_mask = detect_holiday_outliers(df_balance["Spending"])
print(f"Обнаружено {outlier_mask.sum()} аномальных периодов из {len(df_balance)} записей")



future_file = f"forecast_spending_{forecast_hours}_{freq_str}.csv"
future.to_csv(future_file)
print(f"Файл прогноза сохранён: {future_file}")

# Очистка CSV-файлов после выполнения
import os, glob
for f in glob.glob("*.csv"):
    try:
        os.remove(f)
    except Exception as e:
        print(f"Ошибка при удалении {f}: {e}")

total_spend = int(future.sum())
buf_rate = calculate_adaptive_buffer(df_balance, total_spend, forecast_hours)
buf_weekend = calculate_weekend_premium(df_balance, future.index[0], forecast_hours, freq_str)
buffer_adaptive = int(total_spend * buf_rate * buf_weekend)

recent = agg_data["Spending"].iloc[-forecast_hours:]
gamma, beta, alpha = 0.1, 2.0, 5.0
hybrid = max(total_spend * gamma,
             recent.mean() * forecast_hours * beta,
             recent.std() * alpha)

final_buffer = max(buffer_adaptive, int(hybrid))

delta = max(0, total_spend + final_buffer - current_balance)
pred_balance = int(current_balance - total_spend)
status = classify_forecast(current_balance, delta)

print(f"lastMetricValue={int(df_balance['Value'].iloc[-1])}")
print(f"lastPredictionValue={pred_balance}")
