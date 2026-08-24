package com.idrop.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "prediction_records")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PredictionRecord {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @OneToOne(fetch = FetchType.LAZY) @JoinColumn(name = "order_id", nullable = false, unique = true) private DeliveryOrder order;
    @Column(nullable = false) private double distanceKm;
    @Column(nullable = false) private long activeOrdersAtPrediction;
    @Column(nullable = false) private int predictedMinutes;
    private Integer actualMinutes;
    @Column(nullable = false, length = 120) private String reason;
    @Column(nullable = false) private Instant createdAt;
    @PrePersist void onCreate() { if (createdAt == null) createdAt = Instant.now(); }
}
