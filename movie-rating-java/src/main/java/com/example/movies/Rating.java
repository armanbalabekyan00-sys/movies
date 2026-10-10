package com.example.movies;

import com.fasterxml.jackson.annotation.JsonProperty;

public record Rating(
        Long id,
        String author,
        int score,
        String comment,
        @JsonProperty("created_at") String createdAt
) {
}
