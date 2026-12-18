package com.nemotex.app.ui.conversation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.nemotex.app.data.ConversationRepository
import com.nemotex.app.data.local.MessageEntity
import com.nemotex.app.ui.chats.EmptyState
import com.nemotex.app.ui.chats.ErrorState
import com.nemotex.app.ui.chats.LoadingState
import com.nemotex.app.ui.components.DemoNotice
import kotlinx.coroutines.flow.StateFlow

const val MESSAGE_INPUT_TAG = "message_input"
const val SAVE_MESSAGE_TAG = "save_local_message"

@Composable
fun ConversationScreen(
    conversationId: String,
    uiState: StateFlow<ConversationUiState>,
    onRetry: () -> Unit,
    onSaveLocalMessage: (String, () -> Unit) -> Unit,
    onBack: () -> Unit,
) {
    val state by uiState.collectAsState()
    val displayName = when (conversationId) {
        ConversationRepository.DEMO_CONVERSATION_ONE -> "Demo contact one"
        ConversationRepository.DEMO_CONVERSATION_TWO -> "Demo contact two"
        else -> "Local demo"
    }
    var draft by remember { mutableStateOf("") }

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .imePadding()
                .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(onClick = onBack) { Text("Back") }
                Text(
                    text = displayName,
                    modifier = Modifier.padding(start = 8.dp),
                    color = MaterialTheme.colorScheme.onBackground,
                    style = MaterialTheme.typography.titleLarge,
                )
            }
            DemoNotice(modifier = Modifier.padding(vertical = 8.dp))
            when {
                state.isLoading -> LoadingState(
                    "Loading local demo messages…",
                    modifier = Modifier.weight(1f),
                )
                state.loadError != null -> ErrorState(
                    message = state.loadError,
                    onRetry = onRetry,
                    modifier = Modifier.weight(1f),
                )
                state.messages.isEmpty() -> EmptyState(
                    "No local demo messages yet.",
                    modifier = Modifier.weight(1f),
                )
                else -> MessageList(
                    messages = state.messages,
                    modifier = Modifier.weight(1f),
                )
            }
            state.sendError?.let { error ->
                Text(
                    text = "Message not saved: $error",
                    modifier = Modifier.padding(vertical = 8.dp),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { testTag = MESSAGE_INPUT_TAG },
                label = { Text("Local demo message") },
                supportingText = { Text("Saved on this device only · Not delivered") },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(
                    onSend = {
                        if (draft.isNotBlank()) {
                            onSaveLocalMessage(draft.trim()) { draft = "" }
                        }
                    },
                ),
                enabled = !state.isSaving,
                maxLines = 4,
            )
            Button(
                onClick = {
                    if (draft.isNotBlank()) {
                        onSaveLocalMessage(draft.trim()) { draft = "" }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
                    .semantics { testTag = SAVE_MESSAGE_TAG },
                enabled = draft.isNotBlank() && !state.isSaving,
            ) {
                Text(if (state.isSaving) "Saving locally…" else "Save on this device")
            }
        }
    }
}

@Composable
private fun MessageList(messages: List<MessageEntity>, modifier: Modifier = Modifier) {
    val listState = rememberLazyListState()
    androidx.compose.runtime.LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }
    LazyColumn(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        state = listState,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(messages, key = MessageEntity::id) { message ->
            val isLocalUser = message.sender == ConversationRepository.SENDER_YOU
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = if (isLocalUser) Alignment.End else Alignment.Start,
            ) {
                Surface(
                    color = if (isLocalUser) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.surface
                    },
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                        Text(
                            text = if (isLocalUser) "You · local demo" else "Example · demo contact",
                            color = if (isLocalUser) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.secondary
                            },
                            style = MaterialTheme.typography.labelSmall,
                        )
                        Text(
                            text = message.body,
                            modifier = Modifier.padding(top = 4.dp),
                            color = if (isLocalUser) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    }
                }
                Text(
                    text = if (isLocalUser) "Saved on this device · Not delivered" else "Sample only · Not sent",
                    modifier = Modifier.padding(top = 3.dp, start = 4.dp, end = 4.dp),
                    color = MaterialTheme.colorScheme.secondary,
                    style = MaterialTheme.typography.labelSmall,
                )
            }
        }
    }
}
