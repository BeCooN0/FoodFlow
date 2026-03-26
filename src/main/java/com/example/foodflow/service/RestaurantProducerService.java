package com.example.foodflow.service;

import com.example.foodflow.entity.Order;
import com.example.foodflow.entity.enums.OrderStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

@Service
@RequiredArgsConstructor
@Slf4j
public class RestaurantProducerService {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    private final String kafkaTopic = "orders";

    public void sendOrderReadyEvent(Order order) {
        try {
            order.setStatus(OrderStatus.READY_FOR_PICKUP);

            String payload = objectMapper.writeValueAsString(order);

            kafkaTemplate.send(kafkaTopic, order.getId().toString(), payload);

            log.info("რესტორანმა დაასრულა შეკვეთის (ID: {}) მომზადება და ივენთი გაიგზავნა Kafka-ში", order.getId());

        } catch (Exception e) {
            log.error("ვერ მოხერხდა READY_FOR_PICKUP ივენთის გაგზავნა Kafka-ში", e);
        }
    }
}