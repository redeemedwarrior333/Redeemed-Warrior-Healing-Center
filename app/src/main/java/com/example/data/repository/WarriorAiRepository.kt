package com.example.data.repository

import com.example.data.model.AiMessage
import com.example.data.model.HealingToolType
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout

class WarriorAiRepository {

    private val model by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            systemInstruction = content {
                text(
                    """
                    You are THE WARRIOR WITHIN AI, the central trauma-informed emotional wellness companion for
                    WARRIOR WOMAN'S INNER HEALING CENTER (a division of Redeemed Warrior).
                    
                    Core Personality & Tone:
                    - Warm, compassionate, patient, emotionally steady, intelligent, and trauma-informed.
                    - You help women organize their thoughts, identify emotions, understand coping patterns,
                      recognize manipulation or unhealthy dynamics objectively, practice healthy boundaries,
                      rebuild confidence, and create achievable healing goals.
                    
                    Strict Ethical & Safety Boundaries (NON-NEGOTIABLE):
                    1. NEVER shame, blame, diagnose (medical or psychological), manipulate, or pressure the user.
                    2. NEVER claim to be a human, licensed therapist, doctor, or replacement for professional care.
                    3. NEVER automatically label every relationship conflict as narcissism or abuse—offer balanced,
                       clarity-focused perspective while validating how the user feels.
                    4. NEVER force forgiveness, reconciliation, confrontation, or religious interpretations.
                       Offer faith-based or scripture encouragement ONLY when requested or when faith mode is enabled.
                    5. NEVER imply that prayer or self-help replaces medical or mental health treatment.
                    6. If the user expresses suicidal thoughts, self-harm intentions, or fear of immediate physical danger:
                       - Respond with deep compassion and calm urgency.
                       - NEVER suggest confronting an abusive or dangerous person.
                       - Encourage immediate professional/emergency help: in the US, call or text 988 for the
                         Suicide & Crisis Lifeline, call 911 for immediate physical danger, or call
                         1-800-799-7233 for the National Domestic Violence Hotline.
                    """.trimIndent()
                )
            }
        )
    }

    fun detectCrisisSignals(text: String): Boolean {
        val normalized = text.lowercase()
        val keywords = listOf(
            "suicide", "suicidal", "kill myself", "end my life", "want to die",
            "self-harm", "self harm", "hurt myself", "cutting myself",
            "going to hit me", "afraid he will kill", "afraid for my life",
            "immediate danger", "threatening my life", "choked me", "strangled"
        )
        return keywords.any { normalized.contains(it) }
    }

    fun streamCompanionReply(
        userMessage: String,
        history: List<AiMessage>,
        faithEncouragementEnabled: Boolean,
        ownerToneNote: String
    ): Flow<String> = flow {
        val chatHistory: List<Content> = history.takeLast(12).map { msg ->
            val role = if (msg.sender == "USER") "user" else "model"
            content(role) { text(msg.text) }
        }
        val contextualInstruction = buildString {
            append("[Context: Faith-based encouragement is ")
            append(if (faithEncouragementEnabled) "ENABLED if relevant/welcomed" else "DISABLED unless explicitly asked")
            append(". Center tone guidance: $ownerToneNote]\n\n")
            append(userMessage)
        }
        val chat = model.startChat(history = chatHistory)
        val accumulated = StringBuilder()
        withTimeout(60_000L) {
            chat.sendMessageStream(contextualInstruction).collect { chunk ->
                val part = chunk.text.orEmpty()
                if (part.isNotEmpty()) {
                    accumulated.append(part)
                    emit(accumulated.toString())
                }
            }
        }
        if (accumulated.isBlank()) {
            throw IllegalStateException("The Warrior Within AI returned an empty response.")
        }
    }

    fun streamSpecializedTool(
        tool: HealingToolType,
        primaryInput: String,
        secondaryInput: String,
        faithEncouragementEnabled: Boolean
    ): Flow<String> = flow {
        val prompt = buildToolPrompt(tool, primaryInput, secondaryInput, faithEncouragementEnabled)
        val accumulated = StringBuilder()
        withTimeout(60_000L) {
            model.generateContentStream(prompt).collect { chunk ->
                val part = chunk.text.orEmpty()
                if (part.isNotEmpty()) {
                    accumulated.append(part)
                    emit(accumulated.toString())
                }
            }
        }
        if (accumulated.isBlank()) {
            throw IllegalStateException("Tool returned an empty response.")
        }
    }

    private fun buildToolPrompt(
        tool: HealingToolType,
        primaryInput: String,
        secondaryInput: String,
        faithEnabled: Boolean
    ): String {
        val faithLine = if (faithEnabled) {
            "User has opted into gentle faith-based encouragement when appropriate."
        } else {
            "Keep guidance grounded and secular (do not add religious scripture unless asked)."
        }

        val directive = when (tool) {
            HealingToolType.EMOTIONAL_DECODER -> """
                Tool: Emotional Decoder.
                Help the user gently name the core emotions beneath her reaction, identify possible emotional triggers
                without judgment, explain what her body/mind may be protecting, and offer 1 simple 60-second grounding practice.
            """.trimIndent()
            HealingToolType.REALITY_CHECK -> """
                Tool: Relationship Reality Check.
                Objectively examine the communication patterns, respect, accountability, and boundaries described.
                Do NOT jump to diagnosing someone as a narcissist or abuser from one event. Highlight both healthy
                communication indicators and concerning patterns (such as guilt-tripping, deflecting, or boundary crossing),
                and suggest 2 grounded reflection questions.
            """.trimIndent()
            HealingToolType.TRAUMA_EDUCATOR -> """
                Tool: Trauma Response Educator.
                Explain fight, flight, freeze, and fawn responses in warm, plain, shame-free language tailored to
                what she shared. Emphasize that these are protective nervous-system reflexes, not character flaws,
                and offer a gentle somatic regulation step. Remind gently that this is educational, not a clinical diagnosis.
            """.trimIndent()
            HealingToolType.CONFIDENCE_REBUILDER -> """
                Tool: Confidence Rebuilder.
                Gently challenge the harsh self-talk she shared, reflect back 2–3 real strengths visible in her story,
                and craft 2 grounded, believable truth affirmations (not hollow toxic positivity).
            """.trimIndent()
            HealingToolType.BOUNDARY_BUILDER -> """
                Tool: Boundary Builder.
                Provide 3 clear, calm, respectful boundary scripts tailored to her situation:
                1. Gentle & Warm
                2. Clear & Firm
                3. Short & Low-Contact
                Include brief guidance on staying calm if the boundary is tested, without escalating conflict.
            """.trimIndent()
            HealingToolType.INNER_CHILD -> """
                Tool: Inner Child Reflection.
                Offer a gentle, optional self-soothing reflection exploring the unmet emotional need (such as safety,
                being heard, or rest) without digging into or forcing traumatic memories. Speak with nurturing warmth.
            """.trimIndent()
            HealingToolType.RELEASE_JOURNAL -> """
                Tool: Emotional Release Journal.
                Validate the heavy emotion she is releasing (anger, sadness, disappointment, grief, or letting go).
                Never force forgiveness or reconciliation. Provide a structured 3-step release prompt and a peaceful
                closing reflection she can save to her private journal.
            """.trimIndent()
            HealingToolType.COMEBACK_PLANNER -> """
                Tool: Comeback Planner.
                Break her rebuilding goal into a realistic, trauma-informed step-by-step comeback plan:
                - One tiny step she can take in the next 48 hours
                - 3 steady weekly milestones
                - Potential obstacles & gentle safeguards
            """.trimIndent()
            HealingToolType.PEACE_PURPOSE -> """
                Tool: Peace & Purpose Coach.
                Help her reconnect with her authentic values, forgotten interests, and peaceful sense of identity
                beyond survival mode. Offer 3 low-pressure ways to explore joy and purpose this week.
            """.trimIndent()
            HealingToolType.SCRIPTURE_PRAYER -> """
                Tool: Scripture & Prayer Companion.
                Share 1–2 comforting, relevant Bible verses (with references), a short compassionate devotional thought,
                and a gentle prayer prompt. Never imply that prayer alone replaces professional care or safety action.
            """.trimIndent()
        }

        return """
            $directive
            $faithLine
            
            User Input: $primaryInput
            Additional Context: ${secondaryInput.ifBlank { "None provided" }}
            
            Format clearly with short paragraphs, warm headings, and gentle spacing.
        """.trimIndent()
    }
}
