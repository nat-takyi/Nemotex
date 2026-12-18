package com.nemotex.app.ui.chats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.nemotex.app.data.ConversationRepository
import com.nemotex.app.data.local.ConversationSummary
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

sealed interface ChatListUiState {
    data object Loading : ChatListUiState
    data class Content(val conversations: List<ConversationSummary>) : ChatListUiState
    data class Error(val message: String) : ChatListUiState
}

class ChatListViewModel(
    private val repository: ConversationRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow<ChatListUiState>(ChatListUiState.Loading)
    val uiState: StateFlow<ChatListUiState> = _uiState.asStateFlow()
    private var loadJob: Job? = null

    init {
        load()
    }

    fun retry() {
        load()
    }

    private fun load() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.value = ChatListUiState.Loading
            try {
                repository.ensureDemoData()
                repository.observeConversations().collect { conversations ->
                    _uiState.value = ChatListUiState.Content(conversations)
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: Exception) {
                _uiState.value = ChatListUiState.Error(
                    failure.message ?: "Local demo conversations could not be loaded.",
                )
            }
        }
    }

    companion object {
        fun factory(repository: ConversationRepository) =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    require(modelClass.isAssignableFrom(ChatListViewModel::class.java))
                    return ChatListViewModel(repository) as T
                }
            }
    }
}
