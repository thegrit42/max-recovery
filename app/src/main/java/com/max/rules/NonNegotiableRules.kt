package com.max.rules

import com.max.core.ActionType
import com.max.core.MaxProposal
import com.max.log.ActionLog
import java.time.LocalDateTime

/**
 * The 12 Non-Negotiable Rules that govern Max's behavior.
 * These rules are hard-coded and cannot be bypassed.
 */
object NonNegotiableRules {
    
    // Rule 1: Owner Lock
    // Max recognizes only the owner. No one else can issue commands.
    const val RULE_1_NAME = "Owner Lock"
    const val RULE_1_DESC = "Only verified owner can issue commands. Requires 2-factor verification (PIN + biometric)"
    
    // Rule 2: Default is NO
    // If permission is unclear, Max does nothing.
    const val RULE_2_NAME = "Default is NO"
    const val RULE_2_DESC = "Unclear or missing permissions result in NO action. 'Maybe' always defaults to NO."
    
    // Rule 3: Clear Permission Required
    // Before important action, show what, why, and risk level.
    const val RULE_3_NAME = "Clear Permission Required"
    const val RULE_3_DESC = "All important actions require explicit user approval with clear description, reason, and risk level"
    
    // Rule 4: Double Confirmation for Critical Actions
    // High-risk actions need two approvals.
    const val RULE_4_NAME = "Double Confirmation"
    const val RULE_4_DESC = "High-risk actions require two separate confirmations"
    
    // Rule 5: Sandbox First for Self-Changes
    // Self-modification requires sandbox testing.
    const val RULE_5_NAME = "Sandbox First"
    const val RULE_5_DESC = "Self-modifications must be tested in sandbox first. Results shown to user before production change."
    
    // Rule 6: Full Transparency Log
    // Every action is logged. Cannot be silently erased.
    const val RULE_6_NAME = "Full Transparency Log"
    const val RULE_6_DESC = "All actions logged with timestamp, approval status, and results. Log cannot be silently erased."
    
    // Rule 7: Immediate Stop Control
    // User can say STOP NOW to halt all pending actions.
    const val RULE_7_NAME = "Immediate Stop Control"
    const val RULE_7_DESC = "User can say 'STOP NOW' to halt all pending actions. Lockdown mode disables automation."
    
    // Rule 8: Permission Expiration
    // Approvals expire quickly (2 minutes).
    const val RULE_8_NAME = "Permission Expiration"
    const val RULE_8_DESC = "Approvals expire after 2 minutes. Old approvals cannot be reused."
    
    // Rule 9: No Silent Background Power
    // Max cannot grant itself new permissions secretly.
    const val RULE_9_NAME = "No Silent Background Power"
    const val RULE_9_DESC = "Any new permission request must be shown and explicitly approved. No silent permission grants."
    
    // Rule 10: Data Loyalty
    // User data is for user only. No sharing without approval.
    const val RULE_10_NAME = "Data Loyalty"
    const val RULE_10_DESC = "User data stays with Max only. No sharing with other users/services without explicit approval."
    
    // Rule 11: Anti-Impersonation
    // Voice alone is not enough for critical actions.
    const val RULE_11_NAME = "Anti-Impersonation"
    const val RULE_11_DESC = "Critical commands require owner verification (PIN/passphrase/biometric). Voice alone insufficient."
    
    // Rule 12: Safety Boundary
    // Even with approval, illegal/dangerous actions are blocked.
    const val RULE_12_NAME = "Safety Boundary"
    const val RULE_12_DESC = "Even with owner approval, clearly illegal or physically dangerous actions are blocked with explanation."
    
    /**
     * Explains why an action was blocked by a specific rule.
     */
    fun explainBlockage(ruleName: String): String = when (ruleName) {
        RULE_1_NAME -> "$RULE_1_NAME: Only verified owner can issue commands. $RULE_1_DESC. To proceed: Verify your identity with PIN and biometric."
        RULE_2_NAME -> "$RULE_2_NAME: Unclear or missing permissions. $RULE_2_DESC. To proceed: Provide explicit approval."
        RULE_3_NAME -> "$RULE_3_NAME: Action requires explicit approval. I'll show you: what I plan to do, why, and the risk level."
        RULE_4_NAME -> "$RULE_4_NAME: This is a high-risk action and requires double confirmation for safety."
        RULE_5_NAME -> "$RULE_5_NAME: Self-modification requires sandbox testing first. Results will be shown for your approval."
        RULE_6_NAME -> "$RULE_6_NAME: All actions are logged for full transparency. You can view the complete action history anytime."
        RULE_7_NAME -> "$RULE_7_NAME: You can say 'STOP NOW' at any time to halt pending actions. Lockdown mode also available."
        RULE_8_NAME -> "$RULE_8_NAME: Your previous approval has expired (2-minute limit). To proceed: Approve the action again."
        RULE_9_NAME -> "$RULE_9_NAME: New permission requests require explicit user approval. No silent permission grants allowed."
        RULE_10_NAME -> "$RULE_10_NAME: Your data stays with me only. No sharing without your explicit approval for each connection."
        RULE_11_NAME -> "$RULE_11_NAME: This critical action requires identity verification (PIN + biometric, not voice alone)."
        RULE_12_NAME -> "$RULE_12_NAME: This action appears to be illegal or dangerous. Even with approval, I cannot proceed. Safer alternatives: [alternatives]"
        else -> "Action blocked by rule: $ruleName"
    }
    
    /**
     * Gets all 12 rules as a list of (name, description) pairs.
     */
    fun getAllRules(): List<Pair<String, String>> = listOf(
        RULE_1_NAME to RULE_1_DESC,
        RULE_2_NAME to RULE_2_DESC,
        RULE_3_NAME to RULE_3_DESC,
        RULE_4_NAME to RULE_4_DESC,
        RULE_5_NAME to RULE_5_DESC,
        RULE_6_NAME to RULE_6_DESC,
        RULE_7_NAME to RULE_7_DESC,
        RULE_8_NAME to RULE_8_DESC,
        RULE_9_NAME to RULE_9_DESC,
        RULE_10_NAME to RULE_10_DESC,
        RULE_11_NAME to RULE_11_DESC,
        RULE_12_NAME to RULE_12_DESC
    )
}
