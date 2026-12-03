package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.JournalCategory
import com.example.data.model.JournalEntry
import com.example.data.model.UiState
import com.example.data.repository.FirestoreRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class JournalViewModel(
    private val repository: FirestoreRepository,
    private val currentUserId: String
) : ViewModel() {

    val entriesState: StateFlow<UiState<List<JournalEntry>>> = repository.observeJournalEntries(currentUserId)
        .map<List<JournalEntry>, UiState<List<JournalEntry>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val root = firestoreError ?: error
            Log.w(TAG, "Error observing private journal", root)
            emit(UiState.Error(root.message ?: "Unable to load private journal"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    private val _selectedCategory = MutableStateFlow<JournalCategory?>(null)
    val selectedCategory: StateFlow<JournalCategory?> = _selectedCategory.asStateFlow()

    private val _feedback = MutableStateFlow<String?>(null)
    val feedback: StateFlow<String?> = _feedback.asStateFlow()

    fun setCategoryFilter(category: JournalCategory?) {
        _selectedCategory.value = category
    }

    fun saveEntry(
        existingId: String = "",
        category: JournalCategory,
        title: String,
        content: String,
        mood: String,
        moodIntensity: Int,
        gratitudeNote: String,
        triggerNote: String,
        boundaryNote: String
    ) {
        if (content.isBlank()) {
            _feedback.value = "Please write a few words before saving."
            return
        }
        viewModelScope.launch {
            val entry = JournalEntry(
                id = existingId,
                userId = currentUserId,
                category = category.name,
                title = title.ifBlank { category.displayName },
                content = content,
                mood = mood,
                moodIntensity = moodIntensity.toLong(),
                gratitudeNote = gratitudeNote.takeIf { it.isNotBlank() },
                triggerNote = triggerNote.takeIf { it.isNotBlank() },
                boundaryNote = boundaryNote.takeIf { it.isNotBlank() }
            )
            repository.saveJournalEntry(entry)
                .onSuccess { _feedback.value = "Saved privately to your sanctuary journal." }
                .onFailure { _feedback.value = it.localizedMessage ?: "Failed to save entry." }
        }
    }

    fun deleteEntry(entryId: String) {
        viewModelScope.launch {
            repository.deleteJournalEntry(entryId)
                .onSuccess { _feedback.value = "Journal entry deleted." }
                .onFailure { _feedback.value = it.localizedMessage ?: "Could not delete entry." }
        }
    }

    fun clearFeedback() {
        _feedback.value = null
    }

    private companion object {
        const val TAG = "JournalVM"
    }
}
