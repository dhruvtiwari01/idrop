package com.idrop.controller;

import com.idrop.dto.TrackingUpdate;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;

@Controller
public class TrackingWebSocketController {
    @MessageMapping("/tracking")
    @SendTo("/topic/tracking")
    public TrackingUpdate trackOrder(TrackingUpdate update) {
        return update;
    }
}
