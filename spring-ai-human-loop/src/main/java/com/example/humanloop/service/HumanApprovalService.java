package com.example.humanloop.service;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.UUID;

import org.springframework.stereotype.Service;

@Service
public class HumanApprovalService {

    public record PendingApproval(
            String id,
            String action,
            String details,
            Instant createdAt,
            CompletableFuture<String> future) {
    }

    public record PendingApprovalInfo(
            String id,
            String action,
            String details,
            Instant createdAt) {
    }

    private final ConcurrentHashMap<String, PendingApproval> pendingApprovals = new ConcurrentHashMap<>();

    public String register(String action, String details) {
        String id = UUID.randomUUID().toString();
        CompletableFuture<String> future = new CompletableFuture<>();
        pendingApprovals.put(id, new PendingApproval(id, action, details, Instant.now(), future));
        return id;
    }

    public CompletableFuture<String> getFuture(String id) {
        PendingApproval approval = pendingApprovals.get(id);
        return approval != null ? approval.future() : null;
    }

    public boolean resolve(String id, String response) {
        PendingApproval approval = pendingApprovals.remove(id);
        if (approval != null) {
            approval.future().complete(response);
            return true;
        }
        return false;
    }

    public List<PendingApprovalInfo> getPendingApprovals() {
        return pendingApprovals.values().stream()
                .map(p -> new PendingApprovalInfo(p.id(), p.action(), p.details(), p.createdAt()))
                .toList();
    }

    public void remove(String id) {
        PendingApproval approval = pendingApprovals.remove(id);
        if (approval != null) {
            approval.future().cancel(true);
        }
    }
}
