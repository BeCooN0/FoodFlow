package com.example.foodflow.dto;

import lombok.Data;

@Data
public class RestaurantResponseDto {
    private Long id;
    private String name;
    private Double lon;
    private Double lat;
    private String address;
}
