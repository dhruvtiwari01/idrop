package com.idrop.controller;

import com.idrop.dto.TrackingUpdate;
import com.idrop.service.RedisCacheService;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tracking")
@RequiredArgsConstructor
public class TrackingController {
    private final RedisCacheService redisCacheService;
    private final SimpMessagingTemplate messagingTemplate;

    @PostMapping("/riders/{riderId}/location")
    public TrackingUpdate updateLocation(@PathVariable Long riderId, @RequestBody TrackingUpdate update) {
        redisCacheService.cacheRiderLocation(riderId, update.getLatitude(), update.getLongitude());
        messagingTemplate.convertAndSend("/topic/tracking", update);
        if (update.getOrderId() != null) {
            messagingTemplate.convertAndSend("/topic/orders/" + update.getOrderId(), update);
        }
        return update;
    }
}
