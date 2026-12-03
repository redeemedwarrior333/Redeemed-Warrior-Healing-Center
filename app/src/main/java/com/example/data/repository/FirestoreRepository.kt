package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.model.AiMessage
import com.example.data.model.AppSettings
import com.example.data.model.BlockedUser
import com.example.data.model.CommunityPost
import com.example.data.model.CommunityReport
import com.example.data.model.Course
import com.example.data.model.CourseLesson
import com.example.data.model.CourseProgress
import com.example.data.model.JournalEntry
import com.example.data.model.PayPalBillingRequest
import com.example.data.model.PayPalUrlValidator
import com.example.data.model.SubscriptionTier
import com.example.data.model.UserProfile
import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class FirestoreRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
        }
        return uid
    }

    private fun <T> Flow<T>.logStreamErrors(uid: String, path: String, op: OperationType): Flow<T> =
        catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val exceptionToLog = firestoreError ?: (error as? Exception)
            if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                handleFirestoreError(exceptionToLog, op, path)
            }
            throw error
        }

    // --- USER PROFILE & PREFERENCES ---

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Cross-user profile observation rejected." }
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .logStreamErrors(uid, path, OperationType.GET)
        )
    }

    suspend fun ensureUserProfile(displayName: String, email: String?): Result<UserProfile> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            val docRef = db.collection("users").document(uid)
            val existing = docRef.get().await()
            if (existing.exists()) {
                val profile = existing.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?: UserProfile(id = uid, userId = uid, displayName = displayName)
                Result.success(profile)
            } else {
                val safeName = displayName.trim().ifBlank { "Warrior" }.take(80)
                val payload = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "displayName" to safeName,
                    "focusAreas" to emptyList<String>(),
                    "personalGoal" to "",
                    "faithContentEnabled" to true,
                    "aiMemoryConsent" to true,
                    "notificationsEnabled" to true,
                    "onboardingCompleted" to false,
                    "subscriptionTier" to SubscriptionTier.FREE_WARRIOR.name,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (!email.isNullOrBlank()) {
                    payload["email"] = email.trim().take(120)
                }
                docRef.set(payload).await()
                Result.success(
                    UserProfile(
                        id = uid,
                        userId = uid,
                        displayName = safeName,
                        email = email.orEmpty(),
                        subscriptionTier = SubscriptionTier.FREE_WARRIOR.name
                    )
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateUserPreferences(
        userId: String,
        displayName: String,
        focusAreas: List<String>,
        personalGoal: String,
        faithContentEnabled: Boolean,
        aiMemoryConsent: Boolean,
        notificationsEnabled: Boolean,
        onboardingCompleted: Boolean
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Cannot edit another user's profile." }
            val updates = mapOf(
                "displayName" to displayName.trim().ifBlank { "Warrior" }.take(80),
                "focusAreas" to focusAreas.take(10),
                "personalGoal" to personalGoal.trim().take(300),
                "faithContentEnabled" to faithContentEnabled,
                "aiMemoryConsent" to aiMemoryConsent,
                "notificationsEnabled" to notificationsEnabled,
                "onboardingCompleted" to onboardingCompleted,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("users").document(uid).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- PRIVATE HEALING JOURNAL ---

    fun observeJournalEntries(userId: String): Flow<List<JournalEntry>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Cross-user journal read rejected." }
        val path = "users/$userId/journal_entries"
        emitAll(
            db.collection("users").document(uid).collection("journal_entries")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(JournalEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logStreamErrors(uid, path, OperationType.LIST)
        )
    }

    suspend fun saveJournalEntry(entry: JournalEntry): Result<Unit> {
        var path = "users/unknown/journal_entries"
        return try {
            val uid = requireUserId()
            val cleanContent = entry.content.trim().take(5000)
            require(cleanContent.isNotBlank()) { "Journal content cannot be empty." }
            val cleanTitle = entry.title.trim().take(120)
            val cleanMood = entry.mood.trim().take(40)
            val intensity = entry.moodIntensity.coerceIn(1L, 5L)

            val colRef = db.collection("users").document(uid).collection("journal_entries")
            val isNew = entry.id.isBlank()
            val docRef = if (isNew) colRef.document() else colRef.document(entry.id)
            path = docRef.path

            val optionalGratitude = entry.gratitudeNote?.trim()?.take(500)?.takeIf { it.isNotBlank() }
            val optionalTrigger = entry.triggerNote?.trim()?.take(500)?.takeIf { it.isNotBlank() }
            val optionalBoundary = entry.boundaryNote?.trim()?.take(500)?.takeIf { it.isNotBlank() }

            if (isNew) {
                val payload = mapOf(
                    "userId" to uid,
                    "category" to entry.category,
                    "title" to cleanTitle,
                    "content" to cleanContent,
                    "mood" to cleanMood,
                    "moodIntensity" to intensity,
                    "gratitudeNote" to optionalGratitude,
                    "triggerNote" to optionalTrigger,
                    "boundaryNote" to optionalBoundary,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null } as Map<String, Any>
                docRef.set(payload).await()
            } else {
                val updates = mutableMapOf<String, Any>(
                    "category" to entry.category,
                    "title" to cleanTitle,
                    "content" to cleanContent,
                    "mood" to cleanMood,
                    "moodIntensity" to intensity,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (optionalGratitude != null) updates["gratitudeNote"] = optionalGratitude
                if (optionalTrigger != null) updates["triggerNote"] = optionalTrigger
                if (optionalBoundary != null) updates["boundaryNote"] = optionalBoundary
                docRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteJournalEntry(entryId: String): Result<Unit> {
        var path = "users/unknown/journal_entries/$entryId"
        return try {
            val uid = requireUserId()
            require(entryId.isNotBlank()) { "Entry ID required." }
            val docRef = db.collection("users").document(uid).collection("journal_entries").document(entryId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- COURSE PROGRESS & HEALING ACADEMY ---

    fun observeCourseProgress(userId: String): Flow<List<CourseProgress>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Cross-user progress read rejected." }
        val path = "users/$userId/course_progress"
        emitAll(
            db.collection("users").document(uid).collection("course_progress")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(CourseProgress::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logStreamErrors(uid, path, OperationType.LIST)
        )
    }

    suspend fun saveCourseProgress(
        courseId: String,
        completedLessonIds: List<String>,
        lastLessonId: String,
        lastQuizScore: Long,
        reflectionNotes: String
    ): Result<Unit> {
        var path = "users/unknown/course_progress/$courseId"
        return try {
            val uid = requireUserId()
            require(courseId.isNotBlank()) { "Course ID required." }
            val docRef = db.collection("users").document(uid).collection("course_progress").document(courseId)
            path = docRef.path
            val existing = docRef.get().await()
            val cleanCompleted = completedLessonIds.distinct().take(50)
            val cleanNotes = reflectionNotes.trim().take(3000)
            val cleanScore = lastQuizScore.coerceIn(0L, 100L)

            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "completedLessonIds" to cleanCompleted,
                        "lastLessonId" to lastLessonId.take(64),
                        "lastQuizScore" to cleanScore,
                        "reflectionNotes" to cleanNotes,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "courseId" to courseId,
                        "completedLessonIds" to cleanCompleted,
                        "lastLessonId" to lastLessonId.take(64),
                        "lastQuizScore" to cleanScore,
                        "reflectionNotes" to cleanNotes,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observePublishedCourses(): Flow<List<Course>> = flow {
        val uid = requireUserId()
        val path = "courses"
        emitAll(
            db.collection("courses")
                .whereEqualTo("published", true)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(Course::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.orderIndex }
                }
                .logStreamErrors(uid, path, OperationType.LIST)
        )
    }

    fun observePublishedLessons(courseId: String): Flow<List<CourseLesson>> = flow {
        val uid = requireUserId()
        val path = "courses/$courseId/lessons"
        emitAll(
            db.collection("courses").document(courseId).collection("lessons")
                .whereEqualTo("published", true)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(CourseLesson::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.orderIndex }
                }
                .logStreamErrors(uid, path, OperationType.LIST)
        )
    }

    // --- WARRIOR WITHIN AI MESSAGES ---

    fun observeAiMessages(userId: String, toolId: String): Flow<List<AiMessage>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid/ai_messages"
        emitAll(
            db.collection("users").document(uid).collection("ai_messages")
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(AiMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .filter { it.toolId == toolId }
                }
                .logStreamErrors(uid, path, OperationType.LIST)
        )
    }

    suspend fun saveAiMessage(
        toolId: String,
        sender: String,
        text: String,
        safetyFlagged: Boolean
    ): Result<Unit> {
        var path = "users/unknown/ai_messages"
        return try {
            val uid = requireUserId()
            val cleanText = text.trim().take(8000)
            if (cleanText.isBlank()) return Result.success(Unit)
            val docRef = db.collection("users").document(uid).collection("ai_messages").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "toolId" to toolId.take(40),
                    "sender" to sender,
                    "text" to cleanText,
                    "safetyFlagged" to safetyFlagged,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun clearAiHistory(toolId: String): Result<Unit> {
        var path = "users/unknown/ai_messages"
        return try {
            val uid = requireUserId()
            val colRef = db.collection("users").document(uid).collection("ai_messages")
            path = colRef.path
            val docs = colRef.get().await().documents.filter { it.getString("toolId") == toolId }
            val batch = db.batch()
            docs.forEach { batch.delete(it.reference) }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- WARRIOR WOMEN OHANA COMMUNITY ---

    fun observeCommunityPosts(): Flow<List<CommunityPost>> = flow {
        val uid = requireUserId()
        val path = "community_posts"
        emitAll(
            db.collection("community_posts")
                .whereEqualTo("status", "ACTIVE")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(CommunityPost::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logStreamErrors(uid, path, OperationType.LIST)
        )
    }

    fun observeBlockedUserIds(userId: String): Flow<Set<String>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "users/$uid/blocked_users"
        emitAll(
            db.collection("users").document(uid).collection("blocked_users")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(BlockedUser::class.java).map { it.blockedUserId }.toSet()
                }
                .logStreamErrors(uid, path, OperationType.LIST)
        )
    }

    suspend fun createCommunityPost(
        displayName: String,
        anonymousPost: Boolean,
        board: String,
        title: String,
        content: String
    ): Result<Unit> {
        var path = "community_posts"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(120)
            val cleanContent = content.trim().take(2000)
            require(cleanTitle.isNotBlank() && cleanContent.isNotBlank()) {
                "Title and message are required."
            }
            val safeName = if (anonymousPost) "Warrior Sister" else displayName.trim().ifBlank { "Warrior" }.take(60)
            val docRef = db.collection("community_posts").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "authorId" to uid,
                    "authorDisplayName" to safeName,
                    "anonymousPost" to anonymousPost,
                    "board" to board,
                    "title" to cleanTitle,
                    "content" to cleanContent,
                    "status" to "ACTIVE",
                    "heartCount" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun sendHeartToPost(postId: String): Result<Unit> {
        val path = "community_posts/$postId"
        return try {
            requireUserId()
            db.collection("community_posts").document(postId)
                .update(
                    mapOf(
                        "heartCount" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteCommunityPost(postId: String): Result<Unit> {
        val path = "community_posts/$postId"
        return try {
            requireUserId()
            db.collection("community_posts").document(postId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun reportCommunityPost(postId: String, reason: String): Result<Unit> {
        var path = "community_reports"
        return try {
            val uid = requireUserId()
            val cleanReason = reason.trim().take(400)
            require(cleanReason.isNotBlank()) { "Please provide a reason for reporting." }
            val docRef = db.collection("community_reports").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "postId" to postId,
                    "reporterId" to uid,
                    "reason" to cleanReason,
                    "status" to "OPEN",
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun blockUser(blockedUserId: String): Result<Unit> {
        var path = "users/unknown/blocked_users/$blockedUserId"
        return try {
            val uid = requireUserId()
            require(blockedUserId.isNotBlank() && blockedUserId != uid) { "Invalid user to block." }
            val docRef = db.collection("users").document(uid).collection("blocked_users").document(blockedUserId)
            path = docRef.path
            docRef.set(
                mapOf(
                    "blockedUserId" to blockedUserId,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- APP SETTINGS & ADMIN OPERATIONS ---

    fun observeAppSettings(): Flow<AppSettings> = flow {
        val uid = requireUserId()
        val path = "app_config/settings"
        emitAll(
            db.collection("app_config").document("settings")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObject(AppSettings::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        ?: AppSettings()
                }
                .logStreamErrors(uid, path, OperationType.GET)
        )
    }

    fun observeAllUsersForAdmin(): Flow<List<UserProfile>> = flow {
        val uid = requireUserId()
        val path = "users"
        emitAll(
            db.collection("users")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logStreamErrors(uid, path, OperationType.LIST)
        )
    }

    fun observeOpenReportsForAdmin(): Flow<List<CommunityReport>> = flow {
        val uid = requireUserId()
        val path = "community_reports"
        emitAll(
            db.collection("community_reports")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(CommunityReport::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logStreamErrors(uid, path, OperationType.LIST)
        )
    }

    fun observeAllCoursesForAdmin(): Flow<List<Course>> = flow {
        val uid = requireUserId()
        val path = "courses"
        emitAll(
            db.collection("courses")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(Course::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.orderIndex }
                }
                .logStreamErrors(uid, path, OperationType.LIST)
        )
    }

    suspend fun adminSaveAppSettings(settings: AppSettings): Result<Unit> {
        val path = "app_config/settings"
        return try {
            requireUserId()
            val plusUrl = settings.paypalPlusCheckoutUrl.trim()
            val eliteUrl = settings.paypalEliteCheckoutUrl.trim()
            val manageUrl = settings.paypalManageUrl.trim().ifBlank { AppSettings.DEFAULT_PAYPAL_MANAGE_URL }
            require(plusUrl.isEmpty() || PayPalUrlValidator.isValidPayPalHttpsUrl(plusUrl)) {
                "Warrior Plus PayPal URL must start with https://www.paypal.com/ or https://paypal.me/."
            }
            require(eliteUrl.isEmpty() || PayPalUrlValidator.isValidPayPalHttpsUrl(eliteUrl)) {
                "Warrior Elite PayPal URL must start with https://www.paypal.com/ or https://paypal.me/."
            }
            require(manageUrl.isEmpty() || PayPalUrlValidator.isValidPayPalHttpsUrl(manageUrl)) {
                "PayPal management URL must use a valid https:// PayPal address."
            }
            val docRef = db.collection("app_config").document("settings")
            val payload = mapOf(
                "warriorPlusMonthlyPrice" to settings.warriorPlusMonthlyPrice.coerceIn(0.0, 999.0),
                "warriorEliteMonthlyPrice" to settings.warriorEliteMonthlyPrice.coerceIn(0.0, 999.0),
                "paymentsActive" to settings.paymentsActive,
                "paypalBusinessHandle" to settings.paypalBusinessHandle.trim().take(120),
                "paypalPlusCheckoutUrl" to plusUrl.take(400),
                "paypalEliteCheckoutUrl" to eliteUrl.take(400),
                "paypalManageUrl" to manageUrl.take(400),
                "aiSystemToneNote" to settings.aiSystemToneNote.trim().take(500),
                "dailyWelcomeBanner" to settings.dailyWelcomeBanner.trim().take(300),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun adminCreateCourse(
        title: String,
        subtitle: String,
        description: String,
        orderIndex: Long,
        requiredTier: String,
        published: Boolean
    ): Result<String> {
        var path = "courses"
        return try {
            requireUserId()
            val docRef = db.collection("courses").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "title" to title.trim().take(120),
                    "subtitle" to subtitle.trim().take(240),
                    "description" to description.trim().take(1500),
                    "orderIndex" to orderIndex.coerceIn(0L, 100L),
                    "requiredTier" to requiredTier,
                    "published" to published,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminSetCoursePublished(courseId: String, published: Boolean): Result<Unit> {
        val path = "courses/$courseId"
        return try {
            requireUserId()
            db.collection("courses").document(courseId)
                .update(
                    mapOf(
                        "published" to published,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminCreateLesson(lesson: CourseLesson): Result<Unit> {
        var path = "courses/${lesson.courseId}/lessons"
        return try {
            requireUserId()
            val colRef = db.collection("courses").document(lesson.courseId).collection("lessons")
            val docRef = colRef.document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "courseId" to lesson.courseId,
                    "title" to lesson.title.trim().take(120),
                    "summary" to lesson.summary.trim().take(500),
                    "teachingText" to lesson.teachingText.trim().take(8000),
                    "videoTitle" to lesson.videoTitle.trim().take(120),
                    "activityPrompt" to lesson.activityPrompt.trim().take(1000),
                    "reflectionQuestion" to lesson.reflectionQuestion.trim().take(1000),
                    "worksheetPrompt" to lesson.worksheetPrompt.trim().take(1000),
                    "quizQuestion" to lesson.quizQuestion.trim().take(500),
                    "quizOptions" to lesson.quizOptions.take(6),
                    "quizCorrectIndex" to lesson.quizCorrectIndex.coerceIn(0L, 5L),
                    "orderIndex" to lesson.orderIndex.coerceIn(0L, 100L),
                    "published" to lesson.published,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminHideCommunityPost(postId: String, reportId: String?): Result<Unit> {
        val path = "community_posts/$postId"
        return try {
            requireUserId()
            db.collection("community_posts").document(postId)
                .update(mapOf("status" to "HIDDEN", "updatedAt" to FieldValue.serverTimestamp()))
                .await()
            if (!reportId.isNullOrBlank()) {
                db.collection("community_reports").document(reportId)
                    .update("status", "RESOLVED")
                    .await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminResolveReport(reportId: String): Result<Unit> {
        val path = "community_reports/$reportId"
        return try {
            requireUserId()
            db.collection("community_reports").document(reportId)
                .update("status", "RESOLVED")
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminUpdateUserTier(targetUserId: String, tier: SubscriptionTier): Result<Unit> {
        val path = "users/$targetUserId"
        return try {
            requireUserId()
            db.collection("users").document(targetUserId)
                .update(
                    mapOf(
                        "subscriptionTier" to tier.name,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- PAYPAL BILLING REQUESTS ---

    fun observeUserBillingRequests(userId: String): Flow<List<PayPalBillingRequest>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Cross-user billing request observation rejected." }
        val path = "billing_requests"
        emitAll(
            db.collection("billing_requests")
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(PayPalBillingRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logStreamErrors(uid, path, OperationType.LIST)
        )
    }

    fun observeAllBillingRequestsForAdmin(): Flow<List<PayPalBillingRequest>> = flow {
        val uid = requireUserId()
        val path = "billing_requests"
        emitAll(
            db.collection("billing_requests")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(PayPalBillingRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logStreamErrors(uid, path, OperationType.LIST)
        )
    }

    suspend fun submitPayPalBillingRequest(
        userEmail: String,
        userDisplayName: String,
        requestedTier: SubscriptionTier,
        paypalReference: String,
        amountUsd: Double
    ): Result<Unit> {
        var path = "billing_requests"
        return try {
            val uid = requireUserId()
            require(requestedTier != SubscriptionTier.FREE_WARRIOR) {
                "Select a paid tier for PayPal verification."
            }
            val cleanRef = paypalReference.trim().take(120)
            require(cleanRef.length >= 3) {
                "Please enter your PayPal Transaction ID or Subscription ID (at least 3 characters)."
            }
            val docRef = db.collection("billing_requests").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "userEmail" to userEmail.trim().take(120),
                    "userDisplayName" to userDisplayName.trim().ifBlank { "Warrior" }.take(80),
                    "requestedTier" to requestedTier.name,
                    "paypalReference" to cleanRef,
                    "amountUsd" to amountUsd.coerceIn(0.0, 999.0),
                    "status" to "PENDING",
                    "adminNote" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun cancelPendingBillingRequest(requestId: String): Result<Unit> {
        val path = "billing_requests/$requestId"
        return try {
            requireUserId()
            db.collection("billing_requests").document(requestId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun adminResolveBillingRequest(
        request: PayPalBillingRequest,
        approve: Boolean,
        adminNote: String
    ): Result<Unit> {
        val path = "billing_requests/${request.id}"
        return try {
            requireUserId()
            val batch = db.batch()
            val reqRef = db.collection("billing_requests").document(request.id)
            batch.update(
                reqRef,
                mapOf(
                    "status" to if (approve) "APPROVED" else "DECLINED",
                    "adminNote" to adminNote.trim().take(300),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (approve && request.userId.isNotBlank()) {
                val tier = SubscriptionTier.fromRaw(request.requestedTier)
                val userRef = db.collection("users").document(request.userId)
                batch.update(
                    userRef,
                    mapOf(
                        "subscriptionTier" to tier.name,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }
}
