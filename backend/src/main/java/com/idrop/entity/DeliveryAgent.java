package com.idrop.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "delivery_agents")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DeliveryAgent {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @OneToOne(fetch = FetchType.LAZY) @JoinColumn(name = "user_id", nullable = false, unique = true) private AppUser user;
    @Column(nullable = false) private boolean available;
    @Column(nullable = false) private int activeOrders;
    @Column(nullable = false) private int completedOrders;
    @Column(nullable = false) private double rating;
    @Column(nullable = false) private double currentLat;
    @Column(nullable = false) private double currentLng;
    @Column(nullable = false) private Instant updatedAt;
    @PrePersist @PreUpdate void touch() { updatedAt = Instant.now(); }
}
