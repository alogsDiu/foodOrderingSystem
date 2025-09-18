package com.progect.ordering.food_ordering.services;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.progect.ordering.food_ordering.models.ProcessingRequest;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class KafkaConsumerService {

    private final MarketplaceService marketplaceService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @KafkaListener(topics = "payment-responses", groupId = "payment-response-group")
    public void receivePaymentResponse(String message) {
        try {
            JsonNode jsonNode = objectMapper.readTree(message);
            Long transactionId = jsonNode.get("transactionId").asLong();
            String paymentUrl = jsonNode.get("paymentUrl").asText();

            ProcessingRequest pr = marketplaceService.getProcessingRequestById(transactionId);
            if (pr==null){
                throw new Exception("Did not find processingRequest with this id: "+transactionId);
            }
            pr.setPayment_url(paymentUrl);
            pr.setStatus(1);
            marketplaceService.saveProcessingRequest(pr);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}