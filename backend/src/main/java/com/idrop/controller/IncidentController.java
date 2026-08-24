package com.idrop.controller;

import com.idrop.dto.IncidentAlertResponse;
import com.idrop.service.IncidentPredictionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/admin/incidents")
@RequiredArgsConstructor
public class IncidentController {
    private final IncidentPredictionService incidentPredictionService;

    @GetMapping
    public List<IncidentAlertResponse> alerts() {
        return incidentPredictionService.detect();
    }
}
