package com.rsangdev.smartbudget.presentation.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rsangdev.smartbudget.infrastructure.ai.AssistantService;
import com.rsangdev.smartbudget.presentation.dto.ChatRequest;
import com.rsangdev.smartbudget.presentation.dto.ChatResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/assistant")
public class AssistantController {

    private final AssistantService assistantService;

    public AssistantController(AssistantService assistantService) {
        this.assistantService = assistantService;
    }

    @PostMapping("/chat")
    public ResponseEntity<ChatResponse> chat(@Valid @RequestBody ChatRequest request) {
        String response = assistantService.chat(request.message());
        return ResponseEntity.ok(new ChatResponse(response));
    }
}
