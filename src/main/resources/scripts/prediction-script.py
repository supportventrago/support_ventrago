import pandas as pd
import numpy as np
import statsmodels.api as sm
from scipy.stats import shapiro
from statsmodels.stats.diagnostic import het_arch
import warnings
import glob
import os
import sys

warnings.filterwarnings("ignore")

# Получение горизонта прогноза из аргументов командной строки
DEFAULT_DATA_FILENAME = "balance-metrics.csv"
DATA_FILENAME = sys.argv[1] if len(sys.argv) > 1 else DEFAULT_DATA_FILENAME
DEFAULT_FORECAST_FILENAME = "forecast-metrics.csv"
FORECAST_FILENAME = sys.argv[2] if len(sys.argv) > 2 else DEFAULT_FORECAST_FILENAME
ORDER = (1, 1, 1)
SEASONAL_ORDER = (1, 1, 1, 24)

# === Вспомогательные функции ===
def clean_outliers(series: pd.Series) -> pd.Series:
    q1 = series.quantile(0.25)
    q3 = series.quantile(0.75)
    iqr = q3 - q1
    upper_bound = q3 + 1.5 * iqr
    median = series[(series >= q1 - 1.5 * iqr) & (series <= upper_bound)].median()
    return series.apply(lambda x: median if x > upper_bound else x)

def calculate_holiday_risk(index, ru_holidays, manual_map) -> list:
    risks = []
    for date in index:
        day = date.normalize()
        day_str = date.strftime("%m-%d")
        if day_str in manual_map:
            risks.append(manual_map[day_str])
        elif day in ru_holidays:
            risks.append(HOLIDAY_RISK)
        elif day - pd.Timedelta(days=1) in ru_holidays or day + pd.Timedelta(days=1) in ru_holidays:
            risks.append(NEAR_HOLIDAY_RISK)
        elif day + pd.Timedelta(days=2) in ru_holidays:
            risks.append(TWO_DAYS_LATER_HOLIDAY_RISK)
        else:
            risks.append(DEFAULT_RISK)
    return risks

def classify_forecast(current, forecast) -> str:
    return "UP_BALANCE" if forecast > current else "NOTHING"

# === Загрузка и подготовка данных ===
df_balance_metrics = pd.read_csv(DATA_FILENAME)
df_balance_metrics.columns = [col.strip() for col in df_balance_metrics.columns]
df_balance_metrics.rename(columns={"Баланс": "Value"}, inplace=True)
df_balance_metrics["Value"] = pd.to_numeric(df_balance_metrics["Value"], errors="coerce")
df_balance_metrics["Time"] = pd.to_datetime(df_balance_metrics["Time"])
pd.to_numeric(df_balance_metrics["RiskCoefficient"], errors="coerce").fillna(1.0)
df_balance_metrics.set_index("Time", inplace=True)

df_forecast_metrics = pd.read_csv(FORECAST_FILENAME)
df_forecast_metrics["Time"] = pd.to_datetime(df_forecast_metrics["Time"])
df_forecast_metrics["RiskCoefficient"] = pd.to_numeric(df_forecast_metrics["RiskCoefficient"], errors="coerce").fillna(1.0)
df_forecast_metrics.set_index("Time", inplace=True)
forecast_hours = len(df_forecast_metrics.index)
print("Данные из csv файлов успешно загружены")

# === Очистка выбросов ===
df_balance_metrics["Value"] = clean_outliers(df_balance_metrics["Value"])
print("IQR фильтрация успешно проведена")

# === Агрегация ===
df_hourly = df_balance_metrics["Value"].resample("H").mean()
risk_hourly = df_balance_metrics["RiskCoefficient"].resample("H").mean()

# Удаляем строки с пропущенными значениями в любом из двух источников
combined = pd.concat([df_hourly, risk_hourly], axis=1).dropna()
df_hourly = combined.iloc[:, 0]
risk_hourly = combined.iloc[:, 1]
print("Метрики баланса были агрегированы по часовому интервалу")

# === Обучение модели ===
split_index = int(len(df_hourly) * 0.8)
train_data, test_data = df_hourly[:split_index], df_hourly[split_index:]
train_risk, test_risk = risk_hourly[:split_index], risk_hourly[split_index:]

model = sm.tsa.statespace.SARIMAX(train_data, exog=train_risk, order=ORDER, seasonal_order=SEASONAL_ORDER,
                                  enforce_stationarity=False, enforce_invertibility=False)
results = model.fit()
print("Обучение модели прошло успешно")

# === 6.1 Проверка остатков ===
residuals = results.resid.dropna()

# Shapiro-Wilk test
stat, p_value = shapiro(residuals)
print(f"Shapiro-Wilk test: stat={stat:.4f}, p={p_value:.4f}")

# ARCH test
arch_stat, arch_p, _, _ = het_arch(residuals)
print(f"ARCH test: p={arch_p:.4f}")

# === 7. Тест ===
forecast_test = results.get_forecast(steps=len(test_data), exog=test_risk)
forecast_test_values = forecast_test.predicted_mean
test_precision = 100 - np.mean(np.abs(forecast_test_values.mean() - test_data.mean()) / test_data.mean()) * 100

# === 8. Прогноз ===
future_exog = df_forecast_metrics
forecast_future = results.get_forecast(steps=forecast_hours, exog=future_exog)
forecast_future_values = forecast_future.predicted_mean

# === 9. Сохранение ===
df_balance_metrics.to_csv("cleaned-balance.csv")
forecast_future_values.to_csv(f"forecast_{forecast_hours}h.csv")

# === 10. Формирование итогов ===
current_balance = int(df_hourly[-1])
predicted_balance = int(forecast_future_values.mean())
delta = predicted_balance - current_balance
status = classify_forecast(current_balance, predicted_balance)

print(f"outputCurrentBalance={current_balance}")
print(f"outputPredictionBalance={predicted_balance}")
print(f"outputDelta={delta}")
print(f"outputCountHoursPrediction={forecast_hours}")
print(f"outputStatus={status}")
print(f"outputPrecision={int(test_precision)}")

# === Очистка CSV-файлов ===
for filename in glob.glob("*.csv"):
    os.remove(filename)
print("Промежуточные .csv файлы успешно удалены")