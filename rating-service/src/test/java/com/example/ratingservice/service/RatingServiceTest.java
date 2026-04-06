package com.example.ratingservice.service;

import com.example.ratingservice.dto.RatingRequest;
import com.example.ratingservice.dto.RatingResponse;
import com.example.ratingservice.entity.Rating;
import com.example.ratingservice.exception.RatingNotFoundException;
import com.example.ratingservice.repository.RatingRepository;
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
class RatingServiceTest {

    @Mock
    private RatingRepository repository;

    @InjectMocks
    private RatingService service;

    private Rating rating;
    private RatingRequest request;

    @BeforeEach
    void setUp() {
        rating = new Rating();
        rating.setId(1L);
        rating.setUserId(1L);
        rating.setMovieId(1L);
        rating.setRating(5);

        request = new RatingRequest();
        request.setUserId(1L);
        request.setMovieId(1L);
        request.setRating(5);
    }

    @Test
    void create_WithValidRating_ShouldReturnRatingResponse() {
        when(repository.save(any(Rating.class))).thenReturn(rating);

        RatingResponse response = service.create(request);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getUserId()).isEqualTo(1L);
        assertThat(response.getMovieId()).isEqualTo(1L);
        assertThat(response.getRating()).isEqualTo(5);
        verify(repository).save(any(Rating.class));
    }

    @Test
    void create_WithRatingBelowOne_ShouldThrowIllegalArgumentException() {
        request.setRating(0);

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Rating must be between 1 and 5");

        verify(repository, never()).save(any());
    }

    @Test
    void create_WithRatingAboveFive_ShouldThrowIllegalArgumentException() {
        request.setRating(6);

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Rating must be between 1 and 5");

        verify(repository, never()).save(any());
    }

    @Test
    void create_WithBoundaryRatingOne_ShouldSucceed() {
        request.setRating(1);
        rating.setRating(1);
        when(repository.save(any(Rating.class))).thenReturn(rating);

        RatingResponse response = service.create(request);

        assertThat(response.getRating()).isEqualTo(1);
    }

    @Test
    void create_WithBoundaryRatingFive_ShouldSucceed() {
        request.setRating(5);
        when(repository.save(any(Rating.class))).thenReturn(rating);

        RatingResponse response = service.create(request);

        assertThat(response.getRating()).isEqualTo(5);
    }

    @Test
    void getUserRatings_WhenRatingsExist_ShouldReturnList() {
        when(repository.findByUserId(1L)).thenReturn(List.of(rating));

        List<RatingResponse> responses = service.getUserRatings(1L);

        assertThat(responses).hasSize(1);
        assertThat(responses.get(0).getUserId()).isEqualTo(1L);
    }

    @Test
    void getUserRatings_WhenNoRatings_ShouldThrowRatingNotFoundException() {
        when(repository.findByUserId(99L)).thenReturn(List.of());

        assertThatThrownBy(() -> service.getUserRatings(99L))
                .isInstanceOf(RatingNotFoundException.class)
                .hasMessageContaining("99");
    }
}
