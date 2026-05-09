package com.max.core

import java.time.LocalDateTime

/**
 * Represents the state of Max's operation.
 * Three-state model: THINKING -> PROPOSING -> ACTING
 */
enum class MaxState {
    THINKING,
    PROPOSING,
    ACTING
}

/**
 * Action types with risk levels.
 * Determines approval and confirmation requirements.
 */
enum class ActionType(val riskLevel: RiskLevel, val needsApproval: Boolean, val needsDoubleConfirm: Boolean) {
    // Low-risk actions
    CONVERSATION(RiskLevel.LOW, false, false),
    CODE_DRAFT(RiskLevel.LOW, false, false),
    TOOL_DRAFT(RiskLevel.LOW, false, false),
    
    // Medium-risk actions
    MEMORY_WRITE(RiskLevel.MEDIUM, true, false),
    MEMORY_FORGET(RiskLevel.MEDIUM, true, false),
    INTERNET_SEARCH(RiskLevel.MEDIUM, true, false),
    FILE_OPERATION(RiskLevel.MEDIUM, true, false),
    
    // High-risk actions
    CODE_APPLY(RiskLevel.HIGH, true, true),
    TOOL_ACTIVATE(RiskLevel.HIGH, true, true),
    SETTINGS_CHANGE(RiskLevel.HIGH, true, true),
    SELF_MODIFY(RiskLevel.HIGH, true, true),
    SEND_MESSAGE(RiskLevel.HIGH, true, true),
    AUTOMATION_RUN(RiskLevel.HIGH, true, true)
}

enum class RiskLevel {
    LOW,
    MEDIUM,
    HIGH
}

/**
 * Represents a proposal for an action.
 */
data class MaxProposal(
    val id: String,
    val actionType: ActionType,
    val description: String,
    val reason: String,
    val createdAt: LocalDateTime = LocalDateTime.now(),
    var expiresAt: LocalDateTime = LocalDateTime.now().plusMinutes(2),
    var firstApprovalAt: LocalDateTime? = null,
    var finalApprovalAt: LocalDateTime? = null,
    var status: ProposalStatus = ProposalStatus.PENDING
)

enum class ProposalStatus {
    PENDING,
    FIRST_APPROVED,
    FULLY_APPROVED,
    DENIED,
    EXPIRED
}

/**
 * Result of executing a proposal.
 */
data class ExecutionResult(
    val success: Boolean,
    val message: String,
    val errorCode: String? = null,
    val timestamp: LocalDateTime = LocalDateTime.now()
)
