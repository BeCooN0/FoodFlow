package com.example.foodflow.dto;


import com.example.foodflow.entity.enums.DeliveryStatus;
import lombok.Data;

import java.time.Instant;

@Data
public class DeliveryResponseDto {
    private Long id;
    private Long currierId;
    private Long orderId;
    private DeliveryStatus deliveryStatus;
    private Instant assignedAt;
    private Instant deliveredAt;
}
