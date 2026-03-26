package com.example.foodflow.service;

import com.example.foodflow.entity.Order;
import com.example.foodflow.entity.enums.OrderStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

@Service
@RequiredArgsConstructor
@Slf4j
public class CourierConsumerService {

    private final ObjectMapper objectMapper;
    private final CourierService courierService;

    @KafkaListener(topics = "orders", groupId = "courier-group")
    public void listenForReadyOrders(String message) {
        try {
            Order order = objectMapper.readValue(message, Order.class);

            if (order.getStatus().equals(OrderStatus.READY_FOR_PICKUP)) {
                log.info("🛵 შეკვეთა (ID: {}) მზადაა! ვეძებთ უახლოეს კურიერს...", order.getId());

                courierService.assignCourierToOrder(order);
            }
        } catch (Exception e) {
            log.error("კურიერის კონსიუმერმა ვერ წაიკითხა მესიჯი: {}", message, e);
        }
    }
}