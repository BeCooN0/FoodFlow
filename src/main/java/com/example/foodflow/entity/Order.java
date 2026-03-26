package com.example.foodflow.entity;

import com.example.foodflow.entity.enums.OrderStatus;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.TenantId;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Entity
@Table(name = "orders")
@Data
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;
    private Long restaurantId;
    private Double consumerLat;
    private Double consumerLon;

    @ElementCollection
    @CollectionTable(name = "order_dishes", joinColumns = @JoinColumn(name = "order_id"))
    @Column(name = "dish_id")
    private List<Long> dishIds;

    @Enumerated(EnumType.STRING)
    private OrderStatus status;

    private BigDecimal totalPrice;

    @Column(unique = true)
    private String idempotencyKey;

    private Instant createdAt;

    @TenantId
    @Column(name = "tenant_id")
    private String tenantId;
}