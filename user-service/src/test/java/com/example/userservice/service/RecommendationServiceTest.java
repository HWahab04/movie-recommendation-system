package com.example.userservice.service;

import com.example.userservice.client.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RecommendationServiceTest {

    @Mock
    private RatingClient ratingClient;

    @Mock
    private MovieClient movieClient;

    @InjectMocks
    private RecommendationService service;

    private RatingResponse highRating;
    private MovieResponse actionMovie1;
    private MovieResponse actionMovie2;
    private PageResponse<MovieResponse> actionPage;

    @BeforeEach
    void setUp() {
        highRating = new RatingResponse();
        highRating.setId(1L);
        highRating.setUserId(1L);
        highRating.setMovieId(1L);
        highRating.setRating(5);

        actionMovie1 = new MovieResponse();
        actionMovie1.setId(1L);
        actionMovie1.setTitle("The Dark Knight");
        actionMovie1.setGenre("Action");

        actionMovie2 = new MovieResponse();
        actionMovie2.setId(2L);
        actionMovie2.setTitle("Die Hard");
        actionMovie2.setGenre("Action");

        actionPage = new PageResponse<>();
        actionPage.setContent(List.of(actionMovie1, actionMovie2));
    }

    @Test
    void getRecommendations_WhenUserHasHighRatedMovies_ShouldReturnTopGenreMovies() {
        when(ratingClient.getUserRatings(1L)).thenReturn(List.of(highRating));
        when(movieClient.getMovieById(1L)).thenReturn(actionMovie1);
        when(movieClient.getMoviesByGenre("Action", 0, 10)).thenReturn(actionPage);

        List<MovieResponse> recommendations = service.getRecommendations(1L);

        // actionMovie1 is already rated, so only actionMovie2 should be returned
        assertThat(recommendations).hasSize(1);
        assertThat(recommendations.get(0).getId()).isEqualTo(2L);
        assertThat(recommendations.get(0).getTitle()).isEqualTo("Die Hard");
    }

    @Test
    void getRecommendations_WhenUserHasNoHighRatedMovies_ShouldReturnDefaultGenres() {
        RatingResponse lowRating = new RatingResponse();
        lowRating.setId(2L);
        lowRating.setUserId(1L);
        lowRating.setMovieId(10L);
        lowRating.setRating(2);

        MovieResponse comedyMovie = new MovieResponse();
        comedyMovie.setId(5L);
        comedyMovie.setTitle("The Hangover");
        comedyMovie.setGenre("Comedy");

        PageResponse<MovieResponse> emptyPage = new PageResponse<>();
        emptyPage.setContent(List.of());

        PageResponse<MovieResponse> comedyPage = new PageResponse<>();
        comedyPage.setContent(List.of(comedyMovie));

        when(ratingClient.getUserRatings(1L)).thenReturn(List.of(lowRating));
        when(movieClient.getMoviesByGenre("Action", 0, 10)).thenReturn(emptyPage);
        when(movieClient.getMoviesByGenre("Comedy", 0, 10)).thenReturn(comedyPage);
        when(movieClient.getMoviesByGenre("Drama", 0, 10)).thenReturn(emptyPage);

        List<MovieResponse> recommendations = service.getRecommendations(1L);

        assertThat(recommendations).hasSize(1);
        assertThat(recommendations.get(0).getTitle()).isEqualTo("The Hangover");
    }

    @Test
    void getRecommendations_ShouldExcludeAlreadyRatedMovies() {
        when(ratingClient.getUserRatings(1L)).thenReturn(List.of(highRating));
        when(movieClient.getMovieById(1L)).thenReturn(actionMovie1);

        PageResponse<MovieResponse> pageWithOnlyRated = new PageResponse<>();
        pageWithOnlyRated.setContent(List.of(actionMovie1)); // only the rated movie
        when(movieClient.getMoviesByGenre("Action", 0, 10)).thenReturn(pageWithOnlyRated);

        List<MovieResponse> recommendations = service.getRecommendations(1L);

        assertThat(recommendations).isEmpty();
    }

    @Test
    void getRecommendations_ShouldLimitResultsToTen() {
        when(ratingClient.getUserRatings(1L)).thenReturn(List.of(highRating));
        when(movieClient.getMovieById(1L)).thenReturn(actionMovie1);

        List<MovieResponse> manyMovies = new java.util.ArrayList<>();
        for (long i = 2; i <= 20; i++) {
            MovieResponse m = new MovieResponse();
            m.setId(i);
            m.setTitle("Movie " + i);
            m.setGenre("Action");
            manyMovies.add(m);
        }

        PageResponse<MovieResponse> bigPage = new PageResponse<>();
        bigPage.setContent(manyMovies);
        when(movieClient.getMoviesByGenre("Action", 0, 10)).thenReturn(bigPage);

        List<MovieResponse> recommendations = service.getRecommendations(1L);

        assertThat(recommendations).hasSize(10);
    }
}
