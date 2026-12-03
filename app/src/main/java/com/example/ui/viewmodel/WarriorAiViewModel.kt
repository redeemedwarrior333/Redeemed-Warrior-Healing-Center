package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.AiMessage
import com.example.data.model.HealingToolType
import com.example.data.repository.FirestoreRepository
import com.example.data.repository.WarriorAiRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface AiStreamUiState {
    data object Idle : AiStreamUiState
    data object Loading : AiStreamUiState
    data class Streaming(val text: String) : AiStreamUiState
    data class Success(val text: String) : AiStreamUiState
    data class Error(val message: String) : AiStreamUiState
}

class WarriorAiViewModel(
    private val firestoreRepository: FirestoreRepository,
    private val aiRepository: WarriorAiRepository,
    private val currentUserId: String
) : ViewModel() {

    val companionHistory: StateFlow<List<AiMessage>> =
        firestoreRepository.observeAiMessages(currentUserId, TOOL_COMPANION)
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                Log.w(TAG, "Error observing AI history", firestoreError ?: error)
                emit(emptyList())
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private val _companionStreamState = MutableStateFlow<AiStreamUiState>(AiStreamUiState.Idle)
    val companionStreamState: StateFlow<AiStreamUiState> = _companionStreamState.asStateFlow()

    private val _toolStreamState = MutableStateFlow<AiStreamUiState>(AiStreamUiState.Idle)
    val toolStreamState: StateFlow<AiStreamUiState> = _toolStreamState.asStateFlow()

    private val _crisisAlertVisible = MutableStateFlow(false)
    val crisisAlertVisible: StateFlow<Boolean> = _crisisAlertVisible.asStateFlow()

    // Ephemeral session messages when user opts out of saving AI history
    private val _ephemeralMessages = MutableStateFlow<List<AiMessage>>(emptyList())
    val ephemeralMessages: StateFlow<List<AiMessage>> = _ephemeralMessages.asStateFlow()

    fun sendCompanionMessage(
        message: String,
        faithEnabled: Boolean,
        aiMemoryConsent: Boolean,
        ownerToneNote: String
    ) {
        val clean = message.trim()
        if (clean.isBlank()) return
        val crisis = aiRepository.detectCrisisSignals(clean)
        if (crisis) {
            _crisisAlertVisible.value = true
        }

        val currentHistory = if (aiMemoryConsent) companionHistory.value else _ephemeralMessages.value

        viewModelScope.launch {
            val userMsg = AiMessage(
                userId = currentUserId,
                toolId = TOOL_COMPANION,
                sender = "USER",
                text = clean,
                safetyFlagged = crisis
            )
            if (aiMemoryConsent) {
                firestoreRepository.saveAiMessage(TOOL_COMPANION, "USER", clean, crisis)
            } else {
                _ephemeralMessages.value = _ephemeralMessages.value + userMsg
            }

            _companionStreamState.value = AiStreamUiState.Loading
            var finalReply = ""
            try {
                aiRepository.streamCompanionReply(
                    userMessage = clean,
                    history = currentHistory,
                    faithEncouragementEnabled = faithEnabled,
                    ownerToneNote = ownerToneNote
                ).collect { partial ->
                    finalReply = partial
                    _companionStreamState.value = AiStreamUiState.Streaming(partial)
                }

                if (finalReply.isNotBlank()) {
                    if (aiMemoryConsent) {
                        firestoreRepository.saveAiMessage(TOOL_COMPANION, "WARRIOR_AI", finalReply, crisis)
                    } else {
                        _ephemeralMessages.value = _ephemeralMessages.value + AiMessage(
                            userId = currentUserId,
                            toolId = TOOL_COMPANION,
                            sender = "WARRIOR_AI",
                            text = finalReply,
                            safetyFlagged = crisis
                        )
                    }
                    _companionStreamState.value = AiStreamUiState.Idle
                } else {
                    _companionStreamState.value = AiStreamUiState.Error("The Warrior Within AI returned an empty response.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Companion AI timed out", e)
                _companionStreamState.value = AiStreamUiState.Error("Response timed out after 60 seconds. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Companion AI generation failed", e)
                _companionStreamState.value = AiStreamUiState.Error(
                    e.localizedMessage ?: "Unable to connect to The Warrior Within AI right now."
                )
            }
        }
    }

    fun runSpecializedTool(
        tool: HealingToolType,
        primaryInput: String,
        secondaryInput: String,
        faithEnabled: Boolean
    ) {
        val clean = primaryInput.trim()
        if (clean.isBlank()) {
            _toolStreamState.value = AiStreamUiState.Error("Please share a few words above so your companion can guide you.")
            return
        }
        val crisis = aiRepository.detectCrisisSignals("$clean $secondaryInput")
        if (crisis) {
            _crisisAlertVisible.value = true
        }

        viewModelScope.launch {
            _toolStreamState.value = AiStreamUiState.Loading
            var finalReply = ""
            try {
                aiRepository.streamSpecializedTool(
                    tool = tool,
                    primaryInput = clean,
                    secondaryInput = secondaryInput.trim(),
                    faithEncouragementEnabled = faithEnabled
                ).collect { partial ->
                    finalReply = partial
                    _toolStreamState.value = AiStreamUiState.Streaming(partial)
                }
                if (finalReply.isNotBlank()) {
                    _toolStreamState.value = AiStreamUiState.Success(finalReply)
                } else {
                    _toolStreamState.value = AiStreamUiState.Error("No reflection returned. Please try again.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Tool generation timed out", e)
                _toolStreamState.value = AiStreamUiState.Error("Generation timed out after 60 seconds. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Tool AI failed", e)
                _toolStreamState.value = AiStreamUiState.Error(
                    e.localizedMessage ?: "Unable to generate reflection right now."
                )
            }
        }
    }

    fun resetToolState() {
        _toolStreamState.value = AiStreamUiState.Idle
    }

    fun clearCompanionHistory() {
        viewModelScope.launch {
            _ephemeralMessages.value = emptyList()
            firestoreRepository.clearAiHistory(TOOL_COMPANION)
        }
    }

    fun dismissCrisisAlert() {
        _crisisAlertVisible.value = false
    }

    companion object {
        private const val TAG = "WarriorAiVM"
        const val TOOL_COMPANION = "COMPANION"
    }
}
