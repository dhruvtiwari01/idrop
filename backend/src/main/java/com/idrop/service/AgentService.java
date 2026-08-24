package com.idrop.service;

import com.idrop.dto.*;
import com.idrop.entity.DeliveryAgent;
import com.idrop.exception.AppException;
import com.idrop.repository.DeliveryAgentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AgentService {
    private final DeliveryAgentRepository agentRepository;

    @Transactional
    public AgentResponse updateLocation(String email, UpdateLocationRequest request) {
        DeliveryAgent agent = agentRepository.findByUserEmail(email).orElseThrow(() -> new AppException("Agent profile not found", HttpStatus.NOT_FOUND));
        agent.setCurrentLat(request.lat());
        agent.setCurrentLng(request.lng());
        return toResponse(agent);
    }

    @Transactional(readOnly = true)
    public List<AgentResponse> all() { return agentRepository.findAll().stream().map(this::toResponse).toList(); }

    private AgentResponse toResponse(DeliveryAgent a) {
        return new AgentResponse(a.getId(), a.getUser().getName(), a.isAvailable(), a.getActiveOrders(), a.getCompletedOrders(), a.getRating(), a.getCurrentLat(), a.getCurrentLng());
    }
}
