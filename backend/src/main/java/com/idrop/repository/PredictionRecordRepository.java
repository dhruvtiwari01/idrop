package com.idrop.repository;

import com.idrop.entity.PredictionRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.Optional;

public interface PredictionRecordRepository extends JpaRepository<PredictionRecord, Long> {
    Optional<PredictionRecord> findByOrderId(Long orderId);
    @Query("select coalesce(avg(p.actualMinutes - p.predictedMinutes), 0) from PredictionRecord p where p.actualMinutes is not null")
    double averagePredictionError();
}
