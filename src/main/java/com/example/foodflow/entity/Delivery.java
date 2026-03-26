package com.example.foodflow.entity;

import com.example.foodflow.entity.enums.DeliveryStatus;
import jakarta.persistence.*;
import lombok.Data;
import java.time.Instant;

@Entity
@Table(name = "deliveries")
@Data
public class Delivery {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long orderId;

    private String courierId;

    @Enumerated(EnumType.STRING)
    private DeliveryStatus status;

    private Instant assignedAt;
    private Instant deliveredAt;
}