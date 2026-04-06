package com.example.ratingservice.service;

import com.example.ratingservice.dto.RatingRequest;
import com.example.ratingservice.dto.RatingResponse;
import com.example.ratingservice.entity.Rating;
import com.example.ratingservice.exception.RatingNotFoundException;
import com.example.ratingservice.kafka.RatingCreatedEvent;
import com.example.ratingservice.kafka.RatingProducer;
import com.example.ratingservice.repository.RatingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class RatingService {

    @Autowired
    private RatingRepository repository;

    @Autowired
    private RatingProducer ratingProducer;

    public RatingResponse create(RatingRequest request) {
        if (request.getRating() < 1 || request.getRating() > 5)
            throw new IllegalArgumentException("Rating must be between 1 and 5");
        Rating rating = new Rating();
        rating.setUserId(request.getUserId());
        rating.setMovieId(request.getMovieId());
        rating.setRating(request.getRating());
        RatingResponse response = toResponse(repository.save(rating));
        ratingProducer.sendRatingCreatedEvent(
                new RatingCreatedEvent(response.getId(), response.getUserId(), response.getMovieId(), response.getRating())
        );
        return response;
    }

    public List<RatingResponse> getUserRatings(Long userId) {
        List<Rating> ratings = repository.findByUserId(userId);
        if (ratings.isEmpty())
            throw new RatingNotFoundException("No ratings found for user " + userId);
        return ratings.stream().map(this::toResponse).toList();
    }

    private RatingResponse toResponse(Rating rating) {
        return new RatingResponse(rating.getId(), rating.getUserId(), rating.getMovieId(), rating.getRating());
    }
}
