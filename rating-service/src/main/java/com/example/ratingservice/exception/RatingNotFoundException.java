package com.example.ratingservice.exception;

public class RatingNotFoundException extends RuntimeException {
    public RatingNotFoundException(String message) { super(message); }
}
