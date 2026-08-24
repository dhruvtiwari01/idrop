package com.idrop.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "order_status_history")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class OrderStatusHistory {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "order_id", nullable = false) private DeliveryOrder order;
    @Enumerated(EnumType.STRING) @Column(length = 30) private OrderStatus oldStatus;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 30) private OrderStatus newStatus;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "changed_by") private AppUser changedBy;
    @Column(length = 255) private String note;
    @Column(nullable = false) private Instant changedAt;
    @PrePersist void onCreate() { if (changedAt == null) changedAt = Instant.now(); }
}
