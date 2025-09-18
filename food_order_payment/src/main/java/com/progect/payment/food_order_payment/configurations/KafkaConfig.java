package com.progect.payment.food_order_payment.configurations;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {

    // Defines the topic this service will SEND to
    @Bean
    public NewTopic paymentRequestsTopic() {
        return TopicBuilder.name("payment-requests")
            .partitions(1)
            .replicas(1)
            .build();
    }

    // Defines the topic this service will LISTEN to
    @Bean
    public NewTopic paymentResponsesTopic() {
        return TopicBuilder.name("payment-responses")
            .partitions(1)
            .replicas(1)
            .build();
    }
}
