package com.example.userservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@FeignClient(name = "rating-service", url = "http://localhost:8082/ratings")
public interface RatingClient {

    @GetMapping("/user/{userId}")
    List<RatingResponse> getUserRatings(@PathVariable Long userId);
}
