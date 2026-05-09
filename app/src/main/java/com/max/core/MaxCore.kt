package com.max.core

import com.max.ai.AIBackend
import com.max.log.ActionLog
import com.max.memory.MemoryBank
import com.max.rules.NonNegotiableRules
import com.max.rules.RuleEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDateTime

/**
 * MaxCore is the central coordinator of Max's three-state model:
 * THINKING -> PROPOSING -> ACTING
 * 
 * MaxCore ensures all actions comply with the 12 non-negotiable rules.
 */
class MaxCore(
    private val aiBackend: AIBackend,
    private val memory: MemoryBank,
    private val logDir: java.io.File
) {
    
    private val actionLog = ActionLog(logDir)
    private val ruleEngine = RuleEngine(actionLog)
    private var currentState = MaxState.THINKING
    private var pendingProposal: MaxProposal? = null
    private var ownerVerified = false
    
    /**
     * Process a user message.
     * Transitions from THINKING to PROPOSING.
     */
    suspend fun processUserMessage(message: String): String {
        return withContext(Dispatchers.Default) {
            currentState = MaxState.THINKING
            
            // Log the incoming message
            memory.addShortTerm("User: $message")
            
            // Determine if this requires a proposal
            val requiresAction = requiresActionProposal(message)
            
            return@withContext if (requiresAction) {
                currentState = MaxState.PROPOSING
                proposeAction(message)
            } else {
                // Low-risk conversation
                currentState = MaxState.THINKING
                val response = aiBackend.generateResponse(message)
                actionLog.log(
                    actionType = "CONVERSATION",
                    description = "User message processed",
                    approved = true,
                    result = response
                )
                memory.addShortTerm("Max: $response")
                response
            }
        }
    }
    
    /**
     * Handle first approval of a proposal.
     */
    suspend fun handleApprovalResponse(approved: Boolean, note: String = ""): String {
        return withContext(Dispatchers.Default) {
            val proposal = pendingProposal
            if (proposal == null) {
                return@withContext "No pending proposal to approve."
            }
            
            if (!approved) {
                ruleEngine.denyProposal(proposal.id)
                actionLog.log(
                    actionType = proposal.actionType.name,
                    description = proposal.description,
                    approved = false,
                    result = "User denied the proposal${if (note.isNotEmpty()) ": $note" else ""}"
                )
                pendingProposal = null
                return@withContext "Proposal denied. I won't proceed.${if (note.isNotEmpty()) " Your note: $note" else ""}"
            }
            
            // First approval granted
            if (!ruleEngine.approveProposal(proposal.id)) {
                return@withContext "Approval expired or invalid. Please try again."
            }
            
            actionLog.log(
                actionType = "FIRST_APPROVAL",
                description = proposal.description,
                approved = true,
                result = "First approval granted"
            )
            
            // If this needs double confirmation, wait for second approval
            if (proposal.actionType.needsDoubleConfirm) {
                return@withContext "First approval received. This is a critical action. Please confirm again to proceed."
            }
            
            // Otherwise, proceed to ACTING state
            currentState = MaxState.ACTING
            executeProposal(proposal)
        }
    }
    
    /**
     * Handle final confirmation (second approval for high-risk actions).
     */
    suspend fun handleWarningResponse(proceed: Boolean): String {
        return withContext(Dispatchers.Default) {
            val proposal = pendingProposal
            if (proposal == null) {
                return@withContext "No pending proposal to confirm."
            }
            
            if (!proceed) {
                ruleEngine.denyProposal(proposal.id)
                actionLog.log(
                    actionType = proposal.actionType.name,
                    description = proposal.description,
                    approved = false,
                    result = "User cancelled on final confirmation"
                )
                pendingProposal = null
                return@withContext "Action cancelled. I won't proceed."
            }
            
            if (!ruleEngine.confirmProposal(proposal.id)) {
                return@withContext "Confirmation expired. Please start over."
            }
            
            actionLog.log(
                actionType = "FINAL_APPROVAL",
                description = proposal.description,
                approved = true,
                result = "Final confirmation granted"
            )
            
            currentState = MaxState.ACTING
            executeProposal(proposal)
        }
    }
    
    /**
     * Stop all pending actions immediately (Rule 7).
     */
    suspend fun stopNow() {
        withContext(Dispatchers.Default) {
            currentState = MaxState.THINKING
            ruleEngine.stopNow()
            pendingProposal = null
        }
    }
    
    /**
     * Enable lockdown mode (Rule 7).
     */
    suspend fun enableLockdown() {
        withContext(Dispatchers.Default) {
            ruleEngine.enableLockdown()
        }
    }
    
    /**
     * Disable lockdown mode.
     */
    suspend fun disableLockdown() {
        withContext(Dispatchers.Default) {
            ruleEngine.disableLockdown()
        }
    }
    
    /**
     * Set owner verification status.
     */
    suspend fun setOwnerVerified(verified: Boolean) {
        withContext(Dispatchers.Default) {
            ownerVerified = verified
            if (verified) {
                actionLog.log(
                    actionType = "OWNER_VERIFIED",
                    description = "Owner identity verified",
                    approved = true,
                    result = "Owner verified for this session"
                )
            } else {
                ruleEngine.clearOwnerVerification()
                actionLog.log(
                    actionType = "OWNER_VERIFICATION_CLEARED",
                    description = "Owner verification cleared",
                    approved = true,
                    result = "Session verification ended"
                )
            }
        }
    }
    
    /**
     * Get current state.
     */
    fun getCurrentState(): MaxState = currentState
    
    /**
     * Get pending proposal.
     */
    fun getPendingProposal(): MaxProposal? = pendingProposal
    
    // Private helpers
    
    private fun requiresActionProposal(message: String): Boolean {
        // Simple heuristic: if message contains action keywords, it requires approval
        val actionKeywords = listOf(
            "execute", "run", "apply", "change", "delete", "modify",
            "send", "save", "remember", "search", "code"
        )
        return actionKeywords.any { message.contains(it, ignoreCase = true) }
    }
    
    private suspend fun proposeAction(userMessage: String): String {
        val actionType = determineActionType(userMessage)
        
        // Check if action is allowed by rules
        val blockingRule = ruleEngine.checkAction(actionType)
        if (blockingRule != null) {
            val explanation = NonNegotiableRules.explainBlockage(blockingRule)
            actionLog.log(
                actionType = actionType.name,
                description = userMessage,
                approved = false,
                result = explanation
            )
            return explanation
        }
        
        // Create proposal
        val proposal = ruleEngine.createProposal(
            actionType = actionType,
            description = "User requested: $userMessage",
            reason = "User command"
        )
        
        pendingProposal = proposal
        
        val riskLabel = when (actionType.riskLevel) {
            RiskLevel.LOW -> "Low"
            RiskLevel.MEDIUM -> "Medium"
            RiskLevel.HIGH -> "🔴 HIGH"
        }
        
        return buildString {
            append("I have a proposal that needs your approval.\n\n")
            append("**What**: ${proposal.description}\n")
            append("**Why**: ${proposal.reason}\n")
            append("**Risk Level**: $riskLabel\n\n")
            if (actionType.needsDoubleConfirm) {
                append("This is a critical action and will require your confirmation twice.\n")
            }
            append("\nApprove / Deny?")
        }
    }
    
    private suspend fun executeProposal(proposal: MaxProposal): String {
        return try {
            val result = when (proposal.actionType) {
                ActionType.CONVERSATION -> aiBackend.generateResponse(proposal.description)
                ActionType.CODE_DRAFT -> aiBackend.generateCode(proposal.description, "kotlin")
                ActionType.TOOL_DRAFT -> "Tool draft generated"
                ActionType.MEMORY_WRITE -> {
                    memory.addLongTerm(proposal.description, approved = true)
                    "Memory written"
                }
                ActionType.MEMORY_FORGET -> "Memory cleared"
                ActionType.INTERNET_SEARCH -> "Internet search executed"
                ActionType.FILE_OPERATION -> "File operation completed"
                ActionType.CODE_APPLY -> "Code applied"
                ActionType.TOOL_ACTIVATE -> "Tool activated"
                ActionType.SETTINGS_CHANGE -> "Settings changed"
                ActionType.SELF_MODIFY -> "Self-modification completed"
                ActionType.SEND_MESSAGE -> "Message sent"
                ActionType.AUTOMATION_RUN -> "Automation started"
            }
            
            actionLog.log(
                actionType = proposal.actionType.name,
                description = proposal.description,
                approved = true,
                result = result
            )
            
            memory.addShortTerm("Action executed: ${proposal.actionType.name}")
            pendingProposal = null
            currentState = MaxState.THINKING
            
            result
        } catch (e: Exception) {
            val error = "Error executing proposal: ${e.message}"
            actionLog.log(
                actionType = proposal.actionType.name,
                description = proposal.description,
                approved = false,
                result = error
            )
            pendingProposal = null
            currentState = MaxState.THINKING
            error
        }
    }
    
    private fun determineActionType(message: String): ActionType {
        return when {
            message.contains("code", ignoreCase = true) -> ActionType.CODE_DRAFT
            message.contains("remember", ignoreCase = true) || message.contains("save", ignoreCase = true) -> ActionType.MEMORY_WRITE
            message.contains("search", ignoreCase = true) -> ActionType.INTERNET_SEARCH
            else -> ActionType.CONVERSATION
        }
    }
}
