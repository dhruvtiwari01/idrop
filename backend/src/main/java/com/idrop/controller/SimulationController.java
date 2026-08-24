package com.idrop.controller;

import com.idrop.dto.*;
import com.idrop.service.DigitalTwinSimulationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/simulation")
@RequiredArgsConstructor
public class SimulationController {
    private final DigitalTwinSimulationService simulationService;

    @PostMapping
    public SimulationResponse simulate(@RequestBody SimulationRequest request) {
        return simulationService.simulate(request);
    }
}
