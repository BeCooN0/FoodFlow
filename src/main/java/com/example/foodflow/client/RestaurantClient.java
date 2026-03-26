package com.example.foodflow.client;

import com.example.foodflow.dto.RestaurantResponseDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;


@FeignClient(name = "restaurant-service", url = "${restaurant.service.url:http://localhost:8081}")
public interface RestaurantClient {

    @GetMapping("/api/restaurants/{id}")
    RestaurantResponseDto getRestaurantById(@PathVariable("id") Long id);
}