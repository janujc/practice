package com.example.humanloop.tool;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import com.example.humanloop.service.HumanApprovalService;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
public class HumanApprovalTool {

    private final HumanApprovalService approvalService;

    public HumanApprovalTool(HumanApprovalService approvalService) {
        this.approvalService = approvalService;
    }

    @Tool(description = "Request human approval before performing a sensitive action. "
            + "Call this tool whenever the user asks to perform an action that could have "
            + "significant consequences. The tool will block until a human responds with "
            + "approval or rejection. Returns the human's decision.")
    public String requestHumanApproval(
            @ToolParam(description = "The action that requires human approval, "
                    + "e.g. 'send email' or 'delete records'") String action,
            @ToolParam(description = "Detailed description of what will happen if approved") String details) {

        String id = approvalService.register(action, details);
        CompletableFuture<String> future = approvalService.getFuture(id);

        try {
            String humanResponse = future.get(5, TimeUnit.MINUTES);
            return "Approval ID: " + id + " | Human response: " + humanResponse;
        } catch (TimeoutException e) {
            approvalService.remove(id);
            return "Human approval timed out after 5 minutes. The action was NOT approved.";
        } catch (Exception e) {
            approvalService.remove(id);
            return "Error waiting for human approval: " + e.getMessage();
        }
    }
}
