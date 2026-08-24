package com.idrop.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.time.Instant;
import java.util.Map;

@RestController
@RequestMapping("/api/public")
public class StatusController {
    @GetMapping("/status")
    public Map<String, Object> status() {
        return Map.of("status", "running", "time", Instant.now().toString());
    }
}
