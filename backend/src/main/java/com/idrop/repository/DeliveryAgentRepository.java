package com.idrop.repository;

import com.idrop.entity.DeliveryAgent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface DeliveryAgentRepository extends JpaRepository<DeliveryAgent, Long> {
    Optional<DeliveryAgent> findByUserEmail(String email);
    @Query("select a from DeliveryAgent a join fetch a.user where a.available = true and a.activeOrders < 5")
    List<DeliveryAgent> findAssignableAgents();
}
