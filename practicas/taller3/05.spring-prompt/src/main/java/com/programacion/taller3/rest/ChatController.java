package com.programacion.taller3.rest;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class ChatController {

    final ChatClient chatClient;

    @Value("classpath:/prompts/system-prompt.st")
    Resource systemPrompt;

    @Value("classpath:/prompts/user-prompt.st")
    Resource userPrompt;

    public ChatController(ChatClient.Builder builder) {
        this.chatClient = builder
                .defaultAdvisors(new SimpleLoggerAdvisor())
                .build();
    }

    @PostMapping(path = "/chat")
    public String chat(@RequestBody ChatRequest request) {
        if (request.message() == null || request.message().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Falta el campo 'message'");
        }
        return chatClient.prompt()
                .system(systemSpec -> systemSpec.text(systemPrompt))
                .user(userSpec -> userSpec
                        .text(userPrompt)
                        .param("pregunta", request.message()))
                .call()
                .content();
    }
}
