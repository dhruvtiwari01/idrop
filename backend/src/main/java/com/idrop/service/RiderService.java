package com.idrop.service;

import com.idrop.entity.Rider;
import com.idrop.exception.AppException;
import com.idrop.repository.RiderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RiderService {
    private final RiderRepository riderRepository;
    private final PasswordEncoder passwordEncoder;

    public Rider registerRider(Rider rider) {
        rider.setStatus("PENDING");
        rider.setPassword(passwordEncoder.encode(rider.getPassword()));
        return riderRepository.save(rider);
    }

    public List<Rider> getPendingRiders() {
        return riderRepository.findByStatus("PENDING");
    }

    public Rider approveRider(Long id) {
        Rider rider = riderRepository.findById(id)
                .orElseThrow(() -> new AppException("Rider not found", HttpStatus.NOT_FOUND));
        rider.setStatus("APPROVED");
        return riderRepository.save(rider);
    }
}
