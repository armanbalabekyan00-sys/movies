# КиноОценки (Java)

Сайт для оценок фильмов: Spring Boot 3 + H2 (бэкенд), HTML/CSS/JS (фронтенд).

## Запуск

Нужны Java 17+ и Maven.

```bash
mvn spring-boot:run
```

Открыть: http://localhost:8080

Другой порт: `PORT=9000 mvn spring-boot:run`.
База хранится в папке `data/` (создаётся сама), при первом запуске заполняется 5 фильмами.

## Структура

- `src/main/java/com/example/movies/` — бэкенд (контроллер, репозиторий на JdbcTemplate, модели)
- `src/main/resources/schema.sql` — таблицы `movies` и `ratings`
- `src/main/resources/static/` — фронтенд (index.html, style.css, app.js)

## API

| Метод  | URL                          | Что делает                                       |
|--------|------------------------------|--------------------------------------------------|
| GET    | `/api/movies`                | список; параметры `search`, `genre`, `sort`      |
| GET    | `/api/genres`                | список жанров                                    |
| GET    | `/api/movies/{id}`           | фильм с отзывами                                 |
| POST   | `/api/movies`                | добавить фильм                                   |
| POST   | `/api/movies/{id}/ratings`   | поставить оценку 1–10 с отзывом                  |
| DELETE | `/api/movies/{id}`           | удалить фильм                                    |

`sort`: `rating`, `popular`, `newest`, `year`, `title`.
