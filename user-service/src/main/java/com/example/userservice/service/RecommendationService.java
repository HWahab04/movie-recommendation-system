package com.example.userservice.service;

import com.example.userservice.client.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class RecommendationService {

    @Autowired
    private RatingClient ratingClient;

    @Autowired
    private MovieClient movieClient;

    public List<MovieResponse> getRecommendations(Long userId) {
        List<RatingResponse> ratings = ratingClient.getUserRatings(userId);
        Set<Long> ratedMovieIds = getRatedMovieIds(ratings);
        String topGenre = getTopGenre(ratings);

        return topGenre != null
                ? getTopGenreRecommendations(topGenre, ratedMovieIds)
                : getDefaultRecommendations(ratedMovieIds);
    }

    private Set<Long> getRatedMovieIds(List<RatingResponse> ratings) {
        return ratings.stream()
                .map(RatingResponse::getMovieId)
                .collect(Collectors.toSet());
    }

    private String getTopGenre(List<RatingResponse> ratings) {
        return countHighRatedGenres(ratings).entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);
    }

    private Map<String, Long> countHighRatedGenres(List<RatingResponse> ratings) {
        return ratings.stream()
                .filter(r -> r.getRating() >= 4)
                .map(r -> movieClient.getMovieById(r.getMovieId()).getGenre())
                .collect(Collectors.groupingBy(g -> g, Collectors.counting()));
    }

    private List<MovieResponse> getTopGenreRecommendations(String genre, Set<Long> ratedMovieIds) {
        return movieClient.getMoviesByGenre(genre, 0, 10).getContent().stream()
                .filter(m -> !ratedMovieIds.contains(m.getId()))
                .distinct()
                .limit(10)
                .toList();
    }

    private List<MovieResponse> getDefaultRecommendations(Set<Long> ratedMovieIds) {
        return List.of("Action", "Comedy", "Drama").stream()
                .flatMap(g -> movieClient.getMoviesByGenre(g, 0, 10).getContent().stream())
                .filter(m -> !ratedMovieIds.contains(m.getId()))
                .distinct()
                .limit(10)
                .toList();
    }
}
