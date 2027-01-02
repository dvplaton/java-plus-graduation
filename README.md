# Explore With Me
>*исследуй со мной*

Сервис-афиша: позволяет делиться информацией об интересных событиях и находить компанию для участия в них.

Здесь пользователи могут:
- просматривать события, категории и подборки
- подавать заявки на участие в них
- оставлять комментарии
- и создавать свои события

---

## Архитектура

```mermaid
flowchart TB
    client([Клиент]) --> gateway["gateway-server :8080"]

    gateway --> user[user-service]
    gateway --> event[event-service]
    gateway --> request[request-service]
    gateway --> comment[comment-service]
    gateway --> stats[stats-server]

    event -.-> user
    event -.-> request
    event -.-> stats
    request -.-> user
    request -.-> event
    comment -.-> user
    comment -.-> event

    user --> userDb[(ewm_user)]
    event --> eventDb[(ewm_event)]
    request --> requestDb[(ewm_request)]
    comment --> commentDb[(ewm_comment)]
    stats --> statsDb[(ewm_stats_db)]
```

*Сплошные стрелки — внешние запросы и бд, пунктирные — вызовы между сервисами.
Плюс все сервисы регистрируются в `discovery-server`, настройки получают из `config-server`.*

| Модуль                   | Отвечает за                                    | БД             | Зависит от           |
|--------------------------|------------------------------------------------|----------------|----------------------|
| `core/user-service`      | администрирование пользователей                | `ewm_user`     | —                    |
| `core/event-service`     | события, категории, подборки                   | `ewm_event`    | user, request, stats |
| `core/request-service`   | заявки на участие                              | `ewm_request`  | user, event          |
| `core/comment-service`   | комментарии и модерация                        | `ewm_comment`  | user, event          |
| `core/interaction-api`   | Feign-клиенты, общие DTO и ошибки (библиотека) | —              | —                    |
| `stats/stats-server`     | статистика просмотров                          | `ewm_stats_db` | —                    |
| `infra/discovery-server` | Eureka, порт 8761                              | —              | —                    |
| `infra/config-server`    | централизованная конфигурация                  | —              | —                    |
| `infra/gateway-server`   | единая точка входа, порт 8080                  | —              | —                    |

У каждого сервиса своя база, внешних ключей между базами нет: сервисы хранят только id.

### Конфигурация

Настройки лежат в `infra/config-server/src/main/resources/config/{core,infra,stats}/<имя сервиса>/application.yml`.

В `application.yml` самого сервиса — только имя, адрес Eureka и подключение к Config Server.

---

## Внутренний API

Доступен только между сервисами (Eureka + OpenFeign), через gateway не публикуется.

| Метод и путь                        | Сервис  | Тело запроса     | Ответ                                                                   |
|-------------------------------------|---------|------------------|-------------------------------------------------------------------------|
| `POST /internal/users/lookup`       | user    | `[id, ...]`      | `[{id, name}]`, неизвестные id пропускаются                             |
| `GET /internal/events/{eventId}`    | event   | —                | `{id, initiatorId, state, participantLimit, requestModeration}` или 404 |
| `POST /internal/requests/confirmed` | request | `[eventId, ...]` | `{eventId: количество}`                                                 |

### Поведение при отказах

- без user-service вместо имени возвращается `Unknown`;
- без request-service число подтвержденных заявок равно 0;
- без stats-server просмотры равны 0;
- операции, которым нужна проверка пользователя или события, отвечают 503.

Ограничение: при удалении пользователя его события, заявки и комментарии в других сервисах остаются.

---

## Внешний API

- [Спецификация основного сервиса](ewm-main-service-spec.json)
- [Спецификация сервиса статистики](ewm-stats-service-spec.json)

---

## Запуск

```bash
docker compose up -d
mvn clean install
```

Далее в следующем порядке: 
- discovery-server, 
- config-server, 
- сервисы core, 
- сервис статистики,
- gateway-server.

Postman-коллекции `postman/`, делают запросы к `http://localhost:8080`.
