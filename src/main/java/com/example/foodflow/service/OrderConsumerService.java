package com.example.foodflow.service;

import com.example.foodflow.entity.Order;
import com.example.foodflow.entity.enums.OrderStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderConsumerService {

    private final ObjectMapper objectMapper;
    private final SimpMessagingTemplate messagingTemplate;


    @KafkaListener(topics = "orders", groupId = "notification-group")
    public void consumeOrder(String message) {
        try {
            Order order = objectMapper.readValue(message, Order.class);

            if (!order.getStatus().equals(OrderStatus.CREATED)) {
                log.debug("ვაიგნორებთ შეტყობინებას შეკვეთაზე (ID: {}), რადგან სტატუსი არ არის CREATED", order.getId());
                return;
            }

            log.info("🔔 Kafka-დან მივიღეთ ახალი შეკვეთა (ID: {})! ვატყობინებთ რესტორანს (ID: {})",
                    order.getId(), order.getRestaurantId());

            String destination = "/queue/restaurant/" + order.getRestaurantId() + "/orders";

            String notificationMessage = String.format("ახალი შეკვეთა მიღებულია! შეკვეთის ID: %d", order.getId());
            messagingTemplate.convertAndSend(destination, notificationMessage);

        } catch (Exception e) {
            log.error("ვერ მოხერხდა Kafka-ს მესიჯის წაკითხვა OrderConsumerService-ში: {}", message, e);
        }
    }
}