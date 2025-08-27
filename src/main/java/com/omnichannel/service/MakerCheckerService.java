package com.omnichannel.service;

import com.omnichannel.model.entity.PendingRequest;
import com.omnichannel.model.entity.ApprovalWorkflow;
import com.omnichannel.model.entity.PendingRequest.RequestStatus;

import java.util.List;
import java.util.Optional;

public interface MakerCheckerService {

    // Create a new request for approval
    String createRequest(String requestType, String entityType, String entityId,
            Object requestData, Long requesterId, String description);

    // Process approval/rejection
    PendingRequest approveRequest(String requestId, Long approverId, String comments);

    PendingRequest rejectRequest(String requestId, Long approverId, String comments);

    // Get pending requests
    List<PendingRequest> getPendingRequests();

    List<PendingRequest> getPendingRequestsByApprover(Long approverId);

    List<PendingRequest> getPendingRequestsByRequester(Long requesterId);

    Optional<PendingRequest> getPendingRequestById(String requestId);

    // Get request history
    List<PendingRequest> getRequestHistory(Long userId);

    List<PendingRequest> getRequestsByStatus(RequestStatus status);

    // Workflow management
    List<ApprovalWorkflow> getApplicableWorkflows(String entityType, String actionType);

    boolean requiresApproval(String entityType, String actionType);

    // Execute approved requests
    void executeApprovedRequest(String requestId);

    // Clean up expired requests
    void cleanupExpiredRequests();

    // Validation
    boolean canUserApprove(Long userId, String requestId);

    boolean canUserCreateRequest(Long userId, String requestType);
}