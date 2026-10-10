package com.example.movies;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.Year;
import java.util.List;

@RestController
@RequestMapping("/api")
public class MovieController {

    public record NewMovie(
            String title,
            String year,
            String genre,
            String director,
            String description,
            @JsonProperty("poster_url") String posterUrl
    ) {
    }

    public record NewRating(String author, Integer score, String comment) {
    }

    private final MovieRepository repo;

    public MovieController(MovieRepository repo) {
        this.repo = repo;
    }

    @GetMapping("/movies")
    public List<Movie> list(@RequestParam(defaultValue = "") String search,
                            @RequestParam(defaultValue = "") String genre,
                            @RequestParam(defaultValue = "rating") String sort) {
        return repo.list(search, genre, sort);
    }

    @GetMapping("/genres")
    public List<String> genres() {
        return repo.genres();
    }

    @GetMapping("/movies/{id}")
    public Movie get(@PathVariable long id) {
        Movie movie = repo.find(id).orElseThrow(MovieController::notFound);
        return movie.withRatings(repo.ratingsFor(id));
    }

    @PostMapping("/movies")
    public ResponseEntity<Movie> create(@RequestBody NewMovie body) {
        if (body.title() == null || body.title().isBlank()) {
            throw bad("Укажите название фильма");
        }
        Integer year = null;
        if (body.year() != null && !body.year().isBlank()) {
            try {
                year = Integer.parseInt(body.year().trim());
            } catch (NumberFormatException e) {
                throw bad("Некорректный год");
            }
            if (year < 1888 || year > Year.now().getValue() + 5) {
                throw bad("Некорректный год");
            }
        }
        long id = repo.insertMovie(
                cut(body.title(), 200),
                year,
                cut(body.genre(), 50),
                cut(body.director(), 100),
                cut(body.description(), 2000),
                cut(body.posterUrl(), 500));
        return ResponseEntity.status(HttpStatus.CREATED).body(repo.find(id).orElseThrow());
    }

    @PostMapping("/movies/{id}/ratings")
    public ResponseEntity<Rating> rate(@PathVariable long id, @RequestBody NewRating body) {
        repo.find(id).orElseThrow(MovieController::notFound);
        Integer score = body.score();
        if (score == null || score < 1 || score > 10) {
            throw bad("Оценка должна быть от 1 до 10");
        }
        String author = cut(body.author(), 50);
        if (author == null) {
            author = "Аноним";
        }
        Rating rating = repo.insertRating(id, author, score, cut(body.comment(), 1000));
        return ResponseEntity.status(HttpStatus.CREATED).body(rating);
    }

    @DeleteMapping("/movies/{id}")
    public ResponseEntity<Void> delete(@PathVariable long id) {
        if (!repo.delete(id)) {
            throw notFound();
        }
        return ResponseEntity.noContent().build();
    }

    // ---- вспомогательные методы ----

    private static String cut(String s, int max) {
        if (s == null) return null;
        String t = s.trim();
        if (t.isEmpty()) return null;
        return t.length() > max ? t.substring(0, max) : t;
    }

    private static ResponseStatusException notFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Фильм не найден");
    }

    private static ResponseStatusException bad(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
