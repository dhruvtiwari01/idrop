package com.idrop.controller;

import com.idrop.dto.GamificationResponse;
import com.idrop.service.GamificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/riders/gamification")
@RequiredArgsConstructor
public class GamificationController {
    private final GamificationService gamificationService;

    @GetMapping("/{riderId}")
    public GamificationResponse profile(@PathVariable Long riderId) {
        return gamificationService.profile(riderId);
    }
}
