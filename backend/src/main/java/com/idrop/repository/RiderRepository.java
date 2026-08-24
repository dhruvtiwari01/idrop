package com.idrop.repository;

import com.idrop.entity.Rider;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RiderRepository extends JpaRepository<Rider, Long> {
    Rider findByEmail(String email);
    List<Rider> findByStatus(String status);
}
