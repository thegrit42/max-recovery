package com.max

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import com.max.ai.QwenCoderBackend
import com.max.core.MaxCore
import com.max.memory.MemoryBank
import com.max.ui.MaxChatScreen
import com.max.ui.theme.MaxTheme
import kotlinx.coroutines.launch
import java.io.File

class MainActivity : ComponentActivity() {
    private lateinit var maxCore: MaxCore
    private lateinit var aiBackend: QwenCoderBackend

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val memoryDir = File(filesDir, "memory").apply { mkdirs() }
        val logDir = File(filesDir, "logs").apply { mkdirs() }

        aiBackend = QwenCoderBackend()
        val memory = MemoryBank(memoryDir)

        maxCore = MaxCore(
            aiBackend = aiBackend,
            memory = memory,
            logDir = logDir
        )

        lifecycleScope.launch {
            aiBackend.loadModel()
        }

        setContent {
            MaxTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MaxChatScreen(
                        onSendMessage = { message ->
                            maxCore.processUserMessage(message)
                        },
                        onApprove = { approved, note ->
                            maxCore.handleApprovalResponse(approved, note)
                        },
                        onWarningResponse = { proceed ->
                            maxCore.handleWarningResponse(proceed)
                        }
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        maxCore.setOwnerVerified(true)
    }
}
