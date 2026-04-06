package com.example.movieservice.service;

import com.example.movieservice.dto.MovieRequest;
import com.example.movieservice.dto.MovieResponse;
import com.example.movieservice.entity.Movie;
import com.example.movieservice.exception.MovieNotFoundException;
import com.example.movieservice.repository.MovieRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MovieServiceTest {

    @Mock
    private MovieRepository repository;

    @InjectMocks
    private MovieService service;

    private Movie movie;
    private MovieRequest request;

    @BeforeEach
    void setUp() {
        movie = new Movie();
        movie.setId(1L);
        movie.setTitle("The Dark Knight");
        movie.setGenre("Action");

        request = new MovieRequest();
        request.setTitle("The Dark Knight");
        request.setGenre("Action");
    }

    @Test
    void create_ShouldReturnMovieResponse() {
        when(repository.save(any(Movie.class))).thenReturn(movie);

        MovieResponse response = service.create(request);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getTitle()).isEqualTo("The Dark Knight");
        assertThat(response.getGenre()).isEqualTo("Action");
        verify(repository).save(any(Movie.class));
    }

    @Test
    void getById_WhenMovieExists_ShouldReturnMovieResponse() {
        when(repository.findById(1L)).thenReturn(Optional.of(movie));

        MovieResponse response = service.getById(1L);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getTitle()).isEqualTo("The Dark Knight");
    }

    @Test
    void getById_WhenMovieNotFound_ShouldThrowMovieNotFoundException() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getById(99L))
                .isInstanceOf(MovieNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void getByGenre_ShouldReturnPageOfMovieResponses() {
        Page<Movie> moviePage = new PageImpl<>(List.of(movie));
        when(repository.findByGenre(eq("Action"), any(Pageable.class))).thenReturn(moviePage);

        Page<MovieResponse> result = service.getByGenre("Action", 0, 10);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getGenre()).isEqualTo("Action");
    }

    @Test
    void getByGenre_WhenNoMovies_ShouldReturnEmptyPage() {
        Page<Movie> emptyPage = new PageImpl<>(List.of());
        when(repository.findByGenre(eq("Horror"), any(Pageable.class))).thenReturn(emptyPage);

        Page<MovieResponse> result = service.getByGenre("Horror", 0, 10);

        assertThat(result.getContent()).isEmpty();
    }
}
