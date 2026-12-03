package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.CommunityPost
import com.example.data.model.OhanaBoard
import com.example.data.model.UiState
import com.example.data.repository.FirestoreRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class OhanaViewModel(
    private val repository: FirestoreRepository,
    private val currentUserId: String
) : ViewModel() {

    private val _selectedBoard = MutableStateFlow<OhanaBoard?>(null)
    val selectedBoard: StateFlow<OhanaBoard?> = _selectedBoard.asStateFlow()

    val postsState: StateFlow<UiState<List<CommunityPost>>> = combine(
        repository.observeCommunityPosts(),
        repository.observeBlockedUserIds(currentUserId),
        _selectedBoard
    ) { posts, blockedIds, board ->
        val filtered = posts
            .filter { it.authorId !in blockedIds }
            .filter { board == null || it.board == board.name }
        UiState.Success(filtered) as UiState<List<CommunityPost>>
    }.catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val root = firestoreError ?: error
        Log.w(TAG, "Error observing Ohana community posts", root)
        emit(UiState.Error(root.message ?: "Unable to load Ohana community"))
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    private val _feedback = MutableStateFlow<String?>(null)
    val feedback: StateFlow<String?> = _feedback.asStateFlow()

    fun selectBoard(board: OhanaBoard?) {
        _selectedBoard.value = board
    }

    fun publishPost(
        displayName: String,
        anonymousPost: Boolean,
        board: OhanaBoard,
        title: String,
        content: String
    ) {
        if (title.isBlank() || content.isBlank()) {
            _feedback.value = "Please enter both a title and message."
            return
        }
        viewModelScope.launch {
            repository.createCommunityPost(
                displayName = displayName,
                anonymousPost = anonymousPost,
                board = board.name,
                title = title,
                content = content
            ).onSuccess {
                _feedback.value = "Shared with Warrior Women Ohana."
            }.onFailure {
                _feedback.value = it.localizedMessage ?: "Could not publish post."
            }
        }
    }

    fun sendHeart(postId: String) {
        viewModelScope.launch {
            repository.sendHeartToPost(postId)
        }
    }

    fun deleteOwnPost(postId: String) {
        viewModelScope.launch {
            repository.deleteCommunityPost(postId)
                .onSuccess { _feedback.value = "Post removed." }
                .onFailure { _feedback.value = it.localizedMessage ?: "Failed to remove post." }
        }
    }

    fun reportPost(postId: String, reason: String) {
        viewModelScope.launch {
            repository.reportCommunityPost(postId, reason)
                .onSuccess { _feedback.value = "Report submitted for Ohana moderation. Thank you for keeping our family safe." }
                .onFailure { _feedback.value = it.localizedMessage ?: "Could not submit report." }
        }
    }

    fun blockAuthor(authorId: String) {
        viewModelScope.launch {
            repository.blockUser(authorId)
                .onSuccess { _feedback.value = "User blocked. Their posts are now hidden from your Ohana feed." }
                .onFailure { _feedback.value = it.localizedMessage ?: "Could not block user." }
        }
    }

    fun clearFeedback() {
        _feedback.value = null
    }

    private companion object {
        const val TAG = "OhanaVM"
    }
}
