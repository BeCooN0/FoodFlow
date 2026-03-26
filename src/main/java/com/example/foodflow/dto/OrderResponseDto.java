package com.example.foodflow.dto;

import com.example.foodflow.entity.enums.OrderStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Data
public class OrderResponseDto {
    private Long id;
    private Long userId;
    private Long restaurantId;
    private Double consumerLat;
    private Double consumerLon;
    private List<Long> dishIds;
    private BigDecimal totalPrice;
}