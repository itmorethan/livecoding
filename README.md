# Сервис лайв-кодинга

## Описание

Сервис проводит технические интервью, в частности открывает комнату в назначенное время, синхронизирует общий
редактор кода и курсоры участников по WebSocket, выдает доступ к видеосвязи и записывает сессию. Видео и аудио
передаются через медиасервер [LiveKit](https://github.com/livekit/livekit),
запись сохраняется в S3 через [LiveKit Egress](https://github.com/livekit/egress). Интервью назначаются
в основном сервисе [core](https://github.com/itmorethan/core), с ним сервис делит базу данных.

### Структура

| Пакет                                  | Содержание                                             |
|----------------------------------------|--------------------------------------------------------|
| `ru.ifmo.se.livecoding.domain`         | Модель интервью и документа редактора                  |
| `ru.ifmo.se.livecoding.application`    | Сценарии подключения, продления, завершения и записи   |
| `ru.ifmo.se.livecoding.infrastructure` | PostgreSQL, LiveKit, S3, почта, WebSocket, планировщик |
| `ru.ifmo.se.livecoding.presentation`   | REST API, WebSocket редактора, вебхуки LiveKit         |

## Локальный запуск

### Требования

- JDK 21 или новее
- Docker с Docker Compose
- Запущенный локально [core](https://github.com/itmorethan/core), который поднимает PostgreSQL, Redis, Garage и
  Mailpit и применяет миграции схемы
- Запущенный локально [site](https://github.com/itmorethan/site)
- Библиотека [common](https://github.com/itmorethan/common), которая подключается одним из двух способов
  через `~/.gradle/gradle.properties`:
  - опубликованная версия из GitHub Packages, для нее нужен классический токен GitHub с правом `read:packages`:

    ```properties
    gpr.user=<логин GitHub>
    gpr.key=<токен>
    ```

  - локальные исходники, для них указывается путь к копии репозитория:

    ```properties
    common.path=/path/to/itmo-team-common
    ```

### Запуск

```shell
./gradlew bootRun --args='--spring.profiles.active=local'
```

В IntelliJ IDEA для этого есть конфигурация `Local Run`.

С профилем `local` Spring поднимает LiveKit и LiveKit Egress из `docker-compose.local.yml`. Контейнеры
остаются запущенными после остановки сервиса, их требуется останавливать вручную:

```shell
docker compose -f docker-compose.local.yml down
```

| Сервис         | Адрес                                        | Назначение              |
|----------------|----------------------------------------------|-------------------------|
| livecoding     | localhost:8081                               | Сервис                  |
| livekit        | localhost:7880 (API, WS), 7881/tcp, 7882/udp | Медиасервер и сигналинг |
| livekit-egress | -                                            | Запись комнат в S3      |

Профиль `local` рассчитан на работу вместе с [site](https://github.com/itmorethan/site), запущенным на
порту 5173.

### Тестовые данные

Скрипт из core создает интервью, которое началось минуту назад и длится час. Пароль всех учетных записей
`password`:

```shell
psql -h localhost -U postgres -d dev -f ../itmo-team-core/db/scripts/generate_live_coding_data.sql
```

| Почта                  | Роль      | В комнате                         |
|------------------------|-----------|-----------------------------------|
| `lead@demo.local`      | TEAM_LEAD | интервьюер, управляет комнатой    |
| `candidate@demo.local` | CANDIDATE | кандидат                          |
| `dev@demo.local`       | DEVELOPER | только после приглашения          |
| `hr@demo.local`        | HR        | после интервью видит код и запись |

## Команды

| Команда                                                     | Действие               |
|-------------------------------------------------------------|------------------------|
| `./gradlew bootRun --args='--spring.profiles.active=local'` | локальный запуск       |
| `./gradlew build`                                           | сборка, линтер и тесты |
| `./gradlew test`                                            | тесты                  |
| `./gradlew ktlintCheck`                                     | проверить стиль кода   |
| `./gradlew ktlintFormat`                                    | исправить стиль кода   |
| `./gradlew bootJar`                                         | собрать fat JAR        |
