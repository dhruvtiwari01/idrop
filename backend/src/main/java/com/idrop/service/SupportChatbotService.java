package com.idrop.service;

import com.idrop.dto.*;
import org.springframework.stereotype.Service;

@Service
public class SupportChatbotService {
    public ChatResponse reply(ChatRequest request) {
        String message = request.message() == null ? "" : request.message().toLowerCase();
        if (message.contains("late") || message.contains("delay")) {
            return new ChatResponse("Your delivery may be delayed due to traffic or rider load. I recommend tracking the order live and notifying support if ETA crosses 15 minutes.", "DELAY_HELP", "Open live tracking.");
        }
        if (message.contains("status") || message.contains("where")) {
            return new ChatResponse("Use the tracking page with your order number to see the latest movement and rider position.", "ORDER_STATUS", "Track order " + safe(request.orderNumber()));
        }
        if (message.contains("rider")) {
            return new ChatResponse("Rider support can check workload, location sync, and assignment fairness from the operations panel.", "RIDER_SUPPORT", "Refresh rider workload.");
        }
        return new ChatResponse("I can help with order status, delays, rider issues, and delivery troubleshooting.", "FAQ", "Ask about status, delay, rider, or delivery issue.");
    }

    private String safe(String value) {
        return value == null || value.isBlank() ? "" : value;
    }
}
