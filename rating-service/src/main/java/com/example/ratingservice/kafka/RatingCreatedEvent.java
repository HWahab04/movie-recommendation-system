package com.example.ratingservice.kafka;

public class RatingCreatedEvent {
    private Long ratingId;
    private Long userId;
    private Long movieId;
    private int rating;

    public RatingCreatedEvent() {}

    public RatingCreatedEvent(Long ratingId, Long userId, Long movieId, int rating) {
        this.ratingId = ratingId;
        this.userId = userId;
        this.movieId = movieId;
        this.rating = rating;
    }

    public Long getRatingId() { return ratingId; }
    public void setRatingId(Long ratingId) { this.ratingId = ratingId; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Long getMovieId() { return movieId; }
    public void setMovieId(Long movieId) { this.movieId = movieId; }
    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }

    @Override
    public String toString() {
        return "RatingCreatedEvent{ratingId=" + ratingId + ", userId=" + userId +
               ", movieId=" + movieId + ", rating=" + rating + "}";
    }
}
