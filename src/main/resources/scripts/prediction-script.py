import pandas as pd
import numpy as np
import statsmodels.api as sm
from scipy.stats import shapiro
from statsmodels.stats.diagnostic import het_arch
import holidays
import os
import glob
import warnings
import argparse

warnings.filterwarnings("ignore")

# === Получение аргументов командной строки ===
parser = argparse.ArgumentParser("simple_example")
parser.add_argument("inputDataFilename", nargs="?", help="Name of the file with input data for calculation", type=str, default="balance-metrics.csv")
parser.add_argument("inputCountHoursPrediction", nargs="?", help="Number of hours to calculate the prediction", type=int, default="24")
args = parser.parse_args()
print(f"inputDataFilename={args.inputDataFilename}")
print(f"inputCountHoursPrediction={args.inputCountHoursPrediction}")

# === 1. Загрузка и подготовка данных ===
df = pd.read_csv(args.inputDataFilename)
df.columns = [col.strip() for col in df.columns]

# Обработка имён столбцов
if "Value" not in df.columns:
    if "Баланс" in df.columns:
        df.rename(columns={"Баланс": "Value"}, inplace=True)
    else:
        raise ValueError("CSV must contain either 'Value' or 'Баланс' column")

if "Time" not in df.columns:
    raise ValueError("CSV must contain 'Time' column")

df["Time"] = pd.to_datetime(df["Time"])
df.set_index("Time", inplace=True)
df["Value"] = pd.to_numeric(df["Value"], errors="coerce")
df = df.dropna(subset=["Value"])

# === 2. Очистка выбросов ===
q1 = df["Value"].quantile(0.25)
q3 = df["Value"].quantile(0.75)
iqr = q3 - q1
lower_bound = q1 - 1.5 * iqr
upper_bound = q3 + 1.5 * iqr
median_value = df[(df["Value"] >= lower_bound) & (df["Value"] <= upper_bound)]["Value"].median()
df.loc[df["Value"] > upper_bound, "Value"] = median_value

df.to_csv("cleaned-balance.csv")

# === 3. Праздничные коэффициенты ===
ru_holidays = holidays.Russia(years=range(df.index.year.min(), df.index.year.max() + 2))
manual_risk_map = {"02-22": 2.0, "02-23": 2.5, "12-31": 2.2, "01-01": 2.8, "01-07": 1.8}
risk_coef = []
highlight_dates = []

for date in df.index:
    day_str = date.strftime("%m-%d")
    if day_str in manual_risk_map:
        risk_coef.append(manual_risk_map[day_str])
        highlight_dates.append(date)
    elif date.normalize() in ru_holidays:
        risk_coef.append(1.3)
        highlight_dates.append(date)
    elif date.normalize() - pd.Timedelta(days=1) in ru_holidays or date.normalize() + pd.Timedelta(days=1) in ru_holidays:
        risk_coef.append(1.15)
        highlight_dates.append(date)
    elif date.normalize() + pd.Timedelta(days=2) in ru_holidays:
        risk_coef.append(1.05)
        highlight_dates.append(date)
    else:
        risk_coef.append(1.0)

df["holiday_risk_coef"] = risk_coef

# === 4. Агрегация ===
df_hourly = df["Value"].resample("H").mean()
risk_hourly = df["holiday_risk_coef"].resample("H").mean()
df_hourly = df_hourly[df_hourly > 0]
risk_hourly = risk_hourly.loc[df_hourly.index]

# === 5. SARIMA-модель ===
order = (1, 1, 1)
seasonal_order = (1, 1, 1, 24)
model = sm.tsa.statespace.SARIMAX(df_hourly, exog=risk_hourly, order=order, seasonal_order=seasonal_order,
                                   enforce_stationarity=False, enforce_invertibility=False)
results = model.fit()

# === 6. Проверка остатков ===
residuals = results.resid.dropna()
stat, p_value = shapiro(residuals)
print(f"Shapiro-Wilk: stat = {stat:.4f}, p = {p_value:.4f}")
if p_value > 0.1:
    print("The remains are normal (p > 0.1)")
else:
    print("The remains are NOT normal (p <= 0.1)")

arch_test = het_arch(residuals)
print(f"ARCH test: p = {arch_test[1]:.4f}")
if arch_test[1] > 0.1:
    print("Homoscedasticity confirmed (p > 0.1)")
else:
    print("Heteroscedasticity DETECTED (p <= 0.1)")

# === 7. Прогноз ===
future_index = pd.date_range(df_hourly.index[-1] + pd.Timedelta(hours=1), periods=args.inputCountHoursPrediction, freq="H")
future_risk = []
future_highlight_dates = []
for dt in future_index:
    day_str = dt.strftime("%m-%d")
    if day_str in manual_risk_map:
        future_risk.append(manual_risk_map[day_str])
        future_highlight_dates.append(dt)
    elif dt.normalize() in ru_holidays:
        future_risk.append(1.6)
        future_highlight_dates.append(dt)
    elif dt.normalize() - pd.Timedelta(days=1) in ru_holidays or dt.normalize() + pd.Timedelta(days=1) in ru_holidays:
        future_risk.append(1.3)
        future_highlight_dates.append(dt)
    elif dt.normalize() + pd.Timedelta(days=2) in ru_holidays:
        future_risk.append(1.15)
        future_highlight_dates.append(dt)
    else:
        future_risk.append(1.0)

future_exog = pd.Series(future_risk, index=future_index)
forecast = results.get_forecast(steps=args.inputCountHoursPrediction, exog=future_exog)
forecast_values = forecast.predicted_mean
forecast_values.index = future_index
forecast_values.to_csv("forecast_week.csv")

# === 8. Точность прогноза (процентная) ===
historical_mean = df_hourly.tail(args.inputCountHoursPrediction).mean()
forecast_mean = forecast_values.mean()
precision = 100 - abs(forecast_mean - historical_mean) / historical_mean * 100
print(f"Forecast precision: {precision:.2f}%")

# # === 9. Вывод результатов для Java ===
current_balance = int(df_hourly[-1])
predicted_balance = int(forecast_values.mean())
delta = predicted_balance - current_balance
status = "UP_BALANCE" if delta > 0 else "NOTHING"

print(f"outputCurrentBalance={current_balance}")
print(f"outputPredictionBalance={predicted_balance}")
print(f"outputDelta={delta}")
print(f"outputCountHoursPrediction={args.inputCountHoursPrediction}")
print(f"outputStatus={status}")
print(f"outputPrecision={int(precision)}")

# print(f"outputCurrentBalance=1562545400")
# print(f"outputPredictionBalance=1623856975")
# print(f"outputDelta=61311575")
# print(f"outputStatus=UP_BALANCE")
# print(f"outputPrecision=97")

# === 9. Визуализация ===
# import matplotlib.pyplot as plt
#
# plt.figure(figsize=(14, 6))
# plt.plot(df_hourly.index, df_hourly, label="Historical (hourly)", color="blue", alpha=0.6)
# plt.plot(forecast_values.index, forecast_values, label="Forecast (7 days)", color="red")
#
# for dt in highlight_dates:
#     plt.axvspan(dt, dt + pd.Timedelta(hours=1), color="green", alpha=0.3)
# for dt in future_highlight_dates:
#     plt.axvspan(dt, dt + pd.Timedelta(hours=1), color="green", alpha=0.3)
#
# plt.title("SARIMA Forecast with Holiday Adjustment")
# plt.xlabel("Date")
# plt.ylabel("Balance (in kopecks)")
# plt.legend()
# plt.grid(True)
# plt.tight_layout()
# plt.show()

# === Очистка CSV-файлов ===
for filename in glob.glob("*.csv"):
    os.remove(filename)