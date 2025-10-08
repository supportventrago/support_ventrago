### Container environments

* APPLICATION_NAME имя приложения, default: balance-prediction-service
* APPLICATION_PROFILE профиль приложения (local, container), default: container
* APPLICATION_PORT порт на котором будет запущено приложение, default: 8080
* METRIC_PORT порт на котором будут доступны метрики, default: 9090
* APPLICATION_LOGGING уровень логирования сервиса (пример info, debug), default: info
* APPLICATION_HIBERNATE_SHOW_SQL отображение sql запросов, генерируемых hibernate, default: false
* APPLICATION_HIBERNATE_GENERATE_STATISTICS отображение статистики hibernate по сохранению данных, default: false


* DB_DRIVER_CLASS_NAME имя драйвера базы данных в java, default: org.postgresql.Driver
* DB_URL адрес базы данных, default: -
* DB_USERNAME имя пользователя для подключения базы данных, default: -
* DB_PASSWORD пароль для подключения базы данных, default: -


* WEBCLIENT_RETRY_COUNT кол-во повторений вызовов внешних сервисов через WebClient, default: 3


* BUSINESS_LOGIC_PREDICTION_BALANCE_PERIOD_PREDICTION - полный интервал прогноза, в минутах, default: 60 (60 минут)
* BUSINESS_LOGIC_PREDICTION_BALANCE_THRESH_HOLD минимальный остаток на счете, прогноз будет стремиться оставлять данное значение баланса с учетом пополнения и прогнозных списаний к концу периода прогнозирования, в копейках, default: 100000000 (1 млн рублей)


* BALANCE_SERVICE_BASE_URL корневой путь к сервису балансов, default: -
* BALANCE_SERVICE_GET_WRITE_OFF_TRANSACTIONAL_PATH путь к сервису балансов для получения чистых транзакций, default: /api/v1/write-off-transactional
* BALANCE_SERVICE_GET_CURRENT_BALANCE_PATH путь к сервису балансов для получения текущего баланса, default: /api/v1/current-balance
* BALANCE_SERVICE_COUNT_DAYS_FOR_SELECTION период за который необходимо получить статистику баланса (в днях), default: 30
* BALANCE_SERVICE_STEP_FOR_SELECTION интервал времени между соседними элементами в статистике баланса (в секундах), default: 3600
* BALANCE_SERVICE_PAGINATION_START_PAGE_INDEX индекс страницы пагинации, default: 0
* BALANCE_SERVICE_PAGINATION_SIZE_PAGE кол-во элементов на странице пагинации, default: 100


* BANK_INTEGRATION_SERVICE_BASE_URL корневой путь к сервису пополнения счета в банке, default: -
* BANK_INTEGRATION_SERVICE_CREATE_TRANSFER_PATH путь к сервису пополнения счета в банке для создания трансфера, default: /api/v1/transfer/transfers
* BANK_INTEGRATION_SERVICE_GET_TRANSFER_BY_ID_PATH путь к сервису пополнения счета в банке для получения трансфера по id, default: /api/v1/transfer/transfers/{id}


* PRODUCTION_CALENDAR_BASE_URL корневой путь к внешнему сервису производственного календаря, default: https://isdayoff.ru
* PRODUCTION_CALENDAR_GET_DATA_PATH путь для получения производственного календаря за указанный интервал времени, default: /api/getdata
* PRODUCTION_CALENDAR_RISK_COEFFICIENT_MANUAL_RISK_MAP строка с мапой ключ-значение, где ключ - месяц и день в формате MM-dd; значение - коэффициент риска в указанный день года, разделитель пары ключ-значение ",", разделитель элементов мапы ";" default: 02-22,2.0;02-23,2.5;12-31,2.2;01-01,2.8;01-07,1.8
* PRODUCTION_CALENDAR_RISK_COEFFICIENT_WORKDAY_RISK коэффициент риска обычного рабочего дня, default: 1.0
* PRODUCTION_CALENDAR_RISK_COEFFICIENT_NON_WORKDAY_RISK коэффициент риска нерабочего (выходного) дня, default: 1.3
* PRODUCTION_CALENDAR_RISK_COEFFICIENT_NEAR_NON_WORKDAY_RISK коэффициент риска рабочего дня сразу перед или после нерабочего дня, default: 1.15
* PRODUCTION_CALENDAR_RISK_COEFFICIENT_TWO_DAYS_BEFORE_AND_LATER_NON_WORKDAY_RISK коэффициент риска рабочего дня за 1 день перед или 1 день после нерабочего дня, default: 1.05


* SCHEDULER_ALFA_BALANCE_PREDICT_BALANCE_JOB крон джобы расчета прогнозирования баланса счета в Альфа Банке, для отключения установить "-", default: 0 0 9 * * *   каждый день в 9:00
* SCHEDULER_ALFA_BALANCE_LOCK_AT_LEAST_FOR минимальное время блокировки джобы расчета прогнозирования баланса счета в Альфа Банке в формате ISO8601 Duration, default: PT90S   90 секунд
* SCHEDULER_ALFA_BALANCE_LOCK_AT_MOST_FOR максимальное время блокировки джобы расчета прогнозирования баланса счета в Альфа Банке в формате ISO8601 Duration, default: PT3M   3 минуты
* SCHEDULER_ALFA_TRANSACTION_GET_TRANSACTION_JOB крон джобы получения транзакций, для отключения установить "-", default: 0 * * * * *   каждую минуту
* SCHEDULER_ALFA_TRANSACTION_LOCK_AT_LEAST_FOR минимальное время блокировки джобы получения транзакций в формате ISO8601 Duration, default: PT30S   30 секунд
* SCHEDULER_ALFA_TRANSACTION_LOCK_AT_MOST_FOR максимальное время блокировки джобы получения транзакций в формате ISO8601 Duration, default: PT30S   30 секунд
* SCHEDULER_ALFA_TRANSFER_CHECK_TRANSFER_STATUS_JOB крон джобы проверки статуса переводов денежных средств, для отключения установить "-", default: 0 * * * * *   каждую минуту
* SCHEDULER_ALFA_TRANSFER_LOCK_AT_LEAST_FOR минимальное время блокировки джобы проверки статуса переводов денежных средств в формате ISO8601 Duration, default: PT10S   10 секунд
* SCHEDULER_ALFA_TRANSFER_LOCK_AT_MOST_FOR максимальное время блокировки джобы проверки статуса переводов денежных средств в формате ISO8601 Duration, default: PT30S   30 секунд
* SCHEDULER_PRODUCTION_CALENDAR_FILL_NEXT_YEAR_JOB крон джобы получения производственного календаря на следующий год, для отключения установить "-", default: 0 0 0 15 12 *   00:00:00 15 декабря каждый год
* SCHEDULER_PRODUCTION_CALENDAR_LOCK_AT_LEAST_FOR минимальное время блокировки джобы получения производственного календаря на следующий год в формате ISO8601 Duration, default: PT3M   3 минуты
* SCHEDULER_PRODUCTION_CALENDAR_LOCK_AT_MOST_FOR максимальное время блокировки джобы получения производственного календаря на следующий год в формате ISO8601 Duration, default: PT5M   5 минут

