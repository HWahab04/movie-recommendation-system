package com.example.userservice.kafka;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class RatingCreatedConsumer {

    private static final Logger log = LoggerFactory.getLogger(RatingCreatedConsumer.class);

    @KafkaListener(topics = "rating-created", groupId = "user-service-group")
    public void handleRatingCreated(RatingCreatedEvent event) {
        log.info("Received RatingCreatedEvent: {}", event);
        log.info("User {} rated movie {} with score {}", event.getUserId(), event.getMovieId(), event.getRating());
    }
}
