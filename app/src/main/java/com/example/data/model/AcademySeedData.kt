package com.example.data.model

data class DailySanctuaryInspiration(
    val healingMessage: String,
    val affirmation: String,
    val bibleVerse: String,
    val bibleReference: String,
    val reflectionPrompt: String
)

object AcademySeedData {

    val focusAreaOptions = listOf(
        "Emotional healing",
        "Confidence",
        "Relationships",
        "Boundaries",
        "Identity",
        "Faith",
        "Personal independence",
        "Self-discovery"
    )

    val moodOptions = listOf(
        "Peaceful",
        "Hopeful",
        "Tender",
        "Overwhelmed",
        "Grieving",
        "Brave",
        "Reflective",
        "Uncertain"
    )

    val dailyInspirations = listOf(
        DailySanctuaryInspiration(
            healingMessage = "Your nervous system worked hard to protect you. Today, you don't have to fight for worth—you already carry it.",
            affirmation = "I am allowed to heal at my own pace, protect my peace, and rediscover who I was always meant to be.",
            bibleVerse = "He heals the brokenhearted and binds up their wounds.",
            bibleReference = "Psalm 147:3",
            reflectionPrompt = "Where can I offer myself gentleness instead of pressure today?"
        ),
        DailySanctuaryInspiration(
            healingMessage = "Setting a boundary is not cruelty; it is the doorway to honest connection and inner safety.",
            affirmation = "My voice matters, my 'no' is valid, and my peace is worth protecting.",
            bibleVerse = "Above all else, guard your heart, for everything you do flows from it.",
            bibleReference = "Proverbs 4:23",
            reflectionPrompt = "What is one small boundary that would honor my energy today?"
        ),
        DailySanctuaryInspiration(
            healingMessage = "What broke your heart does not get to define your future. You are still here, learning, rising, and reclaiming your story.",
            affirmation = "I release shame that was never mine to carry and step forward in quiet strength.",
            bibleVerse = "She is clothed with strength and dignity; she can laugh at the days to come.",
            bibleReference = "Proverbs 31:25",
            reflectionPrompt = "What strength did I discover in myself through a difficult season?"
        )
    )

    fun defaultCourses(): List<Course> = listOf(
        Course(
            id = "course_1",
            title = "Course 1: Healing After the Hurt",
            subtitle = "Emotional wounds, trauma responses, safety & boundaries",
            description = "Understand why painful experiences affect you so deeply, decode manipulation and trauma responses (fight, flight, freeze, fawn), understand PTSD/CPTSD, and rebuild emotional safety without self-blame.",
            orderIndex = 1L,
            requiredTier = SubscriptionTier.FREE_WARRIOR.name,
            published = true
        ),
        Course(
            id = "course_2",
            title = "Course 2: Reclaiming the Woman Within",
            subtitle = "Confidence, breaking negative self-talk & self-trust",
            description = "Reconnect with the woman underneath the survival mode. Break negative self-talk, release unearned shame, rebuild self-trust, and create a new vision for your life.",
            orderIndex = 2L,
            requiredTier = SubscriptionTier.FREE_WARRIOR.name,
            published = true
        ),
        Course(
            id = "course_3",
            title = "Course 3: Breaking Unhealthy Cycles",
            subtitle = "Patterns, manipulation awareness & healthy communication",
            description = "Recognize repeating relationship patterns, understand unhealthy dynamics and manipulation clearly, practice firm boundaries, and make informed, grounded decisions.",
            orderIndex = 3L,
            requiredTier = SubscriptionTier.WARRIOR_PLUS.name,
            published = true
        ),
        Course(
            id = "course_4",
            title = "Course 4: Becoming the Woman You Were Called to Be",
            subtitle = "Purpose, emotional strength, independence & future",
            description = "Step into lasting emotional strength, personal independence, self-respect, faith and purpose alignment, and build a healthier, joyful future.",
            orderIndex = 4L,
            requiredTier = SubscriptionTier.WARRIOR_ELITE.name,
            published = true
        )
    )

    fun defaultLessonsForCourse(courseId: String): List<CourseLesson> = when (courseId) {
        "course_1" -> listOf(
            lesson(
                id = "c1_l1", courseId = courseId, order = 1,
                title = "Understanding Emotional Wounds",
                videoTitle = "Video Study: Why Invisible Wounds Still Hurt",
                summary = "Acknowledge emotional pain as real and valid without minimizing your experience.",
                teaching = "Emotional wounds—betrayal, abandonment, chronic criticism, or broken trust—leave real imprints on how we view safety and love. Healing begins when you stop minimizing your hurt with 'it wasn't that bad' and start honoring what your heart actually carried.",
                activity = "Place a hand over your heart, take three slow breaths, and name one emotional wound you have been minimizing.",
                reflection = "If a dear friend experienced what I went through, how gently would I speak to her?",
                worksheet = "Worksheet 1.1: Map the top 3 moments that shaped how you protect yourself today, and write one compassionate truth next to each.",
                quizQ = "What is the healthiest first step in healing emotional wounds?",
                quizOpts = listOf(
                    "Pretending it didn't hurt so you look strong",
                    "Honoring and naming your pain without self-judgment",
                    "Blaming yourself for not noticing sooner"
                ),
                correct = 1
            ),
            lesson(
                id = "c1_l2", courseId = courseId, order = 2,
                title = "Why Painful Experiences Affect Us",
                videoTitle = "Video Study: How Memory & the Brain Store Hurt",
                summary = "Learn why past hurt can feel present long after a season has ended.",
                teaching = "When an experience overwhelms our sense of safety, the brain stores sensory fragments—tone of voice, silence, tension—as warning signals. Reacting strongly today doesn't mean you are weak or 'too sensitive'; it means your nervous system remembers.",
                activity = "Notice one trigger from this past week and remind yourself out loud: 'This is a memory echo, and I am safe right now.'",
                reflection = "What situations make my body feel tense before my mind even knows why?",
                worksheet = "Worksheet 1.2: Trigger-to-Safety Anchor — List 2 everyday triggers and pair each with a grounding physical cue.",
                quizQ = "Why do past experiences still trigger strong reactions today?",
                quizOpts = listOf(
                    "Because you are weak and haven't moved on",
                    "Because your brain and nervous system stored protective warning signals",
                    "Because you are imagining things"
                ),
                correct = 1
            ),
            lesson(
                id = "c1_l3", courseId = courseId, order = 3,
                title = "Emotional Warfare & Mental Exhaustion",
                videoTitle = "Video Study: Guarding Your Mind & Peace",
                summary = "Understand the heavy toll of chronic guilt, confusion, and walking on eggshells.",
                teaching = "Living in constant emotional vigilance—monitoring someone else's mood, second-guessing your reality, or fighting silent battles inside your thoughts—exhausts your spirit. Recognizing that you've been carrying a heavy invisible load helps you lay down self-criticism and prioritize rest.",
                activity = "Take a 5-minute 'peace audit': write down every worry draining your energy today and circle only what is actually yours to carry.",
                reflection = "Where have I been fighting battles in my mind that belong to someone else's choices?",
                worksheet = "Worksheet 1.3: My Energy Inventory — Separate 'My Responsibility' from 'Not Mine to Carry.'",
                quizQ = "What helps relieve chronic emotional exhaustion?",
                quizOpts = listOf(
                    "Trying harder to please everyone around you",
                    "Separating what is your responsibility from what belongs to others",
                    "Ignoring your tiredness completely"
                ),
                correct = 1
            ),
            lesson(
                id = "c1_l4", courseId = courseId, order = 4,
                title = "Recognizing Manipulation & Control",
                videoTitle = "Video Study: Clarity Without Labels",
                summary = "Spot guilt-tripping, gaslighting, silent treatment, and shifting goalposts clearly.",
                teaching = "Manipulation doesn't always look loud. Sometimes it looks like guilt-tripping, twisting your words until you apologize for their behavior, love-bombing followed by cold withdrawal, or isolating you from trusted support. Not every conflict is abuse—healthy conflict stays respectful and accountable, while control relies on confusion and fear.",
                activity = "Write down one confusing interaction and ask: 'Did I leave feeling heard and respected, or confused and afraid of displeasing them?'",
                reflection = "When have I doubted my own memory or intuition to keep the peace?",
                worksheet = "Worksheet 1.4: Clarity Checklist — Compare Respectful Conflict vs. Controlling Tactics in your own words.",
                quizQ = "What distinguishes healthy conflict from manipulation?",
                quizOpts = listOf(
                    "Healthy conflict involves mutual respect and accountability rather than guilt or confusion",
                    "Healthy conflict means one person always gives in",
                    "Every disagreement automatically means someone is a narcissist"
                ),
                correct = 0
            ),
            lesson(
                id = "c1_l5", courseId = courseId, order = 5,
                title = "Understanding Trauma Responses",
                videoTitle = "Video Study: Your Nervous System Is Not Your Enemy",
                summary = "Reframe survival reactions as adaptive intelligence rather than character flaws.",
                teaching = "A trauma response is an automatic nervous-system survival reflex—not a personality defect. Your body learned how to survive threat, rejection, or chaos. Once you understand your patterns with compassion, you can gently teach your body that the storm has passed.",
                activity = "Practice 4-7-8 breathing for two cycles whenever you notice your shoulders tightening.",
                reflection = "Which survival habit once protected me, even if it feels tiring now?",
                worksheet = "Worksheet 1.5: Thank & Release — Acknowledge one survival pattern and write how you want to respond instead.",
                quizQ = "How should we view automatic trauma responses?",
                quizOpts = listOf(
                    "As permanent flaws in our personality",
                    "As learned survival reflexes that can be gently rewired with safety",
                    "As proof that we can never trust ourselves"
                ),
                correct = 1
            ),
            lesson(
                id = "c1_l6", courseId = courseId, order = 6,
                title = "Fight, Flight, Freeze, and Fawn",
                videoTitle = "Video Study: Decoding the 4 Survival Modes",
                summary = "Identify your primary survival responses in plain, compassionate language.",
                teaching = "• Fight: pushing back, anger, or hyper-control to ward off danger.\n• Flight: staying busy, overworking, or escaping intimacy to avoid hurt.\n• Freeze: shutting down, brain fog, or feeling unable to move or speak.\n• Fawn: over-apologizing, people-pleasing, and abandoning your needs to keep someone calm.",
                activity = "Check which of the 4 F's shows up most when you feel criticized or overwhelmed.",
                reflection = "When I feel unsafe, do I usually defend, stay busy, shut down, or appease?",
                worksheet = "Worksheet 1.6: My 4-F Profile — Identify your primary response and one calming step for that mode.",
                quizQ = "What does the 'Fawn' trauma response look like?",
                quizOpts = listOf(
                    "Becoming overly busy with work projects",
                    "Freezing and unable to speak",
                    "People-pleasing and abandoning your own needs to keep others calm"
                ),
                correct = 2
            ),
            lesson(
                id = "c1_l7", courseId = courseId, order = 7,
                title = "Understanding PTSD & CPTSD",
                videoTitle = "Video Study: Single-Event vs. Chronic Relational Trauma",
                summary = "Educational overview of PTSD and Complex PTSD and when to seek care.",
                teaching = "PTSD often follows a distinct frightening or life-threatening event. Complex PTSD (CPTSD) can develop after prolonged, repeated emotional harm, neglect, or control where escape felt difficult—affecting self-worth, trust, and emotional regulation. Note: This educational overview is not a medical diagnosis; licensed trauma-informed therapists can provide formal evaluation and specialized care like EMDR or somatic therapy.",
                activity = "Bookmark a trusted local or telehealth professional directory if you feel ready for deeper trauma support.",
                reflection = "What kind of supportive care would help me feel most held in this season?",
                worksheet = "Worksheet 1.7: My Support Ecosystem — List 3 safe people, habits, or professional resources.",
                quizQ = "What is a key difference between PTSD and CPTSD in educational literature?",
                quizOpts = listOf(
                    "CPTSD often stems from prolonged, repeated relational harm rather than a single event",
                    "CPTSD means you can diagnose yourself without professional care",
                    "PTSD only affects soldiers"
                ),
                correct = 0
            ),
            lesson(
                id = "c1_l8", courseId = courseId, order = 8,
                title = "Rebuilding Emotional Safety",
                videoTitle = "Video Study: Creating a Sanctuary Inside Yourself",
                summary = "Build predictable rhythms, soothing environments, and internal trust.",
                teaching = "Emotional safety means knowing you will not abandon, berate, or force yourself into unsafe spaces. You rebuild it daily through small promises kept to yourself, peaceful environments, calm self-talk, and choosing relationships where your 'no' is respected.",
                activity = "Create a 10-minute evening wind-down ritual free from stressful messages or social comparisons.",
                reflection = "What makes a space or conversation feel genuinely emotionally safe to me?",
                worksheet = "Worksheet 1.8: My Emotional Safety Blueprint — Define 3 non-negotiables for your daily peace.",
                quizQ = "How is emotional safety rebuilt day by day?",
                quizOpts = listOf(
                    "By keeping small promises to yourself and honoring your limits",
                    "By waiting for everyone else to change first",
                    "By avoiding every human relationship forever"
                ),
                correct = 0
            ),
            lesson(
                id = "c1_l9", courseId = courseId, order = 9,
                title = "Relearning Self-Worth",
                videoTitle = "Video Study: Worth Is Inherent, Not Earned",
                summary = "Separate your inherent value from past rejection or mistreatment.",
                teaching = "When someone mistreats or abandons you, it reflects their capacity, not your worth. A diamond dropped in dust does not lose its value. You do not have to over-give, shrink, or prove yourself to deserve basic kindness and respect.",
                activity = "Write three true qualities about your heart that have nothing to do with productivity or appearance.",
                reflection = "Whose voice taught me to doubt my worth, and what truth replaces it today?",
                worksheet = "Worksheet 1.9: Worth Reclamation Ledger — Replace 3 painful lies with grounded truths.",
                quizQ = "What determines your true worth?",
                quizOpts = listOf(
                    "How much others approve of you",
                    "Your inherent dignity and humanity, regardless of how others treated you",
                    "Never making mistakes"
                ),
                correct = 1
            ),
            lesson(
                id = "c1_l10", courseId = courseId, order = 10,
                title = "Healthy Boundaries",
                videoTitle = "Video Study: Clear, Kind, Unapologetic Limits",
                summary = "Learn what boundaries actually are—and how to communicate them calmly.",
                teaching = "A boundary is not about controlling someone else; it is deciding what you will do to protect your peace and well-being. Healthy boundaries are clear, calm, and consistent: 'I'm not available for conversations that include yelling. I will step away and talk when things are calm.'",
                activity = "Open the Boundary Builder AI tool and practice one boundary script out loud.",
                reflection = "Where am I saying 'yes' out of guilt when my spirit is saying 'no'?",
                worksheet = "Worksheet 1.10: Three Boundary Scripts for Work, Family, and Relationships.",
                quizQ = "What is the purpose of a healthy boundary?",
                quizOpts = listOf(
                    "To punish or control the other person",
                    "To clarify what you will and will not accept to protect your well-being",
                    "To build an impenetrable wall so nobody ever knows you"
                ),
                correct = 1
            ),
            lesson(
                id = "c1_l11", courseId = courseId, order = 11,
                title = "Rediscovering Your Identity",
                videoTitle = "Video Study: Who Are You Beyond Survival?",
                summary = "Reconnect with your voice, preferences, creativity, and joy.",
                teaching = "After prolonged hurt or unhealthy relationships, women often realize they don't even know what foods, music, hobbies, or dreams they genuinely enjoy anymore. Rediscovering yourself is a gentle adventure of curiosity—trying small things just because they delight you.",
                activity = "Choose one simple thing this week purely because *you* enjoy it.",
                reflection = "What did I love doing before life got heavy?",
                worksheet = "Worksheet 1.11: My Joy & Curiosity List — 10 small things I want to explore again.",
                quizQ = "Why can identity feel blurry after painful relationships?",
                quizOpts = listOf(
                    "Because survival mode prioritized keeping the peace over expressing your own preferences",
                    "Because you lost your personality permanently",
                    "Because curiosity isn't allowed as an adult"
                ),
                correct = 0
            ),
            lesson(
                id = "c1_l12", courseId = courseId, order = 12,
                title = "Moving Forward Without Blaming Yourself",
                videoTitle = "Video Study: Grace for the Woman Who Survived",
                summary = "Lay down hindsight guilt and honor the woman who got you here.",
                teaching = "Looking back, it's easy to ask 'Why didn't I leave sooner?' or 'Why did I believe them?' Remember: you made decisions with the hope, love, and information you had at the time. You were loving in good faith. Moving forward begins with forgiving yourself for what you didn't know then.",
                activity = "Write a 3-sentence thank-you note to your past self for surviving until today.",
                reflection = "What would change if I stopped blaming myself for someone else's dishonesty or harm?",
                worksheet = "Worksheet 1.12: Letter of Release & Graduation Commitment.",
                quizQ = "How should you look back at your past choices while healing?",
                quizOpts = listOf(
                    "With self-compassion, recognizing you acted with the hope and information you had then",
                    "With harsh criticism so you never trust anyone again",
                    "By pretending the past never happened"
                ),
                correct = 0
            )
        )
        "course_2" -> listOf(
            lesson(
                id = "c2_l1", courseId = courseId, order = 1,
                title = "Rediscovering Yourself",
                videoTitle = "Video Study: Meeting Yourself Again",
                summary = "Gently peel back survival roles to reconnect with your authentic self.",
                teaching = "You are more than what happened to you and more than the roles you played to stay safe. Reclaiming the woman within starts with listening to your own preferences, values, and quiet intuition.",
                activity = "List 5 words that describe who you truly are at your core.",
                reflection = "Who am I when nobody is expecting me to perform or shrink?",
                worksheet = "Worksheet 2.1: Core Values & Personal Identity Map.",
                quizQ = "Where does rediscovering yourself begin?",
                quizOpts = listOf("Listening to your own values, preferences, and intuition", "Waiting for someone to tell you who to be", "Copying others"),
                correct = 0
            ),
            lesson(
                id = "c2_l2", courseId = courseId, order = 2,
                title = "Building Quiet, Steady Confidence",
                videoTitle = "Video Study: Confidence Through Self-Respect",
                summary = "Develop grounded confidence rooted in dignity rather than perfection.",
                teaching = "True confidence isn't loud arrogance—it is the quiet certainty that you will treat yourself with dignity whether someone claps or not. Every time you honor your needs and speak honestly, your confidence grows.",
                activity = "Keep one small promise to yourself today and celebrate completing it.",
                reflection = "What is one area where I already show quiet strength?",
                worksheet = "Worksheet 2.2: My Evidence of Strength Tracker.",
                quizQ = "What builds lasting confidence?",
                quizOpts = listOf("Perfectionism", "Keeping small promises to yourself and practicing self-respect", "Never feeling nervous"),
                correct = 1
            ),
            lesson(
                id = "c2_l3", courseId = courseId, order = 3,
                title = "Breaking Negative Self-Talk",
                videoTitle = "Video Study: Silencing the Inner Critic",
                summary = "Spot internalized criticism and replace it with compassionate truth.",
                teaching = "Often our harshest inner voice is an echo of someone who wounded us. When you catch thoughts like 'I'm too much' or 'I always ruin things,' pause and ask: 'Whose voice is this—and is it actually true?'",
                activity = "Use the Confidence Rebuilder AI tool on one recurring self-critical thought.",
                reflection = "What inner critic phrase am I retiring this week?",
                worksheet = "Worksheet 2.3: Thought Reframe Table (Inner Critic vs. Compassionate Truth).",
                quizQ = "What is a helpful question when negative self-talk appears?",
                quizOpts = listOf("Whose voice is this, and is it grounded in truth?", "Why am I so flawed?", "How can I hide faster?"),
                correct = 0
            ),
            lesson(
                id = "c2_l4", courseId = courseId, order = 4,
                title = "Releasing Shame",
                videoTitle = "Video Study: Guilt vs. Shame",
                summary = "Separate healthy accountability from toxic shame that attacks your identity.",
                teaching = "Guilt says 'I made a mistake.' Shame says 'I am a mistake.' Many hurt women carry shame that belongs to people who mistreated them. Letting go of shame restores your dignity.",
                activity = "Write down one source of shame and tear or delete the lie after naming the truth.",
                reflection = "Where have I confused someone else's mistreatment with my own defect?",
                worksheet = "Worksheet 2.4: Returning Shame to Its Rightful Owner.",
                quizQ = "What is the difference between guilt and shame?",
                quizOpts = listOf(
                    "Guilt addresses an action; shame attacks your whole identity",
                    "They are identical",
                    "Shame is always helpful"
                ),
                correct = 0
            ),
            lesson(
                id = "c2_l5", courseId = courseId, order = 5,
                title = "Learning to Trust Yourself",
                videoTitle = "Video Study: Restoring Your Inner Compass",
                summary = "Rebuild intuition and decision-making confidence after self-doubt.",
                teaching = "Gaslighting and chronic criticism teach us to ignore our gut. You restore self-trust by making low-stakes choices independently, honoring red and green flags, and validating your own observations.",
                activity = "Make one personal decision today without asking for five external opinions first.",
                reflection = "When did my intuition warn me clearly, and how can I honor it now?",
                worksheet = "Worksheet 2.5: Self-Trust Decision Journal.",
                quizQ = "How do we rebuild self-trust?",
                quizOpts = listOf(
                    "By making small independent choices and honoring our observations",
                    "By outsourcing every choice to others",
                    "By demanding absolute certainty before acting"
                ),
                correct = 0
            ),
            lesson(
                id = "c2_l6", courseId = courseId, order = 6,
                title = "Creating a New Vision for Life",
                videoTitle = "Video Study: Designing Your Next Chapter",
                summary = "Step forward with hopeful, realistic goals for peace and joy.",
                teaching = "Healing isn't just surviving the past—it's crafting a future you look forward to waking up inside. Vision doesn't require rushing; it simply gives your heart a peaceful north star.",
                activity = "Sketch your 90-day peaceful sanctuary vision in the Comeback Planner.",
                reflection = "What does a peaceful, joyful Tuesday look like for me one year from now?",
                worksheet = "Worksheet 2.6: My New Chapter Vision Statement.",
                quizQ = "Why is creating a personal vision helpful in healing?",
                quizOpts = listOf(
                    "It gives your heart direction, hope, and agency beyond survival",
                    "It forces you to forget everything instantly",
                    "It requires having everything figured out today"
                ),
                correct = 0
            )
        )
        "course_3" -> listOf(
            lesson(
                id = "c3_l1", courseId = courseId, order = 1,
                title = "Recognizing Repeating Patterns",
                videoTitle = "Video Study: Why Familiar Doesn't Mean Healthy",
                summary = "Notice recurring relationship dynamics without shaming yourself.",
                teaching = "Our nervous system often mistakes 'familiar' for 'safe.' Recognizing a pattern—like over-functioning for unavailable partners—is an empowering moment of awareness, never a reason for self-blame.",
                activity = "Look at two past seasons and circle any shared dynamic.",
                reflection = "What familiar dynamic am I ready to outgrow?",
                worksheet = "Worksheet 3.1: Pattern Awareness Timeline.",
                quizQ = "Why do people sometimes repeat unhealthy patterns?",
                quizOpts = listOf(
                    "Because familiar dynamics can feel subconsciously predictable even when painful",
                    "Because they enjoy pain",
                    "Because patterns can never change"
                ),
                correct = 0
            ),
            lesson(
                id = "c3_l2", courseId = courseId, order = 2,
                title = "Understanding Unhealthy Relationship Dynamics",
                videoTitle = "Video Study: Reciprocity vs. One-Sided Effort",
                summary = "Evaluate respect, emotional safety, accountability, and mutual care.",
                teaching = "Healthy relationships share accountability, emotional safety, mutual effort, and respect for boundaries. Unhealthy dynamics thrive on walking on eggshells, imbalance, blame-shifting, and chronic unpredictability.",
                activity = "Use the Relationship Reality Check tool to examine a pattern objectively.",
                reflection = "Do I feel more at peace or more anxious after spending time with this person?",
                worksheet = "Worksheet 3.2: Green Flags vs. Red Flags Comparison.",
                quizQ = "What is a core pillar of a healthy relationship?",
                quizOpts = listOf("Mutual accountability and respect for boundaries", "Never disagreeing", "One person doing all the emotional labor"),
                correct = 0
            ),
            lesson(
                id = "c3_l3", courseId = courseId, order = 3,
                title = "Recognizing Manipulation Clearly",
                videoTitle = "Video Study: Spotting Tactics Early",
                summary = "Understand DARVO, guilt-tripping, intermittent reinforcement, and urgency pressure.",
                teaching = "Learning manipulation patterns—like DARVO (Deny, Attack, Reverse Victim & Offender) or rushing intimacy—equips you to pause and observe behavior over time rather than relying solely on charming promises.",
                activity = "Watch actions over a 30-day window rather than rushing to trust words alone.",
                reflection = "Do someone's consistent actions match their apologies and promises?",
                worksheet = "Worksheet 3.3: Words vs. Consistent Actions Tracker.",
                quizQ = "What is the most reliable indicator of trustworthiness?",
                quizOpts = listOf("Grand apologies with no change", "Consistent, respectful behavior over time", "Intensity right at the beginning"),
                correct = 1
            ),
            lesson(
                id = "c3_l4", courseId = courseId, order = 4,
                title = "Setting Firm, Compassionate Boundaries",
                videoTitle = "Video Study: Holding the Line Without Guilt",
                summary = "Prepare for pushback and stay anchored when boundaries are tested.",
                teaching = "People who benefited from you having no boundaries may push back when you set them. Pushback doesn't mean your boundary is wrong—it proves why it was needed.",
                activity = "Draft a calm 'broken record' boundary response when someone tries to debate your 'no.'",
                reflection = "What guilt feeling tends to make me cave on my boundaries?",
                worksheet = "Worksheet 3.4: Boundary Hold Plan.",
                quizQ = "What often happens when you first set boundaries with someone used to crossing them?",
                quizOpts = listOf("They may test or push back, which means staying calm and consistent matters", "You should immediately remove the boundary", "Healthy boundaries never require follow-through"),
                correct = 0
            ),
            lesson(
                id = "c3_l5", courseId = courseId, order = 5,
                title = "Developing Healthy Communication",
                videoTitle = "Video Study: Directness, Calm Tone & Active Listening",
                summary = "Express needs clearly without over-explaining or JADE-ing.",
                teaching = "Healthy communication avoids JADE (Justifying, Arguing, Defending, Explaining) with people committed to misunderstanding you, while using clear 'I feel / I need' statements in safe, reciprocal relationships.",
                activity = "Practice expressing one need in under two clear sentences.",
                reflection = "Where do I tend to over-explain out of fear of conflict?",
                worksheet = "Worksheet 3.5: Clear & Concise Scripts.",
                quizQ = "What does avoiding 'JADE' help you prevent in tense conversations?",
                quizOpts = listOf("Getting pulled into circular arguments to defend basic boundaries", "Listening to loved ones", "Being polite"),
                correct = 0
            ),
            lesson(
                id = "c3_l6", courseId = courseId, order = 6,
                title = "Making Informed, Grounded Decisions",
                videoTitle = "Video Study: Slowing Down Big Choices",
                summary = "Use wisdom, safety checks, and support before major commitments.",
                teaching = "Never make major emotional, financial, or relational decisions from panic or urgency. Give yourself permission to pause, gather facts, check your peace, and consult trusted support.",
                activity = "Apply a 24-hour pause rule to any high-pressure request this week.",
                reflection = "How does slowing down protect my future?",
                worksheet = "Worksheet 3.6: Grounded Decision Checklist.",
                quizQ = "What is a wise habit before making big relational or life decisions?",
                quizOpts = listOf("Pausing urgency and checking consistent facts and safety", "Deciding immediately under pressure", "Ignoring red flags"),
                correct = 0
            )
        )
        else -> listOf(
            lesson(
                id = "c4_l1", courseId = courseId, order = 1,
                title = "Faith, Grace & Personal Growth",
                videoTitle = "Video Study: Growing Gently in Grace",
                summary = "Integrate personal responsibility with grace (and optional faith anchors).",
                teaching = "Grace means you are deeply loved even while you are still healing. Growth doesn't require perfection—it invites steady honesty, wisdom, and courage.",
                activity = "Write one grace-filled encouragement for the season you are currently in.",
                reflection = "How does grace change the way I treat my healing timeline?",
                worksheet = "Worksheet 4.1: Grace & Growth Reflection.",
                quizQ = "What is the role of grace during personal growth?",
                quizOpts = listOf("Encouraging honest growth without shame or perfectionism", "Ignoring boundaries", "Pretending pain doesn't exist"),
                correct = 0
            ),
            lesson(
                id = "c4_l2", courseId = courseId, order = 2,
                title = "Purpose & God-Given Identity",
                videoTitle = "Video Study: Built to Rise",
                summary = "Connect your lived resilience with meaningful purpose—at your pace.",
                teaching = "Your pain did not happen because you deserved it, and you never owe anyone access to your wounds. Yet as you heal, your wisdom, empathy, and voice become powerful light in your own life and community.",
                activity = "Use the Peace & Purpose Coach AI to explore 3 purposeful next steps.",
                reflection = "What kind of legacy of peace do I want to build for myself?",
                worksheet = "Worksheet 4.2: Purpose & Calling Canvas.",
                quizQ = "When should you share your healing story with others?",
                quizOpts = listOf("Only when you feel safe, healed enough, and genuinely choose to", "Immediately to prove you're okay", "Never"),
                correct = 0
            ),
            lesson(
                id = "c4_l3", courseId = courseId, order = 3,
                title = "Cultivating Emotional Strength",
                videoTitle = "Video Study: Soft Heart, Strong Spine",
                summary = "Stay compassionate without losing your discernment or center.",
                teaching = "True emotional strength is having both a soft heart and a strong spine. You can remain warm, kind, and loving while refusing to tolerate disrespect or chaos.",
                activity = "Practice naming one emotion and one calm response before reacting today.",
                reflection = "What does 'soft heart, strong spine' look like in my life?",
                worksheet = "Worksheet 4.3: Emotional Regulation Toolkit.",
                quizQ = "What does emotional strength look like?",
                quizOpts = listOf("Remaining kind while holding firm boundaries and emotional balance", "Becoming cold and detached", "Suppressing all tears"),
                correct = 0
            ),
            lesson(
                id = "c4_l4", courseId = courseId, order = 4,
                title = "Building Personal Independence",
                videoTitle = "Video Study: Practical Freedom & Agency",
                summary = "Strengthen financial literacy, daily rhythms, and self-reliance.",
                teaching = "Emotional healing thrives alongside practical independence—understanding your budget, career skills, supportive friendships, and daily rhythms so you never feel trapped out of survival necessity.",
                activity = "Create one practical 30-day independence goal in the Comeback Planner.",
                reflection = "What practical skill or habit will increase my peace and freedom this month?",
                worksheet = "Worksheet 4.4: 30-Day Independence Action Plan.",
                quizQ = "Why does practical independence support emotional healing?",
                quizOpts = listOf("It gives you real choices, security, and freedom from staying in unhealthy situations", "It means never accepting help", "It only matters for careers"),
                correct = 0
            ),
            lesson(
                id = "c4_l5", courseId = courseId, order = 5,
                title = "Living in Unshakeable Self-Respect",
                videoTitle = "Video Study: Honoring the Crown You Carry",
                summary = "Align your daily standards with the dignity you deserve.",
                teaching = "Self-respect shows up in how you talk to yourself, how you rest, who gets access to your inner circle, and what standards you uphold silently when nobody is watching.",
                activity = "Write 3 personal standards for how you treat yourself and allow others to treat you.",
                reflection = "Where can I raise my standard of care for myself this week?",
                worksheet = "Worksheet 4.5: My Personal Standards Charter.",
                quizQ = "Where does unshakeable self-respect begin?",
                quizOpts = listOf("How you treat yourself and the standards you keep daily", "External status alone", "Controlling others"),
                correct = 0
            ),
            lesson(
                id = "c4_l6", courseId = courseId, order = 6,
                title = "Building a Healthier Future",
                videoTitle = "Video Study: Redeemed Warrior Manifesto",
                summary = "Celebrate your journey and sustain healthy habits for the road ahead.",
                teaching = "Healing isn't becoming who you were before—it's discovering who you were always meant to be. Keep your sanctuary rhythms, lean on safe community when you need encouragement, and celebrate every step forward.",
                activity = "Share an optional Healing Milestone celebration in Ohana or save it privately in your Journal.",
                reflection = "What message would I give to a woman just starting Day 1 of her healing journey?",
                worksheet = "Worksheet 4.6: My Future Sanctuary Manifesto.",
                quizQ = "What is the heart of the Redeemed Warrior journey?",
                quizOpts = listOf(
                    "Discovering who you were always meant to be, at your own pace",
                    "Rushing to erase the past overnight",
                    "Healing completely alone without support"
                ),
                correct = 0
            )
        )
    }

    private fun lesson(
        id: String,
        courseId: String,
        order: Int,
        title: String,
        videoTitle: String,
        summary: String,
        teaching: String,
        activity: String,
        reflection: String,
        worksheet: String,
        quizQ: String,
        quizOpts: List<String>,
        correct: Int
    ) = CourseLesson(
        id = id,
        courseId = courseId,
        title = title,
        summary = summary,
        teachingText = teaching,
        videoTitle = videoTitle,
        activityPrompt = activity,
        reflectionQuestion = reflection,
        worksheetPrompt = worksheet,
        quizQuestion = quizQ,
        quizOptions = quizOpts,
        quizCorrectIndex = correct.toLong(),
        orderIndex = order.toLong(),
        published = true
    )

    fun recommendedCoursesForFocusAreas(focusAreas: List<String>): List<String> {
        if (focusAreas.isEmpty()) return listOf("course_1", "course_2")
        val ids = linkedSetOf<String>()
        focusAreas.forEach { area ->
            when (area) {
                "Emotional healing" -> ids.add("course_1")
                "Confidence", "Identity", "Self-discovery" -> ids.add("course_2")
                "Relationships", "Boundaries" -> ids.add("course_3")
                "Faith", "Personal independence" -> ids.add("course_4")
            }
        }
        return ids.toList().ifEmpty { listOf("course_1", "course_2") }
    }
}
