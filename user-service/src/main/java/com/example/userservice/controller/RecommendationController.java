package com.example.userservice.controller;

import com.example.userservice.client.MovieResponse;
import com.example.userservice.service.RecommendationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/recommendations")
public class RecommendationController {

    @Autowired
    private RecommendationService service;

    @GetMapping("/user/{userId}")
    public List<MovieResponse> getRecommendations(@PathVariable Long userId) {
        return service.getRecommendations(userId);
    }
}
