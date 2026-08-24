package com.idrop.repository;

import com.idrop.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OrderRepository extends JpaRepository<DeliveryOrder, Long> {
    List<DeliveryOrder> findByUserEmailOrderByCreatedAtDesc(String email);
    List<DeliveryOrder> findByAgentUserEmailOrderByCreatedAtDesc(String email);
    long countByStatusIn(List<OrderStatus> statuses);
}
