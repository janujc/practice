package com.example.humanloop.controller;

import java.util.List;
import java.util.Map;

import com.example.humanloop.service.HumanApprovalService;
import com.example.humanloop.service.HumanApprovalService.PendingApprovalInfo;
import com.example.humanloop.tool.HumanApprovalTool;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@RestController
@RequestMapping("/api")
public class ChatController {

    private final ChatClient chatClient;
    private final HumanApprovalService approvalService;
    private final HumanApprovalTool humanApprovalTool;

    public ChatController(ChatClient chatClient, HumanApprovalService approvalService,
            HumanApprovalTool humanApprovalTool) {
        this.chatClient = chatClient;
        this.approvalService = approvalService;
        this.humanApprovalTool = humanApprovalTool;
    }

    public record ChatRequest(String message) {
    }

    public record ApprovalRequest(String response) {
    }

    /**
     * Sends a message to the AI. If the AI determines it needs human approval,
     * it will invoke the requestHumanApproval tool which blocks on a
     * CompletableFuture.
     * The request will remain pending until a human calls POST /api/approve/{id}.
     */
    @PostMapping("/chat")
    public Mono<Map<String, String>> chat(@RequestBody ChatRequest request) {
        return Mono.fromCallable(() -> {
            String content = chatClient.prompt()
                    .user(request.message())
                    .tools(humanApprovalTool)
                    .call()
                    .content();
            return Map.of("response", content);
        }).subscribeOn(Schedulers.boundedElastic());
    }

    /**
     * Resolves a pending human approval. The response body is forwarded to the
     * CompletableFuture, unblocking the AI tool call.
     */
    @PostMapping("/approve/{id}")
    public Mono<Map<String, Object>> approve(
            @PathVariable String id,
            @RequestBody ApprovalRequest request) {
        boolean resolved = approvalService.resolve(id, request.response());
        return Mono.just(Map.of(
                "status", resolved ? "resolved" : "not_found",
                "id", id));
    }

    /**
     * Lists all pending approvals that are waiting for a human response.
     */
    @GetMapping("/pending")
    public Mono<List<PendingApprovalInfo>> pending() {
        return Mono.just(approvalService.getPendingApprovals());
    }
}
