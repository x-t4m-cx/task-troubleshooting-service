# task-troubleshooting-service

Учебный Spring Boot микросервис для отработки troubleshooting-практик:
- CRUD API для сущности `Task`;
- Runtime БД H2;
- нагрузочный endpoint для генерации CPU-нагрузки;
- логирование на уровнях TRACE/DEBUG/INFO/WARN/ERROR;
- тесты и coverage check (>= 50%);
- Actuator + Prometheus + Grafana;
- CI/CD (GitHub Actions + релиз с JAR).

## Стек

- Java 21
- Spring Boot 3.3.x
- Spring Data JPA + H2
- Spring Boot Actuator + Micrometer Prometheus
- Maven + JaCoCo
- Docker / Docker Compose (для мониторинга и контейнерного запуска)

## Функциональность API

База URL: `http://localhost:8080/api/tasks`

- `POST /api/tasks` - создать задачу
- `GET /api/tasks` - получить список задач
- `GET /api/tasks/{id}` - получить задачу по id
- `PUT /api/tasks/{id}` - обновить задачу
- `DELETE /api/tasks/{id}` - удалить задачу
- `POST /api/tasks/load?multiplier=3` - симулировать CPU-нагрузку

Пример тела запроса:

```json
{
  "title": "Prepare report",
  "description": "Collect dump metrics",
  "status": "IN_PROGRESS"
}
```

## Как запустить в IDEA

1. Установить JDK 21 и Maven (или использовать встроенный Maven Wrapper, если добавите его).
2. Открыть проект в IntelliJ IDEA.
3. Дождаться индексации и загрузки зависимостей.
4. Запустить класс `TaskTroubleshootingServiceApplication`.
5. Проверить:
    - API: `http://localhost:8080/api/tasks`
    - H2 console: `http://localhost:8080/h2-console`
    - Actuator Prometheus: `http://localhost:8080/actuator/prometheus`

## Как запустить через Maven

```bash
mvn clean verify
mvn spring-boot:run
```

## Как запустить в Docker

```bash
docker compose up --build
```

После старта приложение доступно на `http://localhost:8080`.
Сборка JAR происходит внутри multi-stage `Dockerfile` автоматически.

## Мониторинг (Prometheus + Grafana)

В папке `metrics`:

```bash
docker compose up
```

Сервисы:
- Prometheus: `http://localhost:9090`
- Grafana: `http://localhost:3000` (`admin/admin`)

### Стандартный dashboard из Grafana.com

Для выполнения требования со стандартным дашбордом:
1. Откройте Grafana -> **Dashboards** -> **Import**.
2. Импортируйте любой публичный dashboard (например JVM metrics) по ID из [Grafana Dashboards](https://grafana.com/grafana/dashboards/).
3. Выберите datasource `Prometheus`.
4. Сделайте скрин и добавьте в раздел ниже.

# Таблица запросов PromQL (из панелей)

| Панель | PromQL | Что показывает |
|---|---|---|
| Requests per URI (RPS) | `sum(rate(http_server_requests_seconds_count{application="task-troubleshooting-service"}[1m])) by (uri)` | Количество HTTP запросов в секунду по каждому URI |
| Average Response Time by URI (s) | `sum(rate(http_server_requests_seconds_sum{application="task-troubleshooting-service"}[1m])) by (uri) / sum(rate(http_server_requests_seconds_count{application="task-troubleshooting-service"}[1m])) by (uri)` | Среднее время ответа по URI |
| Heap Memory Used (bytes) | `sum(jvm_memory_used_bytes{application="task-troubleshooting-service", area="heap"})` | Используемая heap-память JVM |

## Скриншоты Grafana

### Основной дашборд
![Основной дашборд Grafana](docs/screenshots/dashboard.png)

### Пользовательский дашборд
![Пользовательский дашборд Grafana](docs/screenshots/custom-dashboard.png)

## Снятие дампов

## Отчет по thread dump


Формула:
`Процент нагрузки = (cpu_ms / (elapsed * 1000)) * 100%`

| Название потока | elapsed (сек) | cpu_ms | Процент нагрузки |
|---|---:|---:|---:|
| DestroyJavaVM | 496.32 | 3671.88 | 0.74% |
| http-nio-8080-exec-9 | 496.44 | 1812.50 | 0.37% |
| http-nio-8080-exec-10 | 496.44 | 1796.88 | 0.36% |

### Top-3 потоков по CPU

| Место | Поток | Процент нагрузки |
|---|---|---:|
| 1 | DestroyJavaVM | 0.74% |
| 2 | http-nio-8080-exec-9 | 0.37% |
| 3 | http-nio-8080-exec-10 | 0.36% |


## Анализ heap dump

| Наблюдение | Вывод |
|---|---|
| `byte[]` — 8.7 MB (81k экземпляров) | Буферы HTTP/H2/Hikari, временные данные. Нет утечки. |
| `String` — 1.9 MB (78k экземпляров) | Логи, SQL, JSON. Проверить конкатенацию строк в цикле нагрузки. |
| `ConcurrentHashMap$Node` — 1.9 MB (60k экземпляров) | Кеши Spring и Hibernate. Штатная работа. |
| Объекты `Task` отсутствуют в топе | CRUD не создает утечек — объекты успешно удаляются GC. |
| Всего heap: ~28 MB | Приложение потребляет память эффективно. |

## Логирование по уровням

В проекте уровни используются обоснованно:
- `TRACE` - прогресс длинного цикла в нагрузочном методе;
- `DEBUG` - технические детали CRUD-операций;
- `INFO` - бизнес-события (создание/удаление/обновление);
- `WARN` - потенциально проблемные, но не фатальные ситуации;
- `ERROR` - необработанные исключения и завершение нагрузки с фиксацией результата.

## CI/CD и релизы

### CI (`.github/workflows/ci.yml`)
- сборка и тесты (`mvn clean verify`);
- проверка покрытия JaCoCo (минимум 50%);
- публикация coverage в Coveralls;
- загрузка JAR как artifact.

### Release (`.github/workflows/release.yml`)
- триггер по git tag вида `v*`;
- сборка JAR;
- публикация GitHub Release с приложенным `.jar`.

## Как выпустить релиз

```bash
git tag v1.0.0
git push origin v1.0.0
```

