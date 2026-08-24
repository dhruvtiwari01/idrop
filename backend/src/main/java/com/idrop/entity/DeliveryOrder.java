package com.idrop.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;

@Entity
@Table(name = "orders")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DeliveryOrder {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, unique = true, length = 40) private String orderNumber;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "user_id", nullable = false) private AppUser user;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "agent_id") private DeliveryAgent agent;
    @Column(nullable = false, length = 255) private String pickupAddress;
    @Column(nullable = false) private double pickupLat;
    @Column(nullable = false) private double pickupLng;
    @Column(nullable = false, length = 255) private String dropAddress;
    @Column(nullable = false) private double dropLat;
    @Column(nullable = false) private double dropLng;
    @Column(nullable = false, precision = 10, scale = 2) private BigDecimal amount;
    @Column(nullable = false) private int itemCount;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 30) private OrderStatus status;
    @Column(nullable = false) private double routeDistanceKm;
    @Column(nullable = false) private int predictedEtaMinutes;
    private Integer actualDeliveryMinutes;
    @Column(nullable = false, length = 120) private String explainabilityReason;
    @Column(nullable = false) private Instant createdAt;
    private Instant assignedAt;
    private Instant deliveredAt;
    @Column(nullable = false) private Instant updatedAt;
    @PrePersist void onCreate() { createdAt = Instant.now(); updatedAt = createdAt; if (status == null) status = OrderStatus.PENDING; }
    @PreUpdate void onUpdate() { updatedAt = Instant.now(); if (deliveredAt != null && actualDeliveryMinutes == null) actualDeliveryMinutes = (int) Duration.between(createdAt, deliveredAt).toMinutes(); }
}
