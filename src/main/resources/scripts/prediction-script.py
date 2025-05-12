import pandas as pd
import numpy as np
import statsmodels.api as sm
from scipy.stats import shapiro
from statsmodels.stats.diagnostic import het_arch
import holidays
import warnings
import glob
import os

warnings.filterwarnings("ignore")

# === Константы ===
import sys

# Получение горизонта прогноза из аргументов командной строки
DEFAULT_DATA_FILENAME = "balance-metrics.csv"
DATA_FILENAME = sys.argv[1] if len(sys.argv) > 1 else DEFAULT_DATA_FILENAME
DEFAULT_FORECAST_HOURS = 24
FORECAST_HOURS = int(sys.argv[2]) if len(sys.argv) > 2 else DEFAULT_FORECAST_HOURS
ORDER = (1, 1, 1)
SEASONAL_ORDER = (1, 1, 1, 24)
MANUAL_RISK_MAP = {"02-22": 2.0, "02-23": 2.5, "12-31": 2.2, "01-01": 2.8, "01-07": 1.8}
DEFAULT_RISK = 1.0
HOLIDAY_RISK = 1.3
NEAR_HOLIDAY_RISK = 1.15
TWO_DAYS_LATER_HOLIDAY_RISK = 1.05
CUSTOM_DAY_OFF_RISK = 1.6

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

# === 1. Загрузка и подготовка данных ===
df = pd.read_csv(DATA_FILENAME)
df.columns = [col.strip() for col in df.columns]
df.rename(columns={"Баланс": "Value"}, inplace=True)
df["Value"] = pd.to_numeric(df["Value"], errors="coerce")
df["Time"] = pd.to_datetime(df["Time"])
df.set_index("Time", inplace=True)
df.dropna(subset=["Value"], inplace=True)


# === 3. Очистка выбросов ===
df["Value"] = clean_outliers(df["Value"])

# === 4. Праздничные коэффициенты ===
ru_holidays = holidays.Russia(years=range(df.index.year.min(), df.index.year.max() + 2))
df["holiday_risk_coef"] = calculate_holiday_risk(df.index, ru_holidays, MANUAL_RISK_MAP)

# === 5. Агрегация ===
df_hourly = df["Value"].resample("H").mean()
risk_hourly = df["holiday_risk_coef"].resample("H").mean()

# Удаляем строки с пропущенными значениями в любом из двух источников
combined = pd.concat([df_hourly, risk_hourly], axis=1).dropna()
df_hourly = combined.iloc[:, 0]
risk_hourly = combined.iloc[:, 1]

# === 6. Обучение модели ===
split_index = int(len(df_hourly) * 0.8)
train_data, test_data = df_hourly[:split_index], df_hourly[split_index:]
train_risk, test_risk = risk_hourly[:split_index], risk_hourly[split_index:]

model = sm.tsa.statespace.SARIMAX(train_data, exog=train_risk, order=ORDER, seasonal_order=SEASONAL_ORDER,
                                   enforce_stationarity=False, enforce_invertibility=False)
results = model.fit()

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
future_index = pd.date_range(df_hourly.index[-1] + pd.Timedelta(hours=1), periods=FORECAST_HOURS, freq="H")
future_risk = calculate_holiday_risk(future_index, ru_holidays, MANUAL_RISK_MAP)
future_exog = pd.Series(future_risk, index=future_index)
forecast_future = results.get_forecast(steps=FORECAST_HOURS, exog=future_exog)
forecast_future_values = forecast_future.predicted_mean

# === 9. Сохранение ===
df.to_csv("cleaned-balance.csv")
forecast_future_values.to_csv(f"forecast_{FORECAST_HOURS}h.csv")

# === 10. Формирование итогов ===
current_balance = int(df_hourly[-1])
predicted_balance = int(forecast_future_values.mean())
delta = predicted_balance - current_balance
status = classify_forecast(current_balance, predicted_balance)

print(f"outputCurrentBalance={current_balance}")
print(f"outputPredictionBalance={predicted_balance}")
print(f"outputDelta={delta}")
print(f"outputCountHoursPrediction={FORECAST_HOURS}")
print(f"outputStatus={status}")
print(f"outputPrecision={int(test_precision)}")

# Визуализация
# import matplotlib.pyplot as plt
#
# plt.figure(figsize=(14, 6))
# plt.plot(train_data.index, train_data, label="Train Data", color="blue")
# plt.plot(test_data.index, test_data, label="Test Data", color="green")
# plt.plot(forecast_test_values.index, forecast_test_values, label="Test Forecast", color="orange")
# plt.plot(forecast_future_values.index, forecast_future_values, label=f"{FORECAST_HOURS}h Forecast", color="red")
# plt.title(f"{FORECAST_HOURS}-hour Balance Forecast")
# plt.xlabel("Date")
# plt.ylabel("Balance")
# plt.legend()
# plt.grid()
# plt.tight_layout()
# plt.show()

# === Очистка CSV-файлов ===
for filename in glob.glob("*.csv"):
    os.remove(filename)