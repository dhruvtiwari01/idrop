package com.idrop.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EventPublisherService {
    private final KafkaTemplate<String, String> kafkaTemplate;
    @Value("${app.kafka-enabled:false}") private boolean kafkaEnabled;

    public void publish(String topic, String key, String payload) {
        if (!kafkaEnabled) {
            return;
        }
        kafkaTemplate.send(topic, key, payload);
    }
}
