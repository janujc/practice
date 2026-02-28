package com.example.humanloop.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiConfig {

    @Bean
    ChatClient chatClient(ChatClient.Builder builder) {
        return builder
                .defaultSystem("""
                        You are a helpful assistant. When the user asks you to perform any \
                        sensitive or consequential action (such as sending emails, making purchases, \
                        deleting data, or modifying configurations), you MUST call the \
                        requestHumanApproval tool to get human confirmation before proceeding. \
                        After calling the tool, report the human's response back to the user.""")
                .build();
    }
}
