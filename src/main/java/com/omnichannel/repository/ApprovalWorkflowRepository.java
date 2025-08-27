package com.omnichannel.repository;

import com.omnichannel.model.entity.ApprovalWorkflow;
import com.omnichannel.model.entity.ApprovalWorkflow.WorkflowType;
import com.omnichannel.model.entity.ApprovalWorkflow.ActionType;
import com.omnichannel.model.entity.ApprovalWorkflow.Priority;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ApprovalWorkflowRepository extends JpaRepository<ApprovalWorkflow, Long> {

    List<ApprovalWorkflow> findByWorkflowType(WorkflowType workflowType);

    List<ApprovalWorkflow> findByEntityType(String entityType);

    List<ApprovalWorkflow> findByActionType(ActionType actionType);

    List<ApprovalWorkflow> findByPriority(Priority priority);

    List<ApprovalWorkflow> findByIsActive(Boolean isActive);

    List<ApprovalWorkflow> findByEntityTypeAndActionType(String entityType, ActionType actionType);

    List<ApprovalWorkflow> findByWorkflowTypeAndIsActive(WorkflowType workflowType, Boolean isActive);

    Optional<ApprovalWorkflow> findByWorkflowNameAndIsActive(String workflowName, Boolean isActive);

    @Query("SELECT aw FROM ApprovalWorkflow aw WHERE aw.isActive = true ORDER BY aw.priority DESC, aw.createdAt ASC")
    List<ApprovalWorkflow> findActiveWorkflowsOrderedByPriority();

    @Query("SELECT aw FROM ApprovalWorkflow aw WHERE aw.entityType = :entityType AND aw.actionType = :actionType AND aw.isActive = true")
    List<ApprovalWorkflow> findActiveWorkflowsForEntityAndAction(@Param("entityType") String entityType,
            @Param("actionType") ActionType actionType);

    @Query("SELECT aw FROM ApprovalWorkflow aw WHERE aw.defaultApprover.id = :approverId AND aw.isActive = true")
    List<ApprovalWorkflow> findActiveWorkflowsByDefaultApprover(@Param("approverId") Long approverId);

    @Query("SELECT aw FROM ApprovalWorkflow aw WHERE aw.requiresApproval = true AND aw.isActive = true")
    List<ApprovalWorkflow> findActiveWorkflowsRequiringApproval();

    @Query("SELECT aw FROM ApprovalWorkflow aw WHERE aw.timeoutHours < :hours AND aw.isActive = true")
    List<ApprovalWorkflow> findWorkflowsWithTimeoutLessThan(@Param("hours") Integer hours);

    @Query("SELECT COUNT(aw) FROM ApprovalWorkflow aw WHERE aw.isActive = true")
    Long countActiveWorkflows();

    @Query("SELECT COUNT(aw) FROM ApprovalWorkflow aw WHERE aw.workflowType = :workflowType AND aw.isActive = true")
    Long countActiveWorkflowsByType(@Param("workflowType") WorkflowType workflowType);
}