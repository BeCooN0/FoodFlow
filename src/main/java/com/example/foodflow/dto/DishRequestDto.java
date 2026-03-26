package com.example.foodflow.dto;

import com.example.foodflow.entity.enums.DishStatus;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class DishRequestDto {
    private String name;
    private String description;
    private BigDecimal price;
    private DishStatus Status;
    private Long restaurantId;
}
