package com.progect.payment.food_order_payment.services;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class KafkaProducerService {

    private final KafkaTemplate<String, String> kafkaTemplate;

    public void sendPaymentResponse(Long transactionId, String paymentUrl) {
        String message = "{\"transactionId\":" + transactionId + ", \"paymentUrl\":\"" + paymentUrl + "\"}";
        kafkaTemplate.send("payment-responses", message);
    }
}