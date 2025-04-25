### Container environments

* APPLICATION_NAME имя приложения, default: balance-prediction-service
* APPLICATION_PROFILE профиль приложения (local, container), default: container
* APPLICATION_PORT порт на котором будет запущено приложение, default: 8080
* APPLICATION_LOGGING уровень логирования сервиса (пример info, debug), default: info

 
* BALANCE_SERVICE_BASE_URL корневой путь к сервису балансов, default: -
* BALANCE_SERVICE_GET_BALANCE_RANGE_PATH путь к сервису балансов для получения диапазона балансов, default: /api/v1/balance-range
* BALANCE_SERVICE_COUNT_MONTHS_FOR_SELECTION период за который необходимо получить статистику баланса (в месяцах), default: 3
* BALANCE_SERVICE_STEP_FOR_SELECTION интервал времени между соседними элементами в статистике баланса (в секундах), default: 3600
* BALANCE_SERVICE_PAGINATION_START_PAGE_INDEX индекс страницы пагинации, default: 1
* BALANCE_SERVICE_PAGINATION_SIZE_PAGE кол-во элементов на странице пагинации, default: 50


* NOTIFICATION_SERVICE_BASE_URL корневой путь к сервису уведомлений, default: -
* NOTIFICATION_SERVICE_SEND_NOTIFICATION_PATH путь к сервису уведомлений для отправки уведомления о нехватке средств на балансе, default: /api/v1/notification-about-balance


* CALENDAR_SERVICE_BASE_URL корневой путь к сервису календаря, default: -
* CALENDAR_SERVICE_GET_CALENDAR_PATH путь к сервису календаря для получения интервалов рабочего времени, default: /api/v1/calendar
* CALENDAR_SERVICE_MONTHS_BEFORE_TODAY кол-во месяцев до текущей даты для получения интервалов рабочего времени, default: 3
* CALENDAR_SERVICE_MONTHS_AFTER_TODAY кол-во месяцев после текущей даты для получения интервалов рабочего времени, default: 1
* CALENDAR_SERVICE_PAGE_INDEX индекс страницы пагинации, default: 1
* CALENDAR_SERVICE_SIZE_PAGE кол-во элементов на странице пагинации, default: 50


* SCHEDULER_CHECK_BALANCE_ALFA_JOB крон рассчета прогнозирования баланса счета в Альфа Банке, default: 0/15 * * * * *   каждые 15 минут
* SCHEDULER_CHECK_BALANCE_NANDUQ_JOB крон рассчета прогнозирования баланса счета в NANDUQ Банке, default: 0/15 * * * * *   каждые 15 минут