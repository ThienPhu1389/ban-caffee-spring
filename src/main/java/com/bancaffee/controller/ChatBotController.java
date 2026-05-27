package com.bancaffee.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;
import java.util.Map;

@Controller
@RequestMapping("/chatbot")
public class ChatBotController {
    private final RestClient restClient;
    private final String aiUrl;
    public ChatBotController(RestClient.Builder builder, @Value("${app.ai.url}") String aiUrl) {
        this.restClient = builder.build();
        this.aiUrl = aiUrl;
    }

    @PostMapping(value = "/recommendation", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public Map<String, Object> getRecommendation(@RequestParam String message) {
        try {
            Map response = restClient.post().uri(aiUrl).contentType(MediaType.APPLICATION_JSON).body(Map.of("message", message)).retrieve().body(Map.class);
            Object aiMessage = response == null ? "Server AI đang bận." : response.getOrDefault("response", "Server AI đang bận.");
            return Map.of("success", true, "message", aiMessage);
        } catch (Exception ex) {
            return Map.of("success", false, "message", "Lỗi kết nối AI: " + ex.getMessage());
        }
    }
}
