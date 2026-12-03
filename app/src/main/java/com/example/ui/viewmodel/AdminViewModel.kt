package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.AppSettings
import com.example.data.model.CommunityPost
import com.example.data.model.CommunityReport
import com.example.data.model.Course
import com.example.data.model.CourseLesson
import com.example.data.model.PayPalBillingRequest
import com.example.data.model.SubscriptionTier
import com.example.data.model.UserProfile
import com.example.data.repository.FirestoreRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AdminViewModel(
    private val repository: FirestoreRepository
) : ViewModel() {

    val users: StateFlow<List<UserProfile>> = repository.observeAllUsersForAdmin()
        .catch { err ->
            if (err is CancellationException && err.cause !is FirebaseFirestoreException) throw err
            Log.w(TAG, "Admin users list error", err)
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val reports: StateFlow<List<CommunityReport>> = repository.observeOpenReportsForAdmin()
        .catch { err ->
            if (err is CancellationException && err.cause !is FirebaseFirestoreException) throw err
            Log.w(TAG, "Admin reports list error", err)
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val posts: StateFlow<List<CommunityPost>> = repository.observeCommunityPosts()
        .catch { err ->
            if (err is CancellationException && err.cause !is FirebaseFirestoreException) throw err
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val remoteCourses: StateFlow<List<Course>> = repository.observeAllCoursesForAdmin()
        .catch { err ->
            if (err is CancellationException && err.cause !is FirebaseFirestoreException) throw err
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val settings: StateFlow<AppSettings> = repository.observeAppSettings()
        .catch { err ->
            if (err is CancellationException) throw err
            emit(AppSettings())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), AppSettings())

    val billingRequests: StateFlow<List<PayPalBillingRequest>> = repository.observeAllBillingRequestsForAdmin()
        .catch { err ->
            if (err is CancellationException && err.cause !is FirebaseFirestoreException) throw err
            Log.w(TAG, "Admin billing requests error", err)
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private val _adminFeedback = MutableStateFlow<String?>(null)
    val adminFeedback: StateFlow<String?> = _adminFeedback.asStateFlow()

    fun saveSettings(
        plusPrice: Double,
        elitePrice: Double,
        paymentsActive: Boolean,
        paypalBusinessHandle: String,
        paypalPlusCheckoutUrl: String,
        paypalEliteCheckoutUrl: String,
        paypalManageUrl: String,
        aiToneNote: String,
        welcomeBanner: String
    ) {
        viewModelScope.launch {
            repository.adminSaveAppSettings(
                AppSettings(
                    warriorPlusMonthlyPrice = plusPrice,
                    warriorEliteMonthlyPrice = elitePrice,
                    paymentsActive = paymentsActive,
                    paypalBusinessHandle = paypalBusinessHandle,
                    paypalPlusCheckoutUrl = paypalPlusCheckoutUrl,
                    paypalEliteCheckoutUrl = paypalEliteCheckoutUrl,
                    paypalManageUrl = paypalManageUrl,
                    aiSystemToneNote = aiToneNote,
                    dailyWelcomeBanner = welcomeBanner
                )
            ).onSuccess {
                _adminFeedback.value = "PayPal billing & center settings saved."
            }.onFailure {
                _adminFeedback.value = it.localizedMessage ?: "Could not update settings."
            }
        }
    }

    fun approveBillingRequest(request: PayPalBillingRequest, adminNote: String) {
        viewModelScope.launch {
            repository.adminResolveBillingRequest(
                request = request,
                approve = true,
                adminNote = adminNote.ifBlank { "Verified via PayPal" }
            ).onSuccess {
                val tier = SubscriptionTier.fromRaw(request.requestedTier)
                _adminFeedback.value = "Approved PayPal payment & activated ${tier.label} for ${request.userDisplayName}."
            }.onFailure {
                _adminFeedback.value = it.localizedMessage ?: "Failed to approve PayPal request."
            }
        }
    }

    fun declineBillingRequest(request: PayPalBillingRequest, adminNote: String) {
        viewModelScope.launch {
            repository.adminResolveBillingRequest(
                request = request,
                approve = false,
                adminNote = adminNote.ifBlank { "PayPal reference could not be matched. Please re-submit." }
            ).onSuccess {
                _adminFeedback.value = "PayPal request declined with note."
            }.onFailure {
                _adminFeedback.value = it.localizedMessage ?: "Failed to decline PayPal request."
            }
        }
    }

    fun createCourse(
        title: String,
        subtitle: String,
        description: String,
        orderIndex: Long,
        requiredTier: SubscriptionTier,
        published: Boolean
    ) {
        if (title.isBlank() || description.isBlank()) {
            _adminFeedback.value = "Course title and description are required."
            return
        }
        viewModelScope.launch {
            repository.adminCreateCourse(
                title = title,
                subtitle = subtitle,
                description = description,
                orderIndex = orderIndex,
                requiredTier = requiredTier.name,
                published = published
            ).onSuccess {
                _adminFeedback.value = "Course published to Healing Academy."
            }.onFailure {
                _adminFeedback.value = it.localizedMessage ?: "Failed to create course."
            }
        }
    }

    fun toggleCoursePublished(course: Course) {
        viewModelScope.launch {
            val next = !course.published
            repository.adminSetCoursePublished(course.id, next)
                .onSuccess {
                    _adminFeedback.value = if (next) "${course.title} published." else "${course.title} unpublished."
                }
                .onFailure {
                    _adminFeedback.value = it.localizedMessage ?: "Failed to update course status."
                }
        }
    }

    fun addLessonToCourse(
        courseId: String,
        title: String,
        summary: String,
        teachingText: String,
        videoTitle: String,
        activityPrompt: String,
        reflectionQuestion: String,
        worksheetPrompt: String,
        quizQuestion: String,
        quizOptionA: String,
        quizOptionB: String,
        quizOptionC: String,
        correctIndex: Int
    ) {
        if (courseId.isBlank() || title.isBlank() || teachingText.isBlank()) {
            _adminFeedback.value = "Course, lesson title, and teaching content are required."
            return
        }
        val opts = listOf(quizOptionA, quizOptionB, quizOptionC).filter { it.isNotBlank() }
        viewModelScope.launch {
            repository.adminCreateLesson(
                CourseLesson(
                    courseId = courseId,
                    title = title,
                    summary = summary,
                    teachingText = teachingText,
                    videoTitle = videoTitle.ifBlank { "Video Study: $title" },
                    activityPrompt = activityPrompt,
                    reflectionQuestion = reflectionQuestion,
                    worksheetPrompt = worksheetPrompt,
                    quizQuestion = quizQuestion,
                    quizOptions = opts,
                    quizCorrectIndex = correctIndex.toLong().coerceIn(0L, (opts.size - 1).coerceAtLeast(0).toLong()),
                    orderIndex = 10L,
                    published = true
                )
            ).onSuccess {
                _adminFeedback.value = "Lesson & worksheet added to course."
            }.onFailure {
                _adminFeedback.value = it.localizedMessage ?: "Failed to add lesson."
            }
        }
    }

    fun hidePostAndResolve(postId: String, reportId: String?) {
        viewModelScope.launch {
            repository.adminHideCommunityPost(postId, reportId)
                .onSuccess { _adminFeedback.value = "Post hidden & report resolved." }
                .onFailure { _adminFeedback.value = it.localizedMessage ?: "Moderation action failed." }
        }
    }

    fun dismissReport(reportId: String) {
        viewModelScope.launch {
            repository.adminResolveReport(reportId)
                .onSuccess { _adminFeedback.value = "Report marked resolved." }
                .onFailure { _adminFeedback.value = it.localizedMessage ?: "Could not resolve report." }
        }
    }

    fun updateUserTier(userId: String, tier: SubscriptionTier) {
        viewModelScope.launch {
            repository.adminUpdateUserTier(userId, tier)
                .onSuccess { _adminFeedback.value = "Updated user tier to ${tier.label}." }
                .onFailure { _adminFeedback.value = it.localizedMessage ?: "Failed to update user tier." }
        }
    }

    fun clearFeedback() {
        _adminFeedback.value = null
    }

    private companion object {
        const val TAG = "AdminVM"
    }
}
