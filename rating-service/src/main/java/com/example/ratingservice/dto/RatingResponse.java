package com.example.ratingservice.dto;

public class RatingResponse {
    private Long id;
    private Long userId;
    private Long movieId;
    private int rating;

    public RatingResponse(Long id, Long userId, Long movieId, int rating) {
        this.id = id;
        this.userId = userId;
        this.movieId = movieId;
        this.rating = rating;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Long getMovieId() { return movieId; }
    public void setMovieId(Long movieId) { this.movieId = movieId; }
    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }
}
