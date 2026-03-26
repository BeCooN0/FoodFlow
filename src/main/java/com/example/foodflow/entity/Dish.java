package com.example.foodflow.entity;

import com.example.foodflow.entity.enums.DishStatus;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.TenantId;

import java.math.BigDecimal;

@Entity
@Table(name = "dishes")
@Data
public class Dish {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String description;
    private BigDecimal price;
    private Long restaurantId;

    @Enumerated(EnumType.STRING)
    private DishStatus status;

    @TenantId
    @Column(name = "tenant_id")
    private String tenantId;
}