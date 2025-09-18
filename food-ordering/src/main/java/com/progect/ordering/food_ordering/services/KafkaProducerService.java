package com.progect.ordering.food_ordering.services;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class KafkaProducerService {

    private final KafkaTemplate<String, String> kafkaTemplate;

    public void sendPaymentRequest(Long transactionId, double totalPrice) {
        String message = "{\"transactionId\":" + transactionId + ", \"totalPrice\":" + totalPrice + "}";
        kafkaTemplate.send("payment-requests", message);
    }
}