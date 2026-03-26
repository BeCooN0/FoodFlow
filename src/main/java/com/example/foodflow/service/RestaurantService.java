package com.example.foodflow.service;

import com.example.foodflow.entity.Order;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class RestaurantService {

    private final RestaurantProducerService restaurantProducerService;

    @Async
    public void prepareFood(Order order) {
        try {
            log.info("რესტორანმა დაიწყო შეკვეთის (ID: {}) მომზადება...", order.getId());

            Thread.sleep(10000);

            log.info(" შეკვეთა (ID: {}) მზადაა! ვიძახებთ პროდიუსერს...", order.getId());

            restaurantProducerService.sendOrderReadyEvent(order);

        } catch (InterruptedException e) {
            log.error("საჭმლის მომზადების პროცესი შეწყდა შეცდომით", e);
            Thread.currentThread().interrupt();
        }
    }
}