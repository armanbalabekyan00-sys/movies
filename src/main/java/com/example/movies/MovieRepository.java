package com.example.movies;

import com.example.movies.Models.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class MovieRepository {

    private final JdbcTemplate jdbc;

    public MovieRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<MovieSummary> findMovies(String search, String genre, String type, String sort) {
        StringBuilder sql = new StringBuilder(
            "SELECT m.id, m.title, m.content_type, m.genre, m.release_year, m.description, " +
            "m.poster_url, m.trailer_url, m.watch_url, m.together_votes, m.created_at, " +
            "COALESCE(AVG(CAST(r.score AS DOUBLE)), 0.0) AS avg_rating, " +
            "COUNT(DISTINCT r.id) AS rating_count, " +
            "COUNT(DISTINCT wp.id) AS place_count " +
            "FROM movies m " +
            "LEFT JOIN ratings r ON r.movie_id = m.id " +
            "LEFT JOIN watch_places wp ON wp.movie_id = m.id " +
            "WHERE 1=1 "
        );

        List<Object> params = new ArrayList<>();

        if (search != null && !search.isBlank()) {
            sql.append(" AND (LOWER(m.title) LIKE ? OR LOWER(m.description) LIKE ?)");
            String like = "%" + search.trim().toLowerCase() + "%";
            params.add(like);
            params.add(like);
        }

        if (type != null && !type.isBlank() && !type.equalsIgnoreCase("ALL")) {
            sql.append(" AND m.content_type = ?");
            params.add(type.trim().toUpperCase());
        }

        if (genre != null && !genre.isBlank() && !genre.equalsIgnoreCase("ALL")) {
            sql.append(" AND m.genre = ?");
            params.add(genre.trim());
        }

        sql.append(" GROUP BY m.id ");

        String orderBy = switch (sort == null ? "rating" : sort.toLowerCase()) {
            case "popular" -> "rating_count DESC, avg_rating DESC";
            case "votes" -> "m.together_votes DESC, avg_rating DESC";
            case "newest" -> "m.created_at DESC";
            case "year" -> "m.release_year DESC, avg_rating DESC";
            case "title" -> "LOWER(m.title) ASC";
            default -> "avg_rating DESC, m.together_votes DESC";
        };
        sql.append(" ORDER BY ").append(orderBy);

        return jdbc.query(sql.toString(), (rs, rowNum) -> mapMovieSummary(rs), params.toArray());
    }

    public List<String> findGenres() {
        return jdbc.queryForList("SELECT DISTINCT genre FROM movies ORDER BY genre ASC", String.class);
    }

    public Optional<MovieDetail> findMovieDetail(Long id) {
        String sql =
            "SELECT m.id, m.title, m.content_type, m.genre, m.release_year, m.description, " +
            "m.poster_url, m.trailer_url, m.watch_url, m.together_votes, m.created_at, " +
            "COALESCE(AVG(CAST(r.score AS DOUBLE)), 0.0) AS avg_rating, " +
            "COUNT(DISTINCT r.id) AS rating_count, " +
            "COUNT(DISTINCT wp.id) AS place_count " +
            "FROM movies m " +
            "LEFT JOIN ratings r ON r.movie_id = m.id " +
            "LEFT JOIN watch_places wp ON wp.movie_id = m.id " +
            "WHERE m.id = ? " +
            "GROUP BY m.id";
        List<MovieSummary> found = jdbc.query(sql, (rs, rowNum) -> mapMovieSummary(rs), id);
        if (found.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(new MovieDetail(found.get(0), findRatings(id), findPlaces(id)));
    }

    public List<Rating> findRatings(Long movieId) {
        return jdbc.query(
            "SELECT id, movie_id, author, score, comment, created_at FROM ratings WHERE movie_id = ? ORDER BY created_at DESC",
            (rs, rowNum) -> new Rating(
                rs.getLong("id"),
                rs.getLong("movie_id"),
                rs.getString("author"),
                rs.getInt("score"),
                rs.getString("comment"),
                toLocalDateTime(rs.getTimestamp("created_at"))
            ),
            movieId
        );
    }

    public List<WatchPlace> findPlaces(Long movieId) {
        return jdbc.query(
            "SELECT id, movie_id, name, place_type, url, note, created_at FROM watch_places WHERE movie_id = ? ORDER BY created_at DESC",
            (rs, rowNum) -> new WatchPlace(
                rs.getLong("id"),
                rs.getLong("movie_id"),
                rs.getString("name"),
                rs.getString("place_type"),
                rs.getString("url"),
                rs.getString("note"),
                toLocalDateTime(rs.getTimestamp("created_at"))
            ),
            movieId
        );
    }

    public Long createMovie(CreateMovieRequest req) {
        String contentType = "SERIES".equalsIgnoreCase(req.contentType()) ? "SERIES" : "MOVIE";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO movies (title, content_type, genre, release_year, description, poster_url, trailer_url, watch_url) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                Statement.RETURN_GENERATED_KEYS
            );
            ps.setString(1, req.title().trim());
            ps.setString(2, contentType);
            ps.setString(3, req.genre().trim());
            ps.setInt(4, req.releaseYear());
            ps.setString(5, req.description() == null ? "" : req.description().trim());
            ps.setString(6, normalizeUrl(req.posterUrl()));
            ps.setString(7, normalizeYoutubeEmbed(req.trailerUrl()));
            ps.setString(8, normalizeUrl(req.watchUrl()));
            return ps;
        }, keyHolder);
        return keyHolder.getKey().longValue();
    }

    public void addRating(Long movieId, CreateRatingRequest req) {
        jdbc.update(
            "INSERT INTO ratings (movie_id, author, score, comment) VALUES (?, ?, ?, ?)",
            movieId,
            req.author().trim(),
            Math.max(1, Math.min(10, req.score())),
            req.comment() == null ? "" : req.comment().trim()
        );
    }

    public void addPlace(Long movieId, CreatePlaceRequest req) {
        String type = "OFFLINE".equalsIgnoreCase(req.placeType()) ? "OFFLINE" : "ONLINE";
        jdbc.update(
            "INSERT INTO watch_places (movie_id, name, place_type, url, note) VALUES (?, ?, ?, ?, ?)",
            movieId,
            req.name().trim(),
            type,
            normalizeUrl(req.url()),
            req.note() == null ? "" : req.note().trim()
        );
    }

    public int incrementVote(Long movieId) {
        jdbc.update("UPDATE movies SET together_votes = together_votes + 1 WHERE id = ?", movieId);
        Integer votes = jdbc.queryForObject("SELECT together_votes FROM movies WHERE id = ?", Integer.class, movieId);
        return votes == null ? 0 : votes;
    }

    public void deleteMovie(Long id) {
        jdbc.update("DELETE FROM movies WHERE id = ?", id);
    }

    public void deletePlace(Long placeId) {
        jdbc.update("DELETE FROM watch_places WHERE id = ?", placeId);
    }

    private MovieSummary mapMovieSummary(java.sql.ResultSet rs) throws java.sql.SQLException {
        return new MovieSummary(
            rs.getLong("id"),
            rs.getString("title"),
            rs.getString("content_type"),
            rs.getString("genre"),
            rs.getInt("release_year"),
            rs.getString("description"),
            rs.getString("poster_url"),
            rs.getString("trailer_url"),
            rs.getString("watch_url"),
            rs.getInt("together_votes"),
            Math.round(rs.getDouble("avg_rating") * 10.0) / 10.0,
            rs.getInt("rating_count"),
            rs.getInt("place_count"),
            toLocalDateTime(rs.getTimestamp("created_at"))
        );
    }

    private java.time.LocalDateTime toLocalDateTime(Timestamp ts) {
        return ts == null ? null : ts.toLocalDateTime();
    }

    private String normalizeUrl(String url) {
        if (url == null || url.isBlank()) return null;
        return url.trim();
    }

    private String normalizeYoutubeEmbed(String url) {
        if (url == null || url.isBlank()) return null;
        String trimmed = url.trim();
        if (trimmed.contains("youtube.com/watch?v=")) {
            String videoId = trimmed.split("v=")[1].split("&")[0];
            return "https://www.youtube.com/embed/" + videoId;
        }
        if (trimmed.contains("youtu.be/")) {
            String videoId = trimmed.split("youtu.be/")[1].split("/?")[0];
            return "https://www.youtube.com/embed/" + videoId;
        }
        return trimmed;
    }
}
