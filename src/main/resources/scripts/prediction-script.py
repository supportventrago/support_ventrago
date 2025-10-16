import pandas as pd
import statsmodels.api as sm
import sys, warnings
import glob, os

warnings.filterwarnings("ignore")

# параметры файлов
DEFAULT_DATA_FILENAME = "balance-metrics.csv"
DATA_FILENAME = sys.argv[1] if len(sys.argv) > 1 else DEFAULT_DATA_FILENAME
DEFAULT_FORECAST_FILENAME = "forecast-metrics.csv"
FORECAST_FILENAME = sys.argv[2] if len(sys.argv) > 2 else DEFAULT_FORECAST_FILENAME

# загружаем исторические данные баланса
df_balance = pd.read_csv(DATA_FILENAME, parse_dates=["Time"])
df_balance.columns = [c.strip() for c in df_balance.columns]
df_balance["Value"] = pd.to_numeric(df_balance["Value"], errors="coerce")
df_balance["RiskCoefficient"] = pd.to_numeric(df_balance["RiskCoefficient"], errors="coerce").fillna(1.0)
df_balance.set_index("Time", inplace=True)
print("Данные из balance-metrics.csv файла успешно загружены")

# загружаем данные для прогноза
df_forecast = pd.read_csv(FORECAST_FILENAME, parse_dates=["Time"])
df_forecast.columns = [c.strip() for c in df_forecast.columns]
df_forecast["RiskCoefficient"] = pd.to_numeric(df_forecast["RiskCoefficient"], errors="coerce").fillna(1.0)
df_forecast.set_index("Time", inplace=True)
forecast_count= len(df_forecast.index)
print("Данные из forecast-metrics.csv файла успешно загружены")

# обучение модели
df_value = df_balance["Value"]
df_risk_coefficient = df_balance["RiskCoefficient"]

model = sm.tsa.statespace.SARIMAX(df_value, exog=df_risk_coefficient, order=(1, 1, 1), seasonal_order=(1, 1, 1, 24),
                                  enforce_stationarity=False, enforce_invertibility=False)
results_model = model.fit()
print("Обучение модели прошло успешно")

# прогноз
df_risk_coefficient_future = df_forecast["RiskCoefficient"]

forecast = results_model.get_forecast(steps=forecast_count, exog=df_risk_coefficient_future)
forecast_values = forecast.predicted_mean
print("Прогноз выполнен успешно")

last_history_metric_balance = int(df_balance["Value"].iloc[-1])
last_prediction_balance = int(forecast_values.sum())

# Вывод outputXXX
print(f"sumPredictionValue={last_prediction_balance}")

# очистка CSV-файлов
for filename in glob.glob("*.csv"):
    os.remove(filename)
print("Csv файлы успешно удалены")