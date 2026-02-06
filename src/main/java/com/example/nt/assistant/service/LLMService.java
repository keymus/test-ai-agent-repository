package com.example.nt.assistant.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class LLMService {

    private final ChatModel chatModel;

    public String getCompletion(String prompt) {
        log.info("Sending prompt to LLM: {}", prompt.substring(0, Math.min(100, prompt.length())) + "...");
        
        Prompt p = new Prompt(List.of(new UserMessage(prompt)));
        return chatModel.call(p).getResult().getOutput().getContent();
    }
}