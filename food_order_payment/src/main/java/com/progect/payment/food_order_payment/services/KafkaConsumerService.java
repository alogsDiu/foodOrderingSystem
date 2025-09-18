package com.progect.payment.food_order_payment.services;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class KafkaConsumerService {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final PaymentCreationService paymentCreationService ;
    private final KafkaProducerService kafkaProducerService;

    @KafkaListener(topics = "payment-requests", groupId = "payment-requests-group")
    public void receivePaymentRequest(String message) {
        try {
            JsonNode jsonNode = objectMapper.readTree(message);
            Long transactionId = jsonNode.get("transactionId").asLong();
            double totalPrice = jsonNode.get("totalPrice").asDouble();

            String paymentUrl = paymentCreationService.getCreatedUrl(totalPrice);

            kafkaProducerService.sendPaymentResponse(transactionId,paymentUrl);
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}