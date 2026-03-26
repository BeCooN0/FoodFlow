package com.example.foodflow.service;

import com.example.foodflow.config.tenant.TenantContext;
import com.example.foodflow.entity.Order;
import com.example.foodflow.entity.enums.OrderStatus;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class RestaurantConsumerService {

    private final ObjectMapper objectMapper;
    private final RestaurantService restaurantService;

    @KafkaListener(topics = "orders", groupId = "restaurant-group")
    public void consumeNewOrder(
            @Payload String message,
            @Header(name = "X-Tenant-ID", required = false) byte[] tenantIdBytes) {

        if (tenantIdBytes != null) {
            String tenantId = new String(tenantIdBytes);
            TenantContext.setTenantId(tenantId);
            log.debug("Kafka-ს მესიჯი მუშავდება ტენანტისთვის: {}", tenantId);
        }

        try {
            Order order = objectMapper.readValue(message, Order.class);

            if (order.getStatus().equals(OrderStatus.CREATED)) {
                log.info("რესტორნის კონსიუმერმა მიიღო ახალი შეკვეთა (ID: {})", order.getId());
                restaurantService.prepareFood(order);
            }
        } catch (Exception e) {
            log.error("შეცდომა რესტორნის კონსიუმერში: {}", e.getMessage());
        } finally {
            TenantContext.clear();
        }
    }
}