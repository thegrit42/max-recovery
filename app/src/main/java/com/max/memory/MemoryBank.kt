package com.max.memory

import java.io.File
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * MemoryBank manages Max's memory:
 * - Short-term: Current conversation context (auto-cleared)
 * - Long-term: Approved preferences (requires explicit approval)
 */
class MemoryBank(private val memoryDir: File) {
    
    private val shortTermMemory = mutableListOf<String>()
    private val longTermMemoryFile = File(memoryDir, "long_term_memory.txt")
    private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
    private val mutex = Mutex()
    
    init {
        memoryDir.mkdirs()
        if (!longTermMemoryFile.exists()) {
            longTermMemoryFile.createNewFile()
        }
    }
    
    /**
     * Add to short-term memory (conversation context).
     */
    suspend fun addShortTerm(entry: String) {
        mutex.withLock {
            shortTermMemory.add("[${ LocalDateTime.now().format(dateFormatter)}] $entry")
            // Keep only last 100 entries
            if (shortTermMemory.size > 100) {
                shortTermMemory.removeAt(0)
            }
        }
    }
    
    /**
     * Get short-term memory.
     */
    suspend fun getShortTerm(): List<String> {
        return mutex.withLock { shortTermMemory.toList() }
    }
    
    /**
     * Clear short-term memory (on session end).
     */
    suspend fun clearShortTerm() {
        mutex.withLock {
            shortTermMemory.clear()
        }
    }
    
    /**
     * Add to long-term memory (requires approval).
     * This is logged as a MEMORY_WRITE action.
     */
    suspend fun addLongTerm(entry: String, approved: Boolean = false): Boolean {
        if (!approved) return false
        
        return mutex.withLock {
            try {
                val timestamp = LocalDateTime.now().format(dateFormatter)
                longTermMemoryFile.appendText("[$timestamp] $entry\n")
                true
            } catch (e: Exception) {
                false
            }
        }
    }
    
    /**
     * Get long-term memory.
     */
    suspend fun getLongTerm(): String {
        return mutex.withLock {
            if (longTermMemoryFile.exists()) {
                longTermMemoryFile.readText()
            } else {
                "No long-term memory stored"
            }
        }
    }
    
    /**
     * Forget entries matching a query.
     * This is logged as a MEMORY_FORGET action.
     */
    suspend fun forgetMatching(query: String): Int {
        return mutex.withLock {
            if (!longTermMemoryFile.exists()) return 0
            
            val lines = longTermMemoryFile.readLines()
            val remainingLines = lines.filter { !it.contains(query, ignoreCase = true) }
            val removedCount = lines.size - remainingLines.size
            
            longTermMemoryFile.writeText(remainingLines.joinToString("\n"))
            removedCount
        }
    }
    
    /**
     * Search long-term memory.
     */
    suspend fun search(query: String): List<String> {
        return mutex.withLock {
            if (!longTermMemoryFile.exists()) return emptyList()
            
            longTermMemoryFile.readLines()
                .filter { it.contains(query, ignoreCase = true) }
        }
    }
    
    /**
     * Get memory statistics.
     */
    suspend fun getStats(): MemoryStats {
        return mutex.withLock {
            MemoryStats(
                shortTermEntries = shortTermMemory.size,
                longTermSize = if (longTermMemoryFile.exists()) longTermMemoryFile.length() else 0L,
                longTermEntries = if (longTermMemoryFile.exists()) longTermMemoryFile.readLines().size else 0
            )
        }
    }
}

data class MemoryStats(
    val shortTermEntries: Int,
    val longTermSize: Long,
    val longTermEntries: Int
)
