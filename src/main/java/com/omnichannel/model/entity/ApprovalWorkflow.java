package com.omnichannel.model.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

@Entity
@Table(name = "approval_workflows")
public class ApprovalWorkflow {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String workflowName;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private WorkflowType workflowType;

    @Column(nullable = false)
    private String entityType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ActionType actionType;

    @Column(nullable = false)
    private Boolean requiresApproval;

    @Column(nullable = false)
    private Integer approverCount;

    @Column(nullable = false)
    private Integer timeoutHours;

    @Column(nullable = false)
    private Boolean autoApproveOnTimeout;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Priority priority;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "default_approver_id")
    private User defaultApprover;

    @Column(nullable = false)
    private Boolean isActive;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum WorkflowType {
        SIMPLE_APPROVAL, MULTI_LEVEL_APPROVAL, PARALLEL_APPROVAL,
        ESCALATION_APPROVAL, AUTO_APPROVAL, CONDITIONAL_APPROVAL
    }

    public enum ActionType {
        CREATE, UPDATE, DELETE, ACTIVATE, DEACTIVATE, SUSPEND,
        RESTORE, TRANSFER, APPROVE, REJECT
    }

    public enum Priority {
        LOW, MEDIUM, HIGH, CRITICAL
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Constructors
    public ApprovalWorkflow() {
    }

    public ApprovalWorkflow(String workflowName, WorkflowType workflowType,
            String entityType, ActionType actionType) {
        this.workflowName = workflowName;
        this.workflowType = workflowType;
        this.entityType = entityType;
        this.actionType = actionType;
        this.requiresApproval = true;
        this.approverCount = 1;
        this.timeoutHours = 72; // Default 3 days
        this.autoApproveOnTimeout = false;
        this.priority = Priority.MEDIUM;
        this.isActive = true;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getWorkflowName() {
        return workflowName;
    }

    public void setWorkflowName(String workflowName) {
        this.workflowName = workflowName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public WorkflowType getWorkflowType() {
        return workflowType;
    }

    public void setWorkflowType(WorkflowType workflowType) {
        this.workflowType = workflowType;
    }

    public String getEntityType() {
        return entityType;
    }

    public void setEntityType(String entityType) {
        this.entityType = entityType;
    }

    public ActionType getActionType() {
        return actionType;
    }

    public void setActionType(ActionType actionType) {
        this.actionType = actionType;
    }

    public Boolean getRequiresApproval() {
        return requiresApproval;
    }

    public void setRequiresApproval(Boolean requiresApproval) {
        this.requiresApproval = requiresApproval;
    }

    public Integer getApproverCount() {
        return approverCount;
    }

    public void setApproverCount(Integer approverCount) {
        this.approverCount = approverCount;
    }

    public Integer getTimeoutHours() {
        return timeoutHours;
    }

    public void setTimeoutHours(Integer timeoutHours) {
        this.timeoutHours = timeoutHours;
    }

    public Boolean getAutoApproveOnTimeout() {
        return autoApproveOnTimeout;
    }

    public void setAutoApproveOnTimeout(Boolean autoApproveOnTimeout) {
        this.autoApproveOnTimeout = autoApproveOnTimeout;
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }

    public User getDefaultApprover() {
        return defaultApprover;
    }

    public void setDefaultApprover(User defaultApprover) {
        this.defaultApprover = defaultApprover;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    // Utility methods
    public boolean isApplicable(String entityType, ActionType actionType) {
        return isActive &&
                this.entityType.equals(entityType) &&
                this.actionType == actionType;
    }

    public boolean isHighPriority() {
        return priority == Priority.HIGH || priority == Priority.CRITICAL;
    }

    public LocalDateTime calculateTimeout() {
        return LocalDateTime.now().plusHours(timeoutHours);
    }

    public boolean isMultiLevelApproval() {
        return workflowType == WorkflowType.MULTI_LEVEL_APPROVAL && approverCount > 1;
    }

    public boolean isParallelApproval() {
        return workflowType == WorkflowType.PARALLEL_APPROVAL;
    }

    public boolean hasEscalation() {
        return workflowType == WorkflowType.ESCALATION_APPROVAL;
    }

    @Override
    public String toString() {
        return "ApprovalWorkflow{" +
                "id=" + id +
                ", workflowName='" + workflowName + '\'' +
                ", workflowType=" + workflowType +
                ", entityType='" + entityType + '\'' +
                ", actionType=" + actionType +
                ", requiresApproval=" + requiresApproval +
                ", approverCount=" + approverCount +
                ", priority=" + priority +
                ", isActive=" + isActive +
                ", createdAt=" + createdAt +
                '}';
    }
}