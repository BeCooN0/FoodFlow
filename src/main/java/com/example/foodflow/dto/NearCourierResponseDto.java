package com.example.foodflow.dto;

import lombok.Data;

@Data
public class NearCourierResponseDto {
    private Double distance;
    private Double lan;
    private Double lat;
}
