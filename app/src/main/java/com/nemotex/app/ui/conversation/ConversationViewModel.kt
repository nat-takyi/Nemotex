package com.nemotex.app.ui.conversation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.nemotex.app.data.ConversationRepository
import com.nemotex.app.data.local.MessageEntity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

data class ConversationUiState(
    val messages: List<MessageEntity> = emptyList(),
    val isLoading: Boolean = true,
    val loadError: String? = null,
    val sendError: String? = null,
    val isSaving: Boolean = false,
)

class ConversationViewModel(
    private val conversationId: String,
    private val repository: ConversationRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(ConversationUiState())
    val uiState: StateFlow<ConversationUiState> = _uiState.asStateFlow()
    private var observeJob: Job? = null

    init {
        observeMessages()
    }

    fun retry() {
        observeMessages()
    }

    fun saveLocalMessage(body: String, onSaved: () -> Unit) {
        if (body.isBlank() || _uiState.value.isSaving) return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true, sendError = null)
            try {
                repository.addLocalMessage(conversationId, body)
                _uiState.value = _uiState.value.copy(isSaving = false)
                onSaved()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: Exception) {
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    sendError = failure.message ?: "This demo message could not be saved.",
                )
            }
        }
    }

    private fun observeMessages() {
        observeJob?.cancel()
        observeJob = viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, loadError = null)
            try {
                repository.observeMessages(conversationId).collect { messages ->
                    _uiState.value = _uiState.value.copy(
                        messages = messages,
                        isLoading = false,
                        loadError = null,
                    )
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    loadError = failure.message ?: "This local demo conversation could not be loaded.",
                )
            }
        }
    }

    companion object {
        fun factory(conversationId: String, repository: ConversationRepository) =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    require(modelClass.isAssignableFrom(ConversationViewModel::class.java))
                    return ConversationViewModel(conversationId, repository) as T
                }
            }
    }
}
