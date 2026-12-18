package com.nemotex.app.ui.chats

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.unit.dp
import com.nemotex.app.data.local.ConversationSummary
import com.nemotex.app.ui.components.DemoNotice
import kotlinx.coroutines.flow.StateFlow

const val CHAT_LIST_TAG = "chat_list"

@Composable
fun ChatListScreen(
    uiState: StateFlow<ChatListUiState>,
    onRetry: () -> Unit,
    onOpenConversation: (String) -> Unit,
    onBack: () -> Unit,
) {
    val state by uiState.collectAsState()
    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(onClick = onBack) { Text("Back") }
                Text(
                    text = "Your local demos",
                    modifier = Modifier.padding(start = 8.dp),
                    color = MaterialTheme.colorScheme.onBackground,
                    style = MaterialTheme.typography.headlineSmall,
                )
            }
            DemoNotice(modifier = Modifier.padding(vertical = 12.dp))
            when (state) {
                ChatListUiState.Loading -> LoadingState(
                    "Loading local demo conversations…",
                    modifier = Modifier.weight(1f),
                )
                is ChatListUiState.Error -> ErrorState(
                    message = (state as ChatListUiState.Error).message,
                    onRetry = onRetry,
                    modifier = Modifier.weight(1f),
                )
                is ChatListUiState.Content -> {
                    val conversations = (state as ChatListUiState.Content).conversations
                    if (conversations.isEmpty()) {
                        EmptyState("No local demo conversations yet.", modifier = Modifier.weight(1f))
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .weight(1f)
                                .semantics { testTag = CHAT_LIST_TAG },
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            items(conversations, key = ConversationSummary::id) { conversation ->
                                ConversationRow(
                                    conversation = conversation,
                                    onClick = { onOpenConversation(conversation.id) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ConversationRow(conversation: ConversationSummary, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.medium,
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = conversation.displayName,
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = conversation.latestMessage ?: "No sample messages.",
                modifier = Modifier.padding(top = 4.dp),
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                text = "Local demo · Not delivered",
                modifier = Modifier.padding(top = 8.dp),
                color = MaterialTheme.colorScheme.secondary,
                style = MaterialTheme.typography.labelMedium,
            )
        }
    }
}

@Composable
internal fun LoadingState(message: String, modifier: Modifier = Modifier.fillMaxSize()) {
    Column(
        modifier = modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        CircularProgressIndicator()
        Text(message, modifier = Modifier.padding(top = 12.dp))
    }
}

@Composable
internal fun EmptyState(message: String, modifier: Modifier = Modifier.fillMaxSize()) {
    Column(
        modifier = modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(message, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
    }
}

@Composable
internal fun ErrorState(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier.fillMaxSize(),
) {
    Column(
        modifier = modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = "Couldn't load local demo data",
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.titleMedium,
        )
        Text(message, modifier = Modifier.padding(top = 8.dp))
        Button(onClick = onRetry, modifier = Modifier.padding(top = 12.dp)) {
            Text("Retry")
        }
    }
}
