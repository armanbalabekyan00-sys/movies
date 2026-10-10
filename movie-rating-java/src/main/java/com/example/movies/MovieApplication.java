package com.example.movies;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class MovieApplication {

    public static void main(String[] args) {
        SpringApplication.run(MovieApplication.class, args);
    }

    /** Заполняем базу несколькими фильмами при первом запуске. */
    @Bean
    CommandLineRunner seed(MovieRepository repo) {
        return args -> repo.seedIfEmpty();
    }
}
