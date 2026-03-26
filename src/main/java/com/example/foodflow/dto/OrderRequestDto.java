package com.example.foodflow.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class OrderRequestDto {
    private Long userId;
    private Long restaurantId;
    private Double consumerLat;
    private Double consumerLon;
    private List<Long> dishIds;
    private BigDecimal totalPrice;
}