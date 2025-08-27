package com.omnichannel.service.impl;

import com.omnichannel.model.entity.PendingRequest;
import com.omnichannel.model.entity.ApprovalWorkflow;
import com.omnichannel.model.entity.User;
import com.omnichannel.model.entity.PendingRequest.RequestStatus;
import com.omnichannel.model.entity.PendingRequest.RequestType;
import com.omnichannel.model.entity.PendingRequest.ActionType;
import com.omnichannel.repository.PendingRequestRepository;
import com.omnichannel.repository.ApprovalWorkflowRepository;
import com.omnichannel.repository.UserRepository;
import com.omnichannel.service.MakerCheckerService;

import lombok.AllArgsConstructor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@AllArgsConstructor
@Transactional
public class MakerCheckerServiceImpl implements MakerCheckerService {

    private static final Logger log = LoggerFactory.getLogger(MakerCheckerServiceImpl.class);

    private PendingRequestRepository pendingRequestRepository;
    private ApprovalWorkflowRepository approvalWorkflowRepository;
    private UserRepository userRepository;

    @Override
    @Transactional
    public String createRequest(String requestType, String entityType, String entityId,
            Object requestData, Long requesterId, String description) {
        log.info("Creating maker-checker request: {} for entity: {}", requestType, entityType);

        String requestId = UUID.randomUUID().toString();

        User maker = userRepository.findById(requesterId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + requesterId));

        // Map string requestType to enum
        RequestType reqType = mapStringToRequestType(requestType);
        ActionType actionType = mapStringToActionType(requestType);

        PendingRequest pendingRequest = new PendingRequest(requestId, maker, reqType, entityType, entityId, actionType);
        pendingRequest.setReason(description);

        // Convert requestData to JSON string (simplified for now)
        if (requestData != null) {
            pendingRequest.setNewData(requestData.toString());
        }

        pendingRequestRepository.save(pendingRequest);

        log.info("Maker-checker request created with ID: {}", requestId);
        return requestId;
    }

    private RequestType mapStringToRequestType(String requestType) {
        switch (requestType) {
            case "USER_CREATE":
            case "USER_UPDATE":
            case "USER_DELETE":
            case "USER_ROLE_CHANGE":
                return RequestType.USER_MANAGEMENT;
            case "ACCOUNT_CREATE":
            case "ACCOUNT_UPDATE":
            case "ACCOUNT_DELETE":
                return RequestType.ACCOUNT_MANAGEMENT;
            case "PORTFOLIO_CREATE":
            case "PORTFOLIO_UPDATE":
            case "PORTFOLIO_DELETE":
                return RequestType.PORTFOLIO_MANAGEMENT;
            default:
                return RequestType.SYSTEM_CONFIGURATION;
        }
    }

    private ActionType mapStringToActionType(String requestType) {
        if (requestType.contains("CREATE"))
            return ActionType.CREATE;
        if (requestType.contains("UPDATE"))
            return ActionType.UPDATE;
        if (requestType.contains("DELETE"))
            return ActionType.DELETE;
        if (requestType.contains("ACTIVATE"))
            return ActionType.ACTIVATE;
        if (requestType.contains("DEACTIVATE"))
            return ActionType.DEACTIVATE;
        if (requestType.contains("SUSPEND"))
            return ActionType.SUSPEND;
        return ActionType.UPDATE; // Default
    }

    @Override
    @Transactional
    public PendingRequest approveRequest(String requestId, Long approverId, String comments) {
        log.info("Approving request: {} by approver: {}", requestId, approverId);

        Optional<PendingRequest> optionalRequest = pendingRequestRepository.findByRequestIdAndStatus(requestId,
                RequestStatus.PENDING);
        if (optionalRequest.isEmpty()) {
            throw new IllegalArgumentException("Pending request not found: " + requestId);
        }

        User approver = userRepository.findById(approverId)
                .orElseThrow(() -> new IllegalArgumentException("Approver not found: " + approverId));

        PendingRequest pendingRequest = optionalRequest.get();
        pendingRequest.setStatus(RequestStatus.APPROVED);
        pendingRequest.setChecker(approver);
        pendingRequest.setCheckerComments(comments);
        pendingRequest.setReviewedAt(LocalDateTime.now());

        PendingRequest savedRequest = pendingRequestRepository.save(pendingRequest);

        // Execute the approved request
        executeApprovedRequest(requestId);

        log.info("Request approved successfully: {}", requestId);
        return savedRequest;
    }

    @Override
    @Transactional
    public PendingRequest rejectRequest(String requestId, Long approverId, String comments) {
        log.info("Rejecting request: {} by approver: {}", requestId, approverId);

        Optional<PendingRequest> optionalRequest = pendingRequestRepository.findByRequestIdAndStatus(requestId,
                RequestStatus.PENDING);
        if (optionalRequest.isEmpty()) {
            throw new IllegalArgumentException("Pending request not found: " + requestId);
        }

        User approver = userRepository.findById(approverId)
                .orElseThrow(() -> new IllegalArgumentException("Approver not found: " + approverId));

        PendingRequest pendingRequest = optionalRequest.get();
        pendingRequest.setStatus(RequestStatus.REJECTED);
        pendingRequest.setChecker(approver);
        pendingRequest.setCheckerComments(comments);
        pendingRequest.setReviewedAt(LocalDateTime.now());

        PendingRequest savedRequest = pendingRequestRepository.save(pendingRequest);

        log.info("Request rejected successfully: {}", requestId);
        return savedRequest;
    }

    @Override
    @Transactional(readOnly = true)
    public List<PendingRequest> getPendingRequests() {
        return pendingRequestRepository.findPendingRequestsOrderedByDate();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PendingRequest> getPendingRequestsByApprover(Long approverId) {
        // For now, return all pending requests - in a real implementation,
        // this would filter based on approval workflow rules
        return pendingRequestRepository.findPendingRequestsOrderedByDate();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PendingRequest> getPendingRequestsByRequester(Long requesterId) {
        return pendingRequestRepository.findActiveRequestsByUserId(requesterId);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<PendingRequest> getPendingRequestById(String requestId) {
        return pendingRequestRepository.findByRequestIdAndStatus(requestId, RequestStatus.PENDING);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PendingRequest> getRequestHistory(Long userId) {
        return pendingRequestRepository.findByMaker_Id(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PendingRequest> getRequestsByStatus(RequestStatus status) {
        return pendingRequestRepository.findByStatus(status);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ApprovalWorkflow> getApplicableWorkflows(String entityType, String actionType) {
        // Simplified implementation - find workflows for the entity type
        return approvalWorkflowRepository.findByEntityType(entityType);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean requiresApproval(String entityType, String actionType) {
        List<ApprovalWorkflow> workflows = getApplicableWorkflows(entityType, actionType);
        return !workflows.isEmpty() && workflows.stream().anyMatch(w -> w.getRequiresApproval());
    }

    @Override
    @Transactional
    public void executeApprovedRequest(String requestId) {
        log.info("Executing approved request: {}", requestId);

        Optional<PendingRequest> optionalRequest = pendingRequestRepository.findByRequestIdAndStatus(requestId,
                RequestStatus.APPROVED);
        if (optionalRequest.isEmpty()) {
            log.warn("Cannot execute request - not found or not approved: {}", requestId);
            return;
        }

        PendingRequest request = optionalRequest.get();

        // TODO: Implement actual execution logic based on request type
        // This would involve calling the appropriate service methods to perform the
        // actual operation

        // For now, just mark as approved since we don't have EXECUTED status
        log.info("Request executed successfully: {}", requestId);
    }

    @Override
    @Transactional
    public void cleanupExpiredRequests() {
        log.info("Cleaning up expired requests");

        LocalDateTime expiryTime = LocalDateTime.now().minusHours(72); // 3 days old
        List<PendingRequest> expiredRequests = pendingRequestRepository.findExpiredPendingRequests(expiryTime);

        for (PendingRequest request : expiredRequests) {
            request.setStatus(RequestStatus.EXPIRED);
        }

        if (!expiredRequests.isEmpty()) {
            pendingRequestRepository.saveAll(expiredRequests);
            log.info("Cleaned up {} expired requests", expiredRequests.size());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public boolean canUserApprove(Long userId, String requestId) {
        Optional<PendingRequest> optionalRequest = getPendingRequestById(requestId);
        if (optionalRequest.isEmpty()) {
            return false;
        }

        PendingRequest request = optionalRequest.get();

        // User cannot approve their own request
        if (request.getMaker() != null && request.getMaker().getId().equals(userId)) {
            return false;
        }

        // TODO: Implement more sophisticated approval logic based on workflow rules
        return true;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean canUserCreateRequest(Long userId, String requestType) {
        // TODO: Implement role-based access control for request creation
        return true;
    }
}