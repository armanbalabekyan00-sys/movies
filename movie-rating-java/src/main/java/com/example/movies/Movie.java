package com.example.movies;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/** Фильм со средней оценкой. Поле ratings заполняется только в карточке фильма. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record Movie(
        Long id,
        String title,
        Integer year,
        String genre,
        String director,
        String description,
        @JsonProperty("poster_url") String posterUrl,
        @JsonProperty("avg_rating") Double avgRating,
        @JsonProperty("ratings_count") int ratingsCount,
        @JsonProperty("created_at") String createdAt,
        List<Rating> ratings
) {
    public Movie withRatings(List<Rating> list) {
        return new Movie(id, title, year, genre, director, description, posterUrl,
                avgRating, ratingsCount, createdAt, list);
    }
}
