package com.example.userservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "movie-service", url = "http://localhost:8081/movies")
public interface MovieClient {

    @GetMapping("/{id}")
    MovieResponse getMovieById(@PathVariable Long id);

    @GetMapping("/genre/{genre}")
    PageResponse<MovieResponse> getMoviesByGenre(
            @PathVariable String genre,
            @RequestParam int page,
            @RequestParam int size);
}
