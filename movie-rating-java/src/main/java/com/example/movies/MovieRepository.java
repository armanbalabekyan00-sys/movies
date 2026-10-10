package com.example.movies;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class MovieRepository {

    private static final String MOVIE_SELECT = """
            SELECT m.*,
                   (SELECT ROUND(AVG(r.score), 1) FROM ratings r WHERE r.movie_id = m.id) AS avg_rating,
                   (SELECT COUNT(*) FROM ratings r WHERE r.movie_id = m.id) AS ratings_count
            FROM movies m
            """;

    private static final Map<String, String> ORDERS = Map.of(
            "rating", "avg_rating DESC NULLS LAST, ratings_count DESC",
            "popular", "ratings_count DESC",
            "newest", "m.created_at DESC, m.id DESC",
            "year", "m.release_year DESC NULLS LAST",
            "title", "LOWER(m.title) ASC"
    );

    private static final RowMapper<Movie> MOVIE_MAPPER = (rs, i) -> {
        Object avg = rs.getObject("avg_rating");
        return new Movie(
                rs.getLong("id"),
                rs.getString("title"),
                (Integer) rs.getObject("release_year"),
                rs.getString("genre"),
                rs.getString("director"),
                rs.getString("description"),
                rs.getString("poster_url"),
                avg == null ? null : ((Number) avg).doubleValue(),
                rs.getInt("ratings_count"),
                rs.getString("created_at"),
                null
        );
    };

    private static final RowMapper<Rating> RATING_MAPPER = (rs, i) -> new Rating(
            rs.getLong("id"),
            rs.getString("author"),
            rs.getInt("score"),
            rs.getString("comment"),
            rs.getString("created_at")
    );

    private final JdbcTemplate jdbc;

    public MovieRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Movie> list(String search, String genre, String sort) {
        StringBuilder sql = new StringBuilder(MOVIE_SELECT);
        List<Object> params = new ArrayList<>();
        List<String> where = new ArrayList<>();

        if (search != null && !search.isBlank()) {
            where.add("(LOWER(m.title) LIKE ? OR LOWER(m.director) LIKE ?)");
            String like = "%" + search.trim().toLowerCase() + "%";
            params.add(like);
            params.add(like);
        }
        if (genre != null && !genre.isBlank()) {
            where.add("m.genre = ?");
            params.add(genre.trim());
        }
        if (!where.isEmpty()) {
            sql.append(" WHERE ").append(String.join(" AND ", where));
        }
        // Значение берётся только из белого списка — SQL-инъекция исключена
        sql.append(" ORDER BY ").append(ORDERS.getOrDefault(sort, ORDERS.get("rating")));

        return jdbc.query(sql.toString(), MOVIE_MAPPER, params.toArray());
    }

    public List<String> genres() {
        return jdbc.queryForList(
                "SELECT DISTINCT genre FROM movies WHERE genre IS NOT NULL AND genre <> '' ORDER BY genre",
                String.class);
    }

    public Optional<Movie> find(long id) {
        List<Movie> res = jdbc.query(MOVIE_SELECT + " WHERE m.id = ?", MOVIE_MAPPER, id);
        return res.stream().findFirst();
    }

    public List<Rating> ratingsFor(long movieId) {
        return jdbc.query(
                "SELECT id, author, score, comment, created_at FROM ratings WHERE movie_id = ? ORDER BY id DESC",
                RATING_MAPPER, movieId);
    }

    public long insertMovie(String title, Integer year, String genre, String director,
                            String description, String posterUrl) {
        KeyHolder keys = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO movies (title, release_year, genre, director, description, poster_url) "
                            + "VALUES (?, ?, ?, ?, ?, ?)",
                    new String[]{"ID"});
            ps.setString(1, title);
            ps.setObject(2, year);
            ps.setString(3, genre);
            ps.setString(4, director);
            ps.setString(5, description);
            ps.setString(6, posterUrl);
            return ps;
        }, keys);
        return keys.getKey().longValue();
    }

    public Rating insertRating(long movieId, String author, int score, String comment) {
        KeyHolder keys = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO ratings (movie_id, author, score, comment) VALUES (?, ?, ?, ?)",
                    new String[]{"ID"});
            ps.setLong(1, movieId);
            ps.setString(2, author);
            ps.setInt(3, score);
            ps.setString(4, comment);
            return ps;
        }, keys);
        long id = keys.getKey().longValue();
        return jdbc.queryForObject(
                "SELECT id, author, score, comment, created_at FROM ratings WHERE id = ?",
                RATING_MAPPER, id);
    }

    public boolean delete(long id) {
        return jdbc.update("DELETE FROM movies WHERE id = ?", id) > 0;
    }

    public void seedIfEmpty() {
        Integer count = jdbc.queryForObject("SELECT COUNT(*) FROM movies", Integer.class);
        if (count != null && count > 0) {
            return;
        }
        insertMovie("Побег из Шоушенка", 1994, "Драма", "Фрэнк Дарабонт",
                "Банкир, осуждённый за убийство, находит надежду и дружбу за стенами тюрьмы.", null);
        insertMovie("Начало", 2010, "Фантастика", "Кристофер Нолан",
                "Вор, крадущий секреты из снов, получает задание внедрить идею в чужое сознание.", null);
        insertMovie("Интерстеллар", 2014, "Фантастика", "Кристофер Нолан",
                "Экспедиция отправляется сквозь червоточину, чтобы найти новый дом для человечества.", null);
        insertMovie("Криминальное чтиво", 1994, "Криминал", "Квентин Тарантино",
                "Переплетающиеся истории гангстеров, боксёра и пары грабителей в Лос-Анджелесе.", null);
        insertMovie("Паразиты", 2019, "Триллер", "Пон Джун-хо",
                "Бедная семья постепенно проникает в жизнь богатого семейства.", null);
    }
}
