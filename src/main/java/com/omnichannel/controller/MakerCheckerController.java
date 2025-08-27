package com.omnichannel.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.omnichannel.model.entity.ApprovalWorkflow;
import com.omnichannel.model.entity.PendingRequest;
import com.omnichannel.model.entity.PendingRequest.RequestStatus;
import com.omnichannel.service.MakerCheckerService;

import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/maker-checker")
@Tag(name = "Maker-Checker Workflow", description = "APIs for managing approval workflows and pending requests")
public class MakerCheckerController {

    private final MakerCheckerService makerCheckerService;

    public MakerCheckerController(MakerCheckerService makerCheckerService) {
        this.makerCheckerService = makerCheckerService;
    }

    // Create requests
    @PostMapping("/requests")
    public ResponseEntity<String> createRequest(
            @RequestParam String requestType,
            @RequestParam String entityType,
            @RequestParam(required = false) String entityId,
            @RequestBody Object requestData,
            @RequestParam Long requesterId,
            @RequestParam String description) {
        try {
            String requestId = makerCheckerService.createRequest(requestType, entityType, entityId, requestData,
                    requesterId, description);
            return ResponseEntity.status(HttpStatus.CREATED).body(requestId);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // Process approval/rejection
    @PutMapping("/requests/{requestId}/approve")
    public ResponseEntity<PendingRequest> approveRequest(
            @PathVariable String requestId,
            @RequestParam Long approverId,
            @RequestParam(required = false) String comments) {
        try {
            PendingRequest approvedRequest = makerCheckerService.approveRequest(requestId, approverId, comments);
            return ResponseEntity.ok(approvedRequest);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/requests/{requestId}/reject")
    public ResponseEntity<PendingRequest> rejectRequest(
            @PathVariable String requestId,
            @RequestParam Long approverId,
            @RequestParam(required = false) String comments) {
        try {
            PendingRequest rejectedRequest = makerCheckerService.rejectRequest(requestId, approverId, comments);
            return ResponseEntity.ok(rejectedRequest);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // Get pending requests
    @GetMapping("/requests/pending")
    public ResponseEntity<List<PendingRequest>> getPendingRequests() {
        List<PendingRequest> pendingRequests = makerCheckerService.getPendingRequests();
        return ResponseEntity.ok(pendingRequests);
    }

    @GetMapping("/requests/pending/approver/{approverId}")
    public ResponseEntity<List<PendingRequest>> getPendingRequestsByApprover(@PathVariable Long approverId) {
        List<PendingRequest> pendingRequests = makerCheckerService.getPendingRequestsByApprover(approverId);
        return ResponseEntity.ok(pendingRequests);
    }

    @GetMapping("/requests/pending/requester/{requesterId}")
    public ResponseEntity<List<PendingRequest>> getPendingRequestsByRequester(@PathVariable Long requesterId) {
        List<PendingRequest> pendingRequests = makerCheckerService.getPendingRequestsByRequester(requesterId);
        return ResponseEntity.ok(pendingRequests);
    }

    @GetMapping("/requests/{requestId}")
    public ResponseEntity<PendingRequest> getPendingRequestById(@PathVariable String requestId) {
        Optional<PendingRequest> request = makerCheckerService.getPendingRequestById(requestId);
        return request.map(r -> ResponseEntity.ok(r))
                .orElse(ResponseEntity.notFound().build());
    }

    // Get request history
    @GetMapping("/requests/history/user/{userId}")
    public ResponseEntity<List<PendingRequest>> getRequestHistory(@PathVariable Long userId) {
        List<PendingRequest> requestHistory = makerCheckerService.getRequestHistory(userId);
        return ResponseEntity.ok(requestHistory);
    }

    @GetMapping("/requests/status/{status}")
    public ResponseEntity<List<PendingRequest>> getRequestsByStatus(@PathVariable RequestStatus status) {
        List<PendingRequest> requests = makerCheckerService.getRequestsByStatus(status);
        return ResponseEntity.ok(requests);
    }

    // Workflow management
    @GetMapping("/workflows/{entityType}/{actionType}")
    public ResponseEntity<List<ApprovalWorkflow>> getApplicableWorkflows(
            @PathVariable String entityType,
            @PathVariable String actionType) {
        List<ApprovalWorkflow> workflows = makerCheckerService.getApplicableWorkflows(entityType, actionType);
        return ResponseEntity.ok(workflows);
    }

    @GetMapping("/workflows/requires-approval/{entityType}/{actionType}")
    public ResponseEntity<Boolean> requiresApproval(
            @PathVariable String entityType,
            @PathVariable String actionType) {
        boolean requiresApproval = makerCheckerService.requiresApproval(entityType, actionType);
        return ResponseEntity.ok(requiresApproval);
    }

    // Execute approved requests
    @PostMapping("/requests/{requestId}/execute")
    public ResponseEntity<Void> executeApprovedRequest(@PathVariable String requestId) {
        try {
            makerCheckerService.executeApprovedRequest(requestId);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // Clean up expired requests
    @DeleteMapping("/requests/expired")
    public ResponseEntity<Void> cleanupExpiredRequests() {
        makerCheckerService.cleanupExpiredRequests();
        return ResponseEntity.ok().build();
    }

    // Validation
    @GetMapping("/requests/{requestId}/can-approve/user/{userId}")
    public ResponseEntity<Boolean> canUserApprove(@PathVariable Long userId, @PathVariable String requestId) {
        boolean canApprove = makerCheckerService.canUserApprove(userId, requestId);
        return ResponseEntity.ok(canApprove);
    }

    @GetMapping("/requests/{requestType}/can-create/user/{userId}")
    public ResponseEntity<Boolean> canUserCreateRequest(@PathVariable Long userId, @PathVariable String requestType) {
        boolean canCreate = makerCheckerService.canUserCreateRequest(userId, requestType);
        return ResponseEntity.ok(canCreate);
    }
}