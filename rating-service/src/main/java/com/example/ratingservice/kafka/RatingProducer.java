package com.example.ratingservice.kafka;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class RatingProducer {

    private static final Logger log = LoggerFactory.getLogger(RatingProducer.class);
    private static final String TOPIC = "rating-created";

    @Autowired
    private KafkaTemplate<String, RatingCreatedEvent> kafkaTemplate;

    public void sendRatingCreatedEvent(RatingCreatedEvent event) {
        kafkaTemplate.send(TOPIC, event);
        log.info("Published RatingCreatedEvent: {}", event);
    }
}
