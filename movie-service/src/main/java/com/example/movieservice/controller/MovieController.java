package com.example.movieservice.controller;

import com.example.movieservice.dto.MovieRequest;
import com.example.movieservice.dto.MovieResponse;
import com.example.movieservice.service.MovieService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/movies")
public class MovieController {

    @Autowired
    private MovieService service;

    @PostMapping
    public MovieResponse create(@RequestBody MovieRequest request) {
        return service.create(request);
    }

    @GetMapping("/{id}")
    public MovieResponse get(@PathVariable Long id) {
        return service.getById(id);
    }

    @GetMapping("/genre/{genre}")
    public Page<MovieResponse> getByGenre(@PathVariable String genre,
                                           @RequestParam int page,
                                           @RequestParam int size) {
        return service.getByGenre(genre, page, size);
    }
}
