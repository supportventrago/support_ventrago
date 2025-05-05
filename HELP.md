### Container environments

* APPLICATION_NAME имя приложения, default: balance-prediction-service
* APPLICATION_PROFILE профиль приложения (local, container), default: container
* APPLICATION_PORT порт на котором будет запущено приложение, default: 8080
* APPLICATION_LOGGING уровень логирования сервиса (пример info, debug), default: info


* DB_DRIVER_CLASS_NAME имя драйвера базы данных в java, default: org.postgresql.Driver
* DB_URL адрес базы данных, default: -
* DB_USERNAME имя пользователя для подключения базы данных, default: -
* DB_PASSWORD пароль для подключения базы данных, default: -

 
* BALANCE_SERVICE_BASE_URL корневой путь к сервису балансов, default: -
* BALANCE_SERVICE_GET_BALANCE_RANGE_PATH путь к сервису балансов для получения диапазона балансов, default: /api/v1/balance-range
* BALANCE_SERVICE_COUNT_MONTHS_FOR_SELECTION период за который необходимо получить статистику баланса (в месяцах), default: 3
* BALANCE_SERVICE_STEP_FOR_SELECTION интервал времени между соседними элементами в статистике баланса (в секундах), default: 3600
* BALANCE_SERVICE_PAGINATION_START_PAGE_INDEX индекс страницы пагинации, default: 1
* BALANCE_SERVICE_PAGINATION_SIZE_PAGE кол-во элементов на странице пагинации, default: 50


* NOTIFICATION_SERVICE_BASE_URL корневой путь к сервису уведомлений, default: -
* NOTIFICATION_SERVICE_SEND_NOTIFICATION_PATH путь к сервису уведомлений для отправки уведомления о нехватке средств на балансе, default: /api/v1/notification-about-balance


* PRODUCTION_CALENDAR_BASE_URL корневой путь к внешнему сервису производственного календаря, default: https://isdayoff.ru
* PRODUCTION_CALENDAR_GET_DATA_PATH путь для получения производственного календаря за указанный интервал времени, default: /api/getdata


* SCHEDULER_ALFA_CHECK_BALANCE_JOB крон джобы расчета прогнозирования баланса счета в Альфа Банке, default: 0 0/15 * * * *   каждые 15 минут
* SCHEDULER_ALFA_LOCK_AT_LEAST_FOR минимальное время блокировки джобы расчета прогнозирования баланса счета в Альфа Банке в формате ISO8601 Duration, default: PT3M   3 минуты
* SCHEDULER_ALFA_LOCK_AT_MOST_FOR максимальное время блокировки джобы расчета прогнозирования баланса счета в Альфа Банке в формате ISO8601 Duration, default: PT5M   5 минут
* SCHEDULER_NANDUQ_CHECK_BALANCE_JOB крон джобы расчета прогнозирования баланса счета в NANDUQ Банке, default: 0 0/15 * * * *   каждые 15 минут
* SCHEDULER_NANDUQ_LOCK_AT_LEAST_FOR минимальное время блокировки джобы расчета прогнозирования баланса счета в NANDUQ Банке в формате ISO8601 Duration, default: PT3M   3 минуты
* SCHEDULER_NANDUQ_LOCK_AT_MOST_FOR максимальное время блокировки джобы расчета прогнозирования баланса счета в NANDUQ Банке в формате ISO8601 Duration, default: PT5M   5 минут
* SCHEDULER_PRODUCTION_CALENDAR_FILL_NEXT_YEAR_JOB крон джобы получения производственного календаря на следующий год, default: 0 0 0 15 12 *   00:00:00 15 декабря каждый год
* SCHEDULER_PRODUCTION_CALENDAR_LOCK_AT_LEAST_FOR минимальное время блокировки джобы получения производственного календаря на следующий год в формате ISO8601 Duration, default: PT3M   3 минуты
* SCHEDULER_PRODUCTION_CALENDAR_LOCK_AT_MOST_FOR максимальное время блокировки джобы получения производственного календаря на следующий год в формате ISO8601 Duration, default: PT5M   5 минут