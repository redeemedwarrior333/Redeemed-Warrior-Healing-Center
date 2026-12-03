package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.AcademySeedData
import com.example.data.model.AppSettings
import com.example.data.model.DailySanctuaryInspiration
import com.example.data.model.PayPalBillingRequest
import com.example.data.model.SubscriptionTier
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.repository.FirestoreRepository
import com.example.data.repository.PreferencesRepository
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
import java.util.Calendar

class SanctuaryViewModel(
    private val repository: FirestoreRepository,
    private val preferencesRepository: PreferencesRepository,
    private val currentUserId: String,
    initialDisplayName: String,
    initialEmail: String?
) : ViewModel() {

    val profileState: StateFlow<UiState<UserProfile?>> = repository.observeUserProfile(currentUserId)
        .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val root = firestoreError ?: error
            Log.w(TAG, "Error observing user profile", root)
            emit(UiState.Error(root.message ?: "Failed to load sanctuary profile"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    val appSettings: StateFlow<AppSettings> = repository.observeAppSettings()
        .catch { error ->
            if (error is CancellationException) throw error
            Log.w(TAG, "Failed to load app settings, using defaults", error)
            emit(AppSettings())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = AppSettings()
        )

    val billingRequests: StateFlow<List<PayPalBillingRequest>> = repository.observeUserBillingRequests(currentUserId)
        .catch { error ->
            if (error is CancellationException && error.cause !is FirebaseFirestoreException) throw error
            Log.w(TAG, "Error observing PayPal billing requests", error)
            emit(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList()
        )

    val darkSanctuaryMode: StateFlow<Boolean> = preferencesRepository.darkSanctuaryMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), false)

    val dailyReminderWindow: StateFlow<String> = preferencesRepository.dailyReminderWindow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), "8:00 AM Morning Peace")

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    val todayInspiration: DailySanctuaryInspiration by lazy {
        val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        val list = AcademySeedData.dailyInspirations
        list[dayOfYear % list.size]
    }

    init {
        viewModelScope.launch {
            repository.ensureUserProfile(initialDisplayName, initialEmail)
                .onFailure { err ->
                    Log.w(TAG, "Could not ensure initial profile", err)
                }
        }
    }

    fun savePreferences(
        displayName: String,
        focusAreas: List<String>,
        personalGoal: String,
        faithContentEnabled: Boolean,
        aiMemoryConsent: Boolean,
        notificationsEnabled: Boolean,
        onboardingCompleted: Boolean
    ) {
        viewModelScope.launch {
            repository.updateUserPreferences(
                userId = currentUserId,
                displayName = displayName,
                focusAreas = focusAreas,
                personalGoal = personalGoal,
                faithContentEnabled = faithContentEnabled,
                aiMemoryConsent = aiMemoryConsent,
                notificationsEnabled = notificationsEnabled,
                onboardingCompleted = onboardingCompleted
            ).onSuccess {
                _actionMessage.value = "Sanctuary preferences saved."
            }.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "Could not save preferences."
            }
        }
    }

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setDarkSanctuaryMode(enabled)
        }
    }

    fun setReminderWindow(window: String) {
        viewModelScope.launch {
            preferencesRepository.setDailyReminderWindow(window)
            _actionMessage.value = "Daily reminder window set to $window."
        }
    }

    fun submitPayPalVerification(
        tier: SubscriptionTier,
        paypalReference: String,
        amountUsd: Double
    ) {
        val currentProfile = (profileState.value as? UiState.Success)?.data
        val displayName = currentProfile?.displayName ?: "Warrior"
        val email = currentProfile?.email.orEmpty()
        viewModelScope.launch {
            repository.submitPayPalBillingRequest(
                userEmail = email,
                userDisplayName = displayName,
                requestedTier = tier,
                paypalReference = paypalReference,
                amountUsd = amountUsd
            ).onSuccess {
                _actionMessage.value = "PayPal reference submitted! Your ${tier.label} activation is awaiting owner verification."
            }.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "Could not submit PayPal reference."
            }
        }
    }

    fun cancelBillingRequest(requestId: String) {
        viewModelScope.launch {
            repository.cancelPendingBillingRequest(requestId)
                .onSuccess { _actionMessage.value = "Pending PayPal verification cancelled." }
                .onFailure { _actionMessage.value = it.localizedMessage ?: "Could not cancel request." }
        }
    }

    fun clearActionMessage() {
        _actionMessage.value = null
    }

    private companion object {
        const val TAG = "SanctuaryVM"
    }
}
