package com.max.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp

/**
 * MaxChatScreen is the main user interface for Max.
 * Displays conversation, proposals, and approval screens.
 */
@Composable
fun MaxChatScreen(
    onSendMessage: (String) -> Unit,
    onApprove: (Boolean, String) -> Unit,
    onWarningResponse: (Boolean) -> Unit
) {
    var inputText by remember { mutableStateOf("") }
    var messages by remember { mutableStateOf(listOf<ChatMessage>()) }
    var showApprovalScreen by remember { mutableStateOf(false) }
    var currentProposal by remember { mutableStateOf<ProposalDisplay?>(null) }
    var approvalNote by remember { mutableStateOf("") }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(8.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Messages area
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(8.dp)
                )
                .padding(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (messages.isEmpty()) {
                    Text(
                        text = "Hi! I'm Max, your local AI companion.\n\nWhat can I help you with?",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                } else {
                    messages.forEach { message ->
                        ChatMessageBubble(message)
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // Approval screen (if active)
        if (showApprovalScreen && currentProposal != null) {
            ApprovalScreen(
                proposal = currentProposal!!,
                onApprove = { approve, note ->
                    onApprove(approve, note)
                    messages = messages + ChatMessage(
                        text = if (approve) "Approved" else "Denied",
                        isUser = true
                    )
                    showApprovalScreen = false
                    approvalNote = ""
                },
                onNoteChange = { approvalNote = it },
                approvalNote = approvalNote
            )
        } else {
            // Input area
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(8.dp)
                    )
                    .padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 40.dp, max = 100.dp),
                    placeholder = { Text("Type a message...") },
                    shape = RoundedCornerShape(8.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(
                        onSend = {
                            if (inputText.isNotBlank()) {
                                messages = messages + ChatMessage(
                                    text = inputText,
                                    isUser = true
                                )
                                onSendMessage(inputText)
                                inputText = ""
                                // Simulate AI response
                                messages = messages + ChatMessage(
                                    text = "Processing your request...",
                                    isUser = false
                                )
                            }
                        }
                    ),
                    colors = TextFieldDefaults.colors(
                        unfocusedContainerColor = MaterialTheme.colorScheme.background,
                        focusedContainerColor = MaterialTheme.colorScheme.background
                    ),
                    singleLine = false
                )
                
                IconButton(
                    onClick = {
                        if (inputText.isNotBlank()) {
                            messages = messages + ChatMessage(
                                text = inputText,
                                isUser = true
                            )
                            onSendMessage(inputText)
                            inputText = ""
                            // Simulate AI response
                            messages = messages + ChatMessage(
                                text = "Processing your request...",
                                isUser = false
                            )
                        }
                    },
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Send,
                        contentDescription = "Send",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
fun ChatMessageBubble(message: ChatMessage) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.isUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            color = if (message.isUser) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.primaryContainer
            },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .widthIn(max = 300.dp)
                .padding(4.dp)
        ) {
            Text(
                text = message.text,
                modifier = Modifier.padding(12.dp),
                color = if (message.isUser) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onPrimaryContainer
                },
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
fun ApprovalScreen(
    proposal: ProposalDisplay,
    onApprove: (Boolean, String) -> Unit,
    onNoteChange: (String) -> Unit,
    approvalNote: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(8.dp)
            )
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Approval Required",
            style = MaterialTheme.typography.headlineSmall
        )
        
        Surface(
            color = MaterialTheme.colorScheme.errorContainer,
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = proposal.riskLabel,
                modifier = Modifier.padding(8.dp),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
        }
        
        Text(
            text = "What: ${proposal.description}",
            style = MaterialTheme.typography.bodyMedium
        )
        
        Text(
            text = "Why: ${proposal.reason}",
            style = MaterialTheme.typography.bodyMedium
        )
        
        TextField(
            value = approvalNote,
            onValueChange = onNoteChange,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 40.dp, max = 80.dp),
            placeholder = { Text("Add a note (optional)...") },
            shape = RoundedCornerShape(8.dp)
        )
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { onApprove(false, approvalNote) },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Text("Deny")
            }
            
            Button(
                onClick = { onApprove(true, approvalNote) },
                modifier = Modifier.weight(1f)
            ) {
                Text("Approve")
            }
        }
    }
}

data class ChatMessage(
    val text: String,
    val isUser: Boolean
)

data class ProposalDisplay(
    val description: String,
    val reason: String,
    val riskLabel: String
)
