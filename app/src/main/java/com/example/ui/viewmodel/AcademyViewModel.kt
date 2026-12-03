package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.AcademySeedData
import com.example.data.model.Course
import com.example.data.model.CourseLesson
import com.example.data.model.CourseProgress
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
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AcademyViewModel(
    private val repository: FirestoreRepository,
    private val currentUserId: String
) : ViewModel() {

    private val seedCourses = AcademySeedData.defaultCourses()

    val coursesState: StateFlow<UiState<List<Course>>> = repository.observePublishedCourses()
        .map<List<Course>, UiState<List<Course>>> { remoteCourses ->
            val merged = (seedCourses + remoteCourses)
                .distinctBy { it.id }
                .sortedBy { it.orderIndex }
            UiState.Success(merged)
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            Log.w(TAG, "Error observing remote courses, falling back to core curriculum", firestoreError ?: error)
            emit(UiState.Success(seedCourses))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Success(seedCourses))

    val progressMap: StateFlow<Map<String, CourseProgress>> = repository.observeCourseProgress(currentUserId)
        .map { list -> list.associateBy { it.courseId } }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            Log.w(TAG, "Error observing course progress", firestoreError ?: error)
            emit(emptyMap())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyMap())

    private val _selectedCourseId = MutableStateFlow("course_1")
    private val _remoteLessons = MutableStateFlow<List<CourseLesson>>(emptyList())

    val activeLessons: StateFlow<List<CourseLesson>> = combine(
        _selectedCourseId,
        _remoteLessons
    ) { courseId, remote ->
        val seed = AcademySeedData.defaultLessonsForCourse(courseId)
        (seed + remote.filter { it.courseId == courseId })
            .distinctBy { it.id }
            .sortedBy { it.orderIndex }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), AcademySeedData.defaultLessonsForCourse("course_1"))

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    fun selectCourse(courseId: String) {
        _selectedCourseId.value = courseId
        viewModelScope.launch {
            repository.observePublishedLessons(courseId)
                .catch { error ->
                    if (error is CancellationException) throw error
                    Log.w(TAG, "Error loading remote lessons for $courseId", error)
                    emit(emptyList())
                }
                .collect { remote ->
                    _remoteLessons.value = remote
                }
        }
    }

    fun getLessonsForCourse(courseId: String): List<CourseLesson> {
        val seed = AcademySeedData.defaultLessonsForCourse(courseId)
        val remote = _remoteLessons.value.filter { it.courseId == courseId }
        return (seed + remote).distinctBy { it.id }.sortedBy { it.orderIndex }
    }

    fun markLessonVisited(courseId: String, lessonId: String) {
        val existing = progressMap.value[courseId]
        viewModelScope.launch {
            repository.saveCourseProgress(
                courseId = courseId,
                completedLessonIds = existing?.completedLessonIds ?: emptyList(),
                lastLessonId = lessonId,
                lastQuizScore = existing?.lastQuizScore ?: 0L,
                reflectionNotes = existing?.reflectionNotes ?: ""
            )
        }
    }

    fun completeLessonAndSaveNotes(
        courseId: String,
        lessonId: String,
        quizScorePercent: Long,
        reflectionNotes: String
    ) {
        val existing = progressMap.value[courseId]
        val updatedCompleted = ((existing?.completedLessonIds ?: emptyList()) + lessonId).distinct()
        viewModelScope.launch {
            repository.saveCourseProgress(
                courseId = courseId,
                completedLessonIds = updatedCompleted,
                lastLessonId = lessonId,
                lastQuizScore = quizScorePercent,
                reflectionNotes = reflectionNotes
            ).onSuccess {
                _statusBanner.value = "Lesson & worksheet progress saved!"
            }.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Failed to save progress."
            }
        }
    }

    fun clearBanner() {
        _statusBanner.value = null
    }

    private companion object {
        const val TAG = "AcademyVM"
    }
}
