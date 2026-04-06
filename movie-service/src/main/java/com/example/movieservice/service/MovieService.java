package com.example.movieservice.service;

import com.example.movieservice.dto.MovieRequest;
import com.example.movieservice.dto.MovieResponse;
import com.example.movieservice.entity.Movie;
import com.example.movieservice.exception.MovieNotFoundException;
import com.example.movieservice.repository.MovieRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

@Service
public class MovieService {

    @Autowired
    private MovieRepository repository;

    public MovieResponse create(MovieRequest request) {
        Movie movie = new Movie();
        movie.setTitle(request.getTitle());
        movie.setGenre(request.getGenre());
        return toResponse(repository.save(movie));
    }

    public MovieResponse getById(Long id) {
        return toResponse(repository.findById(id)
                .orElseThrow(() -> new MovieNotFoundException("Movie not found with id " + id)));
    }

    public Page<MovieResponse> getByGenre(String genre, int page, int size) {
        return repository.findByGenre(genre, PageRequest.of(page, size))
                .map(this::toResponse);
    }

    private MovieResponse toResponse(Movie movie) {
        return new MovieResponse(movie.getId(), movie.getTitle(), movie.getGenre());
    }
}
