package com.max.rules

import com.max.core.ActionType
import com.max.core.MaxProposal
import com.max.core.ProposalStatus
import com.max.log.ActionLog
import java.time.LocalDateTime

/**
 * The RuleEngine enforces Max's non-negotiable rules.
 * Every action must pass through here.
 */
class RuleEngine(private val actionLog: ActionLog) {
    
    private var isOwnerVerified = false
    private var isInLockdown = false
    private val pendingApprovals = mutableMapOf<String, MaxProposal>()
    
    /**
     * Check if an action can proceed.
     * Returns null if action is allowed, or a blocking rule name if blocked.
     */
    fun checkAction(
        actionType: ActionType,
        proposalId: String? = null,
        ownerVerified: Boolean = false
    ): String? {
        // Rule 1: Owner Lock - verify owner for any real action
        if (actionType.needsApproval && !isOwnerVerified && !ownerVerified) {
            return NonNegotiableRules.RULE_1_NAME
        }
        
        // Rule 7: Immediate Stop Control - check lockdown
        if (isInLockdown && actionType.needsApproval) {
            return "Lockdown Mode - Automation Disabled"
        }
        
        // Rule 3: Clear Permission Required
        if (actionType.needsApproval) {
            if (proposalId == null || !pendingApprovals.containsKey(proposalId)) {
                return NonNegotiableRules.RULE_3_NAME
            }
        }
        
        // Rule 4: Double Confirmation for Critical Actions
        if (actionType.needsDoubleConfirm) {
            val proposal = proposalId?.let { pendingApprovals[it] } ?: return NonNegotiableRules.RULE_4_NAME
            if (proposal.status != ProposalStatus.FULLY_APPROVED) {
                return NonNegotiableRules.RULE_4_NAME
            }
        }
        
        // Rule 8: Permission Expiration
        if (proposalId != null && pendingApprovals.containsKey(proposalId)) {
            val proposal = pendingApprovals[proposalId]!!
            if (LocalDateTime.now().isAfter(proposal.expiresAt)) {
                return NonNegotiableRules.RULE_8_NAME
            }
        }
        
        // Rule 12: Safety Boundary - certain actions never allowed
        if (isIllegalOrDangerous(actionType)) {
            return NonNegotiableRules.RULE_12_NAME
        }
        
        return null
    }
    
    /**
     * Create a proposal for an action requiring approval.
     */
    fun createProposal(
        actionType: ActionType,
        description: String,
        reason: String
    ): MaxProposal {
        val proposal = MaxProposal(
            id = generateProposalId(),
            actionType = actionType,
            description = description,
            reason = reason
        )
        pendingApprovals[proposal.id] = proposal
        return proposal
    }
    
    /**
     * First approval of a proposal.
     */
    fun approveProposal(proposalId: String): Boolean {
        val proposal = pendingApprovals[proposalId] ?: return false
        if (proposal.status != ProposalStatus.PENDING) return false
        if (LocalDateTime.now().isAfter(proposal.expiresAt)) {
            proposal.status = ProposalStatus.EXPIRED
            return false
        }
        proposal.firstApprovalAt = LocalDateTime.now()
        proposal.status = ProposalStatus.FIRST_APPROVED
        return true
    }
    
    /**
     * Final confirmation of a proposal (second approval for high-risk actions).
     */
    fun confirmProposal(proposalId: String): Boolean {
        val proposal = pendingApprovals[proposalId] ?: return false
        if (LocalDateTime.now().isAfter(proposal.expiresAt)) {
            proposal.status = ProposalStatus.EXPIRED
            return false
        }
        proposal.finalApprovalAt = LocalDateTime.now()
        proposal.status = ProposalStatus.FULLY_APPROVED
        return true
    }
    
    /**
     * Deny a proposal.
     */
    fun denyProposal(proposalId: String): Boolean {
        val proposal = pendingApprovals[proposalId] ?: return false
        proposal.status = ProposalStatus.DENIED
        return true
    }
    
    /**
     * STOP NOW - halt all pending actions (Rule 7)
     */
    fun stopNow() {
        pendingApprovals.values.forEach { proposal ->
            if (proposal.status == ProposalStatus.PENDING || proposal.status == ProposalStatus.FIRST_APPROVED) {
                proposal.status = ProposalStatus.DENIED
            }
        }
        actionLog.log(
            actionType = "STOP_NOW",
            description = "User issued STOP NOW command",
            approved = true,
            result = "All pending actions halted"
        )
    }
    
    /**
     * Enter Lockdown Mode - disable all automation (Rule 7)
     */
    fun enableLockdown() {
        isInLockdown = true
        actionLog.log(
            actionType = "LOCKDOWN_ENABLE",
            description = "Lockdown mode enabled - automation disabled",
            approved = true,
            result = "All automation suspended"
        )
    }
    
    /**
     * Exit Lockdown Mode
     */
    fun disableLockdown() {
        isInLockdown = false
        actionLog.log(
            actionType = "LOCKDOWN_DISABLE",
            description = "Lockdown mode disabled - automation resumed",
            approved = true,
            result = "Automation resumed"
        )
    }
    
    /**
     * Verify owner with 2-factor authentication
     */
    fun verifyOwner(pinValid: Boolean, biometricValid: Boolean): Boolean {
        isOwnerVerified = pinValid && biometricValid
        return isOwnerVerified
    }
    
    /**
     * Clear owner verification
     */
    fun clearOwnerVerification() {
        isOwnerVerified = false
    }
    
    /**
     * Check if owner is verified
     */
    fun isOwnerVerifiedNow(): Boolean = isOwnerVerified
    
    /**
     * Check if in lockdown mode
     */
    fun isInLockdownMode(): Boolean = isInLockdown
    
    /**
     * Clean up expired proposals
     */
    fun cleanupExpiredProposals() {
        val now = LocalDateTime.now()
        pendingApprovals.values
            .filter { it.status == ProposalStatus.PENDING && now.isAfter(it.expiresAt) }
            .forEach { it.status = ProposalStatus.EXPIRED }
    }
    
    // Private helpers
    
    private fun isIllegalOrDangerous(actionType: ActionType): Boolean {
        // Add checks for clearly illegal or physically dangerous actions
        return false // Placeholder - implement based on specific app context
    }
    
    private fun generateProposalId(): String {
        return "proposal_${System.currentTimeMillis()}_${(0..999).random()}"
    }
}
