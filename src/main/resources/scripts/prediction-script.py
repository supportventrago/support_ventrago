import pandas as pd
import numpy as np
import statsmodels.api as sm
from scipy.stats import shapiro
from statsmodels.stats.diagnostic import het_arch
import warnings
import sys
import glob
import os

warnings.filterwarnings("ignore")

# === Константы ===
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

def classify_forecast(current, forecast) -> str:
    return "UP_BALANCE" if forecast > current else "NOTHING"

# === 1. Параметры запуска ===
balance_file = sys.argv[1] if len(sys.argv) > 1 else "balance-metrics.csv"
forecast_file = sys.argv[2] if len(sys.argv) > 2 else "forecast-metrics.csv"
FORECAST_HOURS = int(sys.argv[3]) if len(sys.argv) > 3 else 24

# === 2. Загрузка и подготовка данных ===

def fill_risk(df: pd.DataFrame) -> pd.DataFrame:
    if "RiskCoefficient" in df.columns:
        df["RiskCoefficient"] = pd.to_numeric(df["RiskCoefficient"], errors="coerce").fillna(1.0)
    else:
        df["RiskCoefficient"] = 1.0
    return df
df = pd.read_csv(balance_file)
df.columns = [col.strip() for col in df.columns]
df.rename(columns={"Баланс": "Value"}, inplace=True)
df["Value"] = pd.to_numeric(df["Value"], errors="coerce")
df["Time"] = pd.to_datetime(df["Time"])
df.set_index("Time", inplace=True)
df = fill_risk(df)
df.dropna(subset=["Value", "RiskCoefficient"], inplace=True)

forecast_df = pd.read_csv(forecast_file)
forecast_df["Time"] = pd.to_datetime(forecast_df["Time"])
forecast_df.set_index("Time", inplace=True)
forecast_df = fill_risk(forecast_df)

# === 3. Очистка выбросов ===
df["Value"] = clean_outliers(df["Value"])

# === 4. Агрегация ===
df_hourly = df["Value"].resample("H").mean()
risk_hourly = df["RiskCoefficient"].resample("H").mean()

# Удаляем строки с пропущенными значениями в любом из двух источников
combined = pd.concat([df_hourly, risk_hourly], axis=1).dropna()
df_hourly = combined.iloc[:, 0]
risk_hourly = combined.iloc[:, 1]

# === 5. Обучение модели ===
split_index = int(len(df_hourly) * 0.8)
train_data, test_data = df_hourly[:split_index], df_hourly[split_index:]
train_risk, test_risk = risk_hourly[:split_index], risk_hourly[split_index:]

model = sm.tsa.statespace.SARIMAX(train_data, exog=train_risk, order=ORDER, seasonal_order=SEASONAL_ORDER,
                                  enforce_stationarity=False, enforce_invertibility=False)
results = model.fit()

# === 6. Тест ===
forecast_test = results.get_forecast(steps=len(test_data), exog=test_risk)
forecast_test_values = forecast_test.predicted_mean
test_precision = 100 - np.mean(np.abs(forecast_test_values - test_data) / test_data) * 100

# === 7. Прогноз ===
future_df = forecast_df.resample("H").mean().dropna()
future_risk = future_df["RiskCoefficient"]
future_index = future_risk.index[:FORECAST_HOURS]
forecast_future = results.get_forecast(steps=FORECAST_HOURS, exog=future_risk[:FORECAST_HOURS])
forecast_future_values = forecast_future.predicted_mean

# === 8. Сохранение ===
df.to_csv("cleaned-balance.csv")
forecast_future_values.to_csv(f"forecast_{FORECAST_HOURS}h.csv")

# === 9. Формирование итогов ===
current_balance = int(df_hourly[-1])
predicted_balance = int(forecast_future_values.mean())
delta = predicted_balance - current_balance
status = classify_forecast(current_balance, predicted_balance)

print(f"outputCurrentBalance={current_balance}")
print(f"outputPredictionBalance={predicted_balance}")
print(f"outputDelta={delta}")
print(f"outputCountHoursPrediction={FORECAST_HOURS}")
print(f"outputStatus={status}")
if pd.notna(test_precision):
    print(f"outputPrecision={int(test_precision)}")
else:
    print("outputPrecision=0  # WARNING: test_precision is NaN")

# === 10. Очистка файлов ===
for file in glob.glob("*.csv"):
    try:
        os.remove(file)
        print(f"[INFO] Deleted file: {file}")
    except Exception as e:
        print(f"[ERROR] Failed to delete file: {file} — {e}")
