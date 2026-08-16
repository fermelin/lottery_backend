# Lottery backend

MVP REST API для лотерейных тиражей на Java 21, Javalin, JDBC и PostgreSQL. Spring и ORM не используются.

## Запуск

Требуется Docker с Docker Compose.

```bash
docker compose up --build
```

API доступен по `http://localhost:8080`. Для остановки используйте `docker compose down`; чтобы также удалить данные БД — `docker compose down -v`.

Если порт `8080` уже занят, используйте другой внешний порт, например: `APP_PORT=8081 docker compose up --build`. Тогда API будет доступен по `http://localhost:8081`.

## Сценарий API

Создать тираж:

```bash
curl -X POST http://localhost:8080/draws
```

Получить активные тиражи:

```bash
curl http://localhost:8080/draws
```

Купить билет для тиража `1`:

```bash
curl -X POST http://localhost:8080/draws/1/tickets \
  -H 'Content-Type: application/json' \
  -d '{"userId":"user-1","numbers":[1,7,12,24,35,49]}'
```

Завершить тираж (выигрышная комбинация генерируется случайно):

```bash
curl -X POST http://localhost:8080/draws/1/complete
```

Проверить билет `1`:

```bash
curl http://localhost:8080/tickets/1
```

## Правила

- Комбинация содержит ровно 6 уникальных чисел от 1 до 49; порядок не влияет на результат.
- Билет создаётся только для тиража `ACTIVE` и сначала имеет статус `PENDING`.
- При завершении тиража все его билеты получают `WIN` при полном совпадении либо `LOSE`.
- Повторное завершение и покупка для завершённого тиража возвращают `409 Conflict`.

## Архитектура и данные

`controller` (HTTP в `LotteryApplication`) передаёт запросы в `LotteryService`; тот содержит бизнес-правила и использует JDBC-репозитории. `JdbcDatabase` открывает единую транзакцию для завершения тиража и обновления билетов.

В PostgreSQL хранятся таблицы `draws` и `tickets`, связанные внешним ключом. Комбинации — PostgreSQL-массивы `integer[]`; на статусе тиража и внешнем ключе билета есть индексы.

## Проверка разработки

```bash
mvn test
```
