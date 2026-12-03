package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class SubscriptionTier(
    val label: String,
    val tagline: String,
    val benefits: List<String>
) {
    FREE_WARRIOR(
        label = "Free Warrior",
        tagline = "Your open sanctuary starting place",
        benefits = listOf(
            "Introductory healing academy lessons",
            "Daily affirmations & healing messages",
            "Basic private healing journal",
            "Introductory Warrior Within AI guidance",
            "Optional Warrior Women Ohana community"
        )
    ),
    WARRIOR_PLUS(
        label = "Warrior Plus",
        tagline = "Deepen your healing & boundary practice",
        benefits = listOf(
            "Full 4-course Healing Academy & worksheets",
            "Expanded Warrior Within AI companion access",
            "Complete private journaling & trigger tracking",
            "Personalized healing pathway recommendations"
        )
    ),
    WARRIOR_ELITE(
        label = "Warrior Elite",
        tagline = "Complete restoration & executive growth",
        benefits = listOf(
            "All courses, quizzes & downloadable workbooks",
            "All 10 specialized AI healing tools unlocked",
            "Advanced personal development programs",
            "Exclusive workshops & premium resources"
        )
    );

    companion object {
        fun fromRaw(raw: String?): SubscriptionTier =
            entries.firstOrNull { it.name == raw } ?: FREE_WARRIOR
    }
}

enum class JournalCategory(val displayName: String) {
    CHECK_IN("Emotional Check-In"),
    GRATITUDE("Gratitude"),
    PRAYER("Prayer Journal"),
    REFLECTION("Reflection"),
    TRIGGER("Trigger Tracker"),
    BOUNDARY("Boundary Progress"),
    AFFIRMATION("Affirmation"),
    MILESTONE("Healing Milestone");

    companion object {
        fun fromRaw(raw: String?): JournalCategory =
            entries.firstOrNull { it.name == raw } ?: CHECK_IN
    }
}

enum class OhanaBoard(val displayName: String, val subtitle: String) {
    ENCOURAGEMENT("Encouragement", "Speak life & strength to another sister"),
    PRAYER("Prayer Requests", "Hold each other up in quiet grace"),
    STORIES("Inspirational Stories", "Testimonies of rising after the hurt"),
    MILESTONES("Milestones", "Celebrate every boundary and brave step"),
    DISCUSSION("Circle Discussion", "Moderated, supportive healing conversations");

    companion object {
        fun fromRaw(raw: String?): OhanaBoard =
            entries.firstOrNull { it.name == raw } ?: ENCOURAGEMENT
    }
}

enum class HealingToolType(
    val code: String,
    val title: String,
    val subtitle: String,
    val primaryInputLabel: String,
    val primaryInputHint: String,
    val secondaryInputLabel: String? = null,
    val secondaryInputHint: String? = null
) {
    EMOTIONAL_DECODER(
        code = "A",
        title = "Emotional Decoder",
        subtitle = "Name what you feel and gently uncover emotional triggers",
        primaryInputLabel = "What happened or what are you noticing inside?",
        primaryInputHint = "Describe the moment, your thoughts, or where you feel tension in your body...",
        secondaryInputLabel = "Intensity or body sensations (optional)",
        secondaryInputHint = "e.g., tight chest, overwhelmed, numb, 7/10"
    ),
    REALITY_CHECK(
        code = "B",
        title = "Relationship Reality Check",
        subtitle = "Examine patterns, respect & boundaries with clarity",
        primaryInputLabel = "Describe the interaction or pattern",
        primaryInputHint = "Share what was said or done and how it left you feeling...",
        secondaryInputLabel = "Your core question or concern (optional)",
        secondaryInputHint = "e.g., Is this a boundary issue, a misunderstanding, or a control pattern?"
    ),
    TRAUMA_EDUCATOR(
        code = "C",
        title = "Trauma Response Educator",
        subtitle = "Understand fight, flight, freeze & fawn without shame",
        primaryInputLabel = "Which response or reaction would you like to explore?",
        primaryInputHint = "e.g., I shut down when someone raises their voice, or I people-please when stressed...",
        secondaryInputLabel = "Response focus (Fight / Flight / Freeze / Fawn)",
        secondaryInputHint = "e.g., Fawn / People-pleasing"
    ),
    CONFIDENCE_REBUILDER(
        code = "D",
        title = "Confidence Rebuilder",
        subtitle = "Challenge harsh self-talk and reconnect with your strengths",
        primaryInputLabel = "What harsh thought or self-doubt is loudest today?",
        primaryInputHint = "Share the inner critic message you want to reframe...",
        secondaryInputLabel = "One thing you survived or handled well (optional)",
        secondaryInputHint = "Even the smallest win counts"
    ),
    BOUNDARY_BUILDER(
        code = "E",
        title = "Boundary Builder",
        subtitle = "Create clear, respectful boundaries & practice what to say",
        primaryInputLabel = "What boundary do you need to set?",
        primaryInputHint = "Describe the situation, who is involved, and what feels unsafe or draining...",
        secondaryInputLabel = "Preferred tone",
        secondaryInputHint = "Gentle & warm, Calm & firm, or Short & low-contact"
    ),
    INNER_CHILD(
        code = "F",
        title = "Inner Child Reflection",
        subtitle = "Gently explore unmet emotional needs at your own pace",
        primaryInputLabel = "What emotional need feels tender right now?",
        primaryInputHint = "e.g., needing reassurance, safety, being heard, or permission to rest..."
    ),
    RELEASE_JOURNAL(
        code = "G",
        title = "Emotional Release Journal",
        subtitle = "Guided release for anger, grief, disappointment, or forgiveness",
        primaryInputLabel = "What heavy emotion are you ready to release today?",
        primaryInputHint = "Write freely—there is no judgment here...",
        secondaryInputLabel = "Emotion focus",
        secondaryInputHint = "Anger, Sadness, Disappointment, Grief, or Letting Go"
    ),
    COMEBACK_PLANNER(
        code = "H",
        title = "Comeback Planner",
        subtitle = "Build practical steps for independence & rebuilding your life",
        primaryInputLabel = "What area of life are you rebuilding right now?",
        primaryInputHint = "e.g., daily routines, finances, career confidence, living space, support system...",
        secondaryInputLabel = "Timeframe",
        secondaryInputHint = "e.g., This week, Next 30 days, Next 90 days"
    ),
    PEACE_PURPOSE(
        code = "I",
        title = "Peace & Purpose Coach",
        subtitle = "Rediscover your values, passions & authentic identity",
        primaryInputLabel = "What brings you a spark of peace, curiosity, or purpose?",
        primaryInputHint = "Share interests you used to love or the woman you are becoming..."
    ),
    SCRIPTURE_PRAYER(
        code = "J",
        title = "Scripture & Prayer Companion",
        subtitle = "Optional Bible verses, devotionals & comforting prayer prompts",
        primaryInputLabel = "What would you like spiritual encouragement for today?",
        primaryInputHint = "Share what is on your heart for a grounding scripture and prayer prompt..."
    )
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Warrior",
    val email: String = "",
    val focusAreas: List<String> = emptyList(),
    val personalGoal: String = "",
    val faithContentEnabled: Boolean = true,
    val aiMemoryConsent: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val onboardingCompleted: Boolean = false,
    val subscriptionTier: String = SubscriptionTier.FREE_WARRIOR.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class JournalEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val category: String = JournalCategory.CHECK_IN.name,
    val title: String = "",
    val content: String = "",
    val mood: String = "Grounded",
    val moodIntensity: Long = 3L,
    val gratitudeNote: String? = null,
    val triggerNote: String? = null,
    val boundaryNote: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CourseProgress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val courseId: String = "",
    val completedLessonIds: List<String> = emptyList(),
    val lastLessonId: String = "",
    val lastQuizScore: Long = 0L,
    val reflectionNotes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AiMessage(
    @DocumentId val id: String = "",
    val userId: String = "",
    val toolId: String = "COMPANION",
    val sender: String = "USER",
    val text: String = "",
    val safetyFlagged: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Course(
    @DocumentId val id: String = "",
    val title: String = "",
    val subtitle: String = "",
    val description: String = "",
    val orderIndex: Long = 0L,
    val requiredTier: String = SubscriptionTier.FREE_WARRIOR.name,
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CourseLesson(
    @DocumentId val id: String = "",
    val courseId: String = "",
    val title: String = "",
    val summary: String = "",
    val teachingText: String = "",
    val videoTitle: String = "",
    val activityPrompt: String = "",
    val reflectionQuestion: String = "",
    val worksheetPrompt: String = "",
    val quizQuestion: String = "",
    val quizOptions: List<String> = emptyList(),
    val quizCorrectIndex: Long = 0L,
    val orderIndex: Long = 0L,
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CommunityPost(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorDisplayName: String = "Warrior Sister",
    val anonymousPost: Boolean = false,
    val board: String = OhanaBoard.ENCOURAGEMENT.name,
    val title: String = "",
    val content: String = "",
    val status: String = "ACTIVE",
    val heartCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CommunityReport(
    @DocumentId val id: String = "",
    val postId: String = "",
    val reporterId: String = "",
    val reason: String = "",
    val status: String = "OPEN",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AppSettings(
    @DocumentId val id: String = "settings",
    val warriorPlusMonthlyPrice: Double = 19.99,
    val warriorEliteMonthlyPrice: Double = 49.99,
    val paymentsActive: Boolean = false,
    val paypalBusinessHandle: String = "",
    val paypalPlusCheckoutUrl: String = "",
    val paypalEliteCheckoutUrl: String = "",
    val paypalManageUrl: String = DEFAULT_PAYPAL_MANAGE_URL,
    val aiSystemToneNote: String = "Warm, compassionate, trauma-informed, patient, and empowering.",
    val dailyWelcomeBanner: String = "You are allowed to heal at your own pace.",
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    companion object {
        const val DEFAULT_PAYPAL_MANAGE_URL = "https://www.paypal.com/myaccount/autopay/"
    }
}

@Keep
@IgnoreExtraProperties
data class PayPalBillingRequest(
    @DocumentId val id: String = "",
    val userId: String = "",
    val userEmail: String = "",
    val userDisplayName: String = "",
    val requestedTier: String = SubscriptionTier.WARRIOR_PLUS.name,
    val paypalReference: String = "",
    val amountUsd: Double = 0.0,
    val status: String = "PENDING",
    val adminNote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

object PayPalUrlValidator {
    private val allowedPrefixes = listOf(
        "https://www.paypal.com/",
        "https://paypal.com/",
        "https://www.paypal.me/",
        "https://paypal.me/",
        "https://www.sandbox.paypal.com/",
        "https://sandbox.paypal.com/"
    )

    fun isValidPayPalHttpsUrl(raw: String): Boolean {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return false
        val lower = trimmed.lowercase()
        return allowedPrefixes.any { lower.startsWith(it) } && trimmed.length <= 400
    }
}

@Keep
@IgnoreExtraProperties
data class BlockedUser(
    @DocumentId val id: String = "",
    val blockedUserId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)
