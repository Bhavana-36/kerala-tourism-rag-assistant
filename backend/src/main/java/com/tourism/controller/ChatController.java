package com.tourism.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.tourism.service.OpenAIService;

import java.util.Map;

@RestController
@CrossOrigin(origins = "*")
public class ChatController {

    @Autowired
    private OpenAIService aiService;

	/*
	 * @PostMapping("/chat") public String chat(@RequestBody Map<String, String>
	 * request) {
	 * 
	 * String userMessage = request.get("message");
	 * 
	 * return aiService.getAIResponse(userMessage); }
	 */
    @PostMapping("/chat")
    public String chat(@RequestBody Map<String, String> request) {
        return aiService.getResponse(request.get("message"));
    }
}