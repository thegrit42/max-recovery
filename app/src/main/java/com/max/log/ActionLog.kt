package com.max.log

import java.io.File
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * ActionLog maintains full transparency of all Max actions.
 * Log cannot be silently erased (Rule 6).
 */
class ActionLog(private val logDir: File) {
    
    private val logFile = File(logDir, "max_action_log.txt")
    private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
    
    init {
        logDir.mkdirs()
        if (!logFile.exists()) {
            logFile.createNewFile()
            logFile.appendText("# MAX ACTION LOG - FULL TRANSPARENCY\n")
            logFile.appendText("# Created: ${LocalDateTime.now().format(dateFormatter)}\n")
            logFile.appendText("# This log cannot be silently erased. It provides full traceability.\n")
            logFile.appendText("# Rule 6: Full Transparency Log\n")
            logFile.appendText("\n")
        }
    }
    
    /**
     * Log an action.
     */
    fun log(
        actionType: String,
        description: String,
        approved: Boolean,
        result: String,
        details: Map<String, String> = emptyMap()
    ) {
        val timestamp = LocalDateTime.now().format(dateFormatter)
        val status = if (approved) "APPROVED" else "DENIED"
        
        synchronized(logFile) {
            logFile.appendText("[$timestamp] $actionType - $status\n")
            logFile.appendText("  Description: $description\n")
            logFile.appendText("  Result: $result\n")
            
            details.forEach { (key, value) ->
                logFile.appendText("  $key: $value\n")
            }
            
            logFile.appendText("\n")
        }
    }
    
    /**
     * Get the entire action log.
     */
    fun getLog(): String {
        return if (logFile.exists()) logFile.readText() else "Log not available"
    }
    
    /**
     * Get recent log entries.
     */
    fun getRecentLog(lines: Int = 50): String {
        return if (logFile.exists()) {
            logFile.readLines().takeLast(lines).joinToString("\n")
        } else {
            "Log not available"
        }
    }
    
    /**
     * Get log file size.
     */
    fun getLogSize(): Long {
        return if (logFile.exists()) logFile.length() else 0L
    }
    
    /**
     * Export log to a specific location.
     */
    fun exportLog(destinationFile: File): Boolean {
        return try {
            if (logFile.exists()) {
                logFile.copyTo(destinationFile, overwrite = true)
                log(
                    actionType = "LOG_EXPORT",
                    description = "Action log exported",
                    approved = true,
                    result = "Log exported to: ${destinationFile.absolutePath}"
                )
                true
            } else {
                false
            }
        } catch (e: Exception) {
            log(
                actionType = "LOG_EXPORT_ERROR",
                description = "Failed to export log",
                approved = false,
                result = "Error: ${e.message}"
            )
            false
        }
    }
}
