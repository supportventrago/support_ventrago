import pandas as pd
import statsmodels.api as sm
import sys, warnings
import glob, os

warnings.filterwarnings("ignore")

# === Вспомогательные функции ===
def clean_outliers(series: pd.Series) -> pd.Series:
    q1 = series.quantile(0.25)
    q3 = series.quantile(0.75)
    iqr = q3 - q1
    upper_bound = q3 + 1.5 * iqr
    median = series[(series >= q1 - 1.5 * iqr) & (series <= upper_bound)].median()
    return series.apply(lambda x: median if x > upper_bound else x)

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
df_value = clean_outliers(df_balance["Value"])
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

forecast_values_sum = int(forecast_values.sum())
prediction_balance =  forecast_values_sum if forecast_values_sum > 0 else 0

# Вывод outputXXX
print(f"sumPredictionValue={prediction_balance}")

# очистка CSV-файлов
for filename in glob.glob("*.csv"):
    os.remove(filename)
print("Csv файлы успешно удалены")