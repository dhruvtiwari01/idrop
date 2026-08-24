package com.idrop.controller;

import com.idrop.dto.AssignmentDecisionResponse;
import com.idrop.repository.DeliveryAgentRepository;
import com.idrop.service.AssignmentScoreCalculator;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/assignment")
@RequiredArgsConstructor
public class AssignmentController {
    private final DeliveryAgentRepository agentRepository;
    private final AssignmentScoreCalculator scoreCalculator;

    @GetMapping("/preview")
    public AssignmentDecisionResponse preview(@RequestParam double pickupLat, @RequestParam double pickupLng) {
        return scoreCalculator.selectBest(agentRepository.findAssignableAgents(), pickupLat, pickupLng);
    }
}
