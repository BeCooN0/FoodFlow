package com.example.foodflow.dto;

import com.example.foodflow.entity.enums.DishStatus;
import lombok.Data;

import java.math.BigDecimal;
@Data
public class DishResponseDto {
    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
    private DishStatus Status;
    private Long restaurantId;
}
