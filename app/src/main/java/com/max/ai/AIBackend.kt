package com.max.ai

/**
 * Interface for AI backends.
 * Allows swapping different LLM implementations.
 */
interface AIBackend {
    
    suspend fun loadModel(): Boolean
    
    suspend fun generateResponse(prompt: String): String
    
    suspend fun generateCode(prompt: String, language: String): String
    
    fun unloadModel()
    
    fun isReady(): Boolean
}
