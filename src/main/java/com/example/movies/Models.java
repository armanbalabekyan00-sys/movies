package com.example.movies;

import java.time.LocalDateTime;
import java.util.List;

public class Models {

    public record MovieSummary(
        Long id,
        String title,
        String contentType,
        String genre,
        int releaseYear,
        String description,
        String posterUrl,
        String trailerUrl,
        String watchUrl,
        int togetherVotes,
        double avgRating,
        int ratingCount,
        int placeCount,
        LocalDateTime createdAt
    ) {}

    public record Rating(
        Long id,
        Long movieId,
        String author,
        int score,
        String comment,
        LocalDateTime createdAt
    ) {}

    public record WatchPlace(
        Long id,
        Long movieId,
        String name,
        String placeType,
        String url,
        String note,
        LocalDateTime createdAt
    ) {}

    public record MovieDetail(
        MovieSummary movie,
        List<Rating> ratings,
        List<WatchPlace> places
    ) {}

    public record CreateMovieRequest(
        String title,
        String contentType,
        String genre,
        int releaseYear,
        String description,
        String posterUrl,
        String trailerUrl,
        String watchUrl
    ) {}

    public record CreateRatingRequest(
        String author,
        int score,
        String comment
    ) {}

    public record CreatePlaceRequest(
        String name,
        String placeType,
        String url,
        String note
    ) {}
}
