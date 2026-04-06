package com.example.ratingservice.controller;

import com.example.ratingservice.dto.RatingRequest;
import com.example.ratingservice.dto.RatingResponse;
import com.example.ratingservice.service.RatingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/ratings")
public class RatingController {

    @Autowired
    private RatingService service;

    @PostMapping
    public RatingResponse create(@RequestBody RatingRequest request) {
        return service.create(request);
    }

    @GetMapping("/user/{userId}")
    public List<RatingResponse> getUserRatings(@PathVariable Long userId) {
        return service.getUserRatings(userId);
    }
}
