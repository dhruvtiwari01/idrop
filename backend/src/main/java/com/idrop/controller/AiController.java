package com.idrop.controller;

import com.idrop.dto.*;
import com.idrop.service.AiEtaPredictionService;
import com.idrop.service.SupportChatbotService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiController {
    private final AiEtaPredictionService etaPredictionService;
    private final SupportChatbotService chatbotService;

    @PostMapping("/eta")
    public EtaPredictionResponse eta(@RequestBody EtaPredictionRequest request) {
        return etaPredictionService.predict(request);
    }

    @PostMapping("/chat")
    public ChatResponse chat(@RequestBody ChatRequest request) {
        return chatbotService.reply(request);
    }
}
