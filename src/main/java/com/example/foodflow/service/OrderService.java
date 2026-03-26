package com.example.foodflow.service;

import com.example.foodflow.client.PaymentClient;
import com.example.foodflow.dto.OrderRequestDto;
import com.example.foodflow.entity.Order;
import com.example.foodflow.entity.OutboxEvent;
import com.example.foodflow.entity.enums.OrderStatus;
import com.example.foodflow.entity.enums.OutboxEventStatus;
import com.example.foodflow.repository.OrderRepository;
import com.example.foodflow.repository.OutboxEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;
    private final OutboxEventRepository outboxEventRepository;
    private final PaymentClient paymentClient;
    private final ObjectMapper objectMapper;

    @Transactional
    public void createOrder(OrderRequestDto dto, String idempotencyKey) {

        if (orderRepository.existsByIdempotencyKey(idempotencyKey)) {
            log.warn("შეკვეთა ამ გასაღებით უკვე არსებობს: {}", idempotencyKey);
            return;
        }

        try {
            log.info("ვუკავშირდებით Payment Service-ს ფულის ჩამოსაჭრელად...");
            paymentClient.processPayment(dto.getUserId(), dto.getTotalPrice());
        } catch (Exception e) {
            log.error("გადახდა ვერ განხორციელდა. შეკვეთა უარყოფილია.");
            throw new RuntimeException("Payment failed", e);
        }

        Order order = new Order();
        order.setRestaurantId(dto.getRestaurantId());
        order.setConsumerLat(dto.getConsumerLat());
        order.setConsumerLon(dto.getConsumerLon());
        order.setTotalPrice(dto.getTotalPrice());
        order.setIdempotencyKey(idempotencyKey);
        order.setStatus(OrderStatus.CREATED);
        order.setCreatedAt(Instant.now());

        Order savedOrder = orderRepository.save(order);

        try {
            OutboxEvent event = new OutboxEvent();
            event.setAggregateId(savedOrder.getId().toString());
            event.setAggregateType("ORDER");
            event.setPayload(objectMapper.writeValueAsString(savedOrder));
            event.setStatus(OutboxEventStatus.PENDING);

            outboxEventRepository.save(event);

            log.info("შეკვეთა (ID: {}) წარმატებით შეიქმნა და Event ჩაიწერა Outbox-ში", savedOrder.getId());
        } catch (Exception e) {
            log.error("ვერ მოხერხდა Outbox Event-ის შენახვა. ვაკეთებთ Rollback-ს.", e);
            throw new RuntimeException("Failed to save Outbox Event", e);
        }
    }
}