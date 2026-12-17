package com.example.movies;

import com.example.movies.Models.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class MovieController {

    private final MovieRepository repo;

    public MovieController(MovieRepository repo) {
        this.repo = repo;
    }

    @GetMapping("/movies")
    public List<MovieSummary> listMovies(
        @RequestParam(required = false) String search,
        @RequestParam(required = false) String genre,
        @RequestParam(required = false, defaultValue = "ALL") String type,
        @RequestParam(required = false, defaultValue = "rating") String sort
    ) {
        return repo.findMovies(search, genre, type, sort);
    }

    @GetMapping("/genres")
    public List<String> listGenres() {
        return repo.findGenres();
    }

    @GetMapping("/movies/{id}")
    public ResponseEntity<MovieDetail> getMovie(@PathVariable Long id) {
        return repo.findMovieDetail(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/movies")
    public ResponseEntity<Map<String, Long>> createMovie(@RequestBody CreateMovieRequest req) {
        if (req.title() == null || req.title().isBlank() || req.genre() == null || req.genre().isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        Long id = repo.createMovie(req);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("id", id));
    }

    @PostMapping("/movies/{id}/vote")
    public ResponseEntity<Map<String, Integer>> voteTogether(@PathVariable Long id) {
        int votes = repo.incrementVote(id);
        return ResponseEntity.ok(Map.of("togetherVotes", votes));
    }

    @PostMapping("/movies/{id}/ratings")
    public ResponseEntity<Void> addRating(@PathVariable Long id, @RequestBody CreateRatingRequest req) {
        if (req.author() == null || req.author().isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        repo.addRating(id, req);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @GetMapping("/movies/{id}/places")
    public List<WatchPlace> listPlaces(@PathVariable Long id) {
        return repo.findPlaces(id);
    }

    @PostMapping("/movies/{id}/places")
    public ResponseEntity<Void> addPlace(@PathVariable Long id, @RequestBody CreatePlaceRequest req) {
        if (req.name() == null || req.name().isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        repo.addPlace(id, req);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @DeleteMapping("/movies/{id}")
    public ResponseEntity<Void> deleteMovie(@PathVariable Long id) {
        repo.deleteMovie(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/places/{placeId}")
    public ResponseEntity<Void> deletePlace(@PathVariable Long placeId) {
        repo.deletePlace(placeId);
        return ResponseEntity.noContent().build();
    }
}
