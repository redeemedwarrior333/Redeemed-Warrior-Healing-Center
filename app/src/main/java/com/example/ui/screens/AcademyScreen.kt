package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AcademySeedData
import com.example.data.model.Course
import com.example.data.model.CourseLesson
import com.example.data.model.CourseProgress
import com.example.data.model.SubscriptionTier
import com.example.ui.theme.BlushPink
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldSoft
import com.example.ui.theme.DeepMagenta
import com.example.ui.theme.DeepMagentaDark
import com.example.ui.theme.GoldFiligreeDivider
import com.example.ui.theme.HotPink
import com.example.ui.theme.SagePeace
import com.example.ui.theme.SageSoft
import com.example.ui.theme.SanctuaryCard

@Composable
fun AcademyScreen(
    courses: List<Course>,
    progressMap: Map<String, CourseProgress>,
    recommendedCourseIds: List<String>,
    onOpenCourse: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(modifier = Modifier.widthIn(max = 680.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .clip(RoundedCornerShape(22.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_academy_banner),
                        contentDescription = "Healing Academy Banner",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, DeepMagentaDark.copy(alpha = 0.85f))
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "THE HEALING ACADEMY",
                            style = MaterialTheme.typography.labelMedium,
                            color = ChampagneGoldSoft,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Structured Courses, Reflections & Worksheets",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                    }
                }
            }
        }

        items(courses, key = { it.id }) { course ->
            val progress = progressMap[course.id]
            val lessonCount = AcademySeedData.defaultLessonsForCourse(course.id).size.coerceAtLeast(1)
            val completedCount = progress?.completedLessonIds?.size ?: 0
            val fraction = (completedCount.toFloat() / lessonCount.toFloat()).coerceIn(0f, 1f)
            val isRecommended = course.id in recommendedCourseIds
            val tier = SubscriptionTier.fromRaw(course.requiredTier)

            SanctuaryCard(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .clickable { onOpenCourse(course.id) }
                    .testTag("course_card_${course.id}")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(
                            color = BlushPink,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = tier.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = DeepMagenta,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        if (isRecommended) {
                            Surface(
                                color = ChampagneGoldSoft,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = "For Your Path",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DeepMagenta,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = "$completedCount / $lessonCount lessons",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(Modifier.height(10.dp))
                Text(
                    text = course.title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = course.subtitle,
                    style = MaterialTheme.typography.titleSmall,
                    color = HotPink
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = course.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(Modifier.height(12.dp))
                LinearProgressIndicator(
                    progress = { fraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = HotPink,
                    trackColor = BlushPink
                )

                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = { onOpenCourse(course.id) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = DeepMagenta)
                ) {
                    Text(if (completedCount > 0) "Resume Course" else "Explore Lessons")
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
fun CourseLessonsScreen(
    course: Course?,
    lessons: List<CourseLesson>,
    progress: CourseProgress?,
    activeTier: SubscriptionTier = SubscriptionTier.FREE_WARRIOR,
    onOpenBilling: () -> Unit = {},
    onSelectLesson: (CourseLesson) -> Unit,
    onBack: () -> Unit
) {
    val completedIds = progress?.completedLessonIds?.toSet() ?: emptySet()
    val resumeLesson = lessons.firstOrNull { it.id == progress?.lastLessonId }
        ?: lessons.firstOrNull { it.id !in completedIds }
        ?: lessons.firstOrNull()
    val requiredTier = SubscriptionTier.fromRaw(course?.requiredTier)
    val needsUpgradePrompt = requiredTier.ordinal > activeTier.ordinal

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.widthIn(max = 680.dp).fillMaxSize()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("course_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Academy")
                }
                Spacer(Modifier.width(6.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = course?.title ?: "Healing Course",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "${completedIds.size} of ${lessons.size} lessons completed",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (needsUpgradePrompt) {
                Spacer(Modifier.height(10.dp))
                SanctuaryCard(containerColor = ChampagneGoldSoft.copy(alpha = 0.85f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Included with ${requiredTier.label} • PayPal",
                                style = MaterialTheme.typography.labelMedium,
                                color = DeepMagenta,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Upgrade anytime via PayPal in Profile & Billing.",
                                style = MaterialTheme.typography.bodySmall,
                                color = DeepMagentaDark
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        OutlinedButton(onClick = onOpenBilling) {
                            Text("PayPal", color = DeepMagenta)
                        }
                    }
                }
            }

            if (resumeLesson != null) {
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = { onSelectLesson(resumeLesson) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("resume_exact_lesson_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = HotPink)
                ) {
                    Text("Resume: ${resumeLesson.title}")
                }
            }

            Spacer(Modifier.height(12.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 20.dp)
            ) {
                items(lessons, key = { it.id }) { lesson ->
                    val isDone = lesson.id in completedIds
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectLesson(lesson) }
                            .testTag("lesson_card_${lesson.id}"),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isDone) SageSoft.copy(alpha = 0.55f)
                            else MaterialTheme.colorScheme.surfaceContainerLowest
                        ),
                        border = BorderStroke(
                            1.dp,
                            if (isDone) SagePeace.copy(alpha = 0.5f) else ChampagneGold.copy(alpha = 0.45f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isDone) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                contentDescription = if (isDone) "Completed" else "Not completed",
                                tint = if (isDone) SagePeace else ChampagneGold,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Lesson ${lesson.orderIndex}: ${lesson.title}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = lesson.summary,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Open Lesson",
                                tint = DeepMagenta
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LessonDetailScreen(
    lesson: CourseLesson,
    existingNotes: String,
    isCompleted: Boolean,
    onSaveAndComplete: (quizScorePercent: Long, reflectionNotes: String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var reflectionNotes by remember(lesson.id, existingNotes) { mutableStateOf(existingNotes) }
    var selectedQuizIndex by remember(lesson.id) { mutableIntStateOf(-1) }
    var quizChecked by remember(lesson.id) { mutableStateOf(false) }

    val quizPassed = selectedQuizIndex == lesson.quizCorrectIndex.toInt()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.widthIn(max = 680.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("lesson_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Lessons")
                }
                Spacer(Modifier.width(6.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "LESSON ${lesson.orderIndex}",
                        style = MaterialTheme.typography.labelSmall,
                        color = HotPink,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = lesson.title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                if (isCompleted) {
                    AssistChip(
                        onClick = {},
                        label = { Text("Completed") },
                        leadingIcon = {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = SagePeace)
                        }
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // Video Study Guide Banner
            SanctuaryCard(containerColor = BlushPink.copy(alpha = 0.65f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(DeepMagenta),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayCircle,
                            contentDescription = "Guided Study",
                            tint = ChampagneGoldSoft
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = lesson.videoTitle,
                            style = MaterialTheme.typography.titleSmall,
                            color = DeepMagenta,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = lesson.summary,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Core Lesson Teaching
            SanctuaryCard {
                Text(
                    text = "CORE TEACHING",
                    style = MaterialTheme.typography.labelSmall,
                    color = ChampagneGold,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = lesson.teachingText,
                    style = MaterialTheme.typography.bodyLarge
                )
                GoldFiligreeDivider()
                Text(
                    text = "PRACTICAL ACTIVITY",
                    style = MaterialTheme.typography.labelSmall,
                    color = HotPink,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = lesson.activityPrompt,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(Modifier.height(12.dp))

            // Reflection & Exportable Worksheet
            SanctuaryCard {
                Text(
                    text = "REFLECTION & WORKSHEET",
                    style = MaterialTheme.typography.labelSmall,
                    color = DeepMagenta,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = lesson.reflectionQuestion,
                    style = MaterialTheme.typography.titleSmall
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = lesson.worksheetPrompt,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = reflectionNotes,
                    onValueChange = { reflectionNotes = it },
                    label = { Text("Your Private Worksheet Response") },
                    placeholder = { Text("Write your thoughts here—saved safely to your account...") },
                    minLines = 3,
                    maxLines = 8,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("lesson_worksheet_input")
                )
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = {
                        val exportText = buildString {
                            appendLine("WARRIOR WOMAN'S INNER HEALING CENTER")
                            appendLine("Worksheet: ${lesson.title}")
                            appendLine("----------------------------------------")
                            appendLine("Reflection Question: ${lesson.reflectionQuestion}")
                            appendLine("Worksheet Exercise: ${lesson.worksheetPrompt}")
                            appendLine()
                            appendLine("My Response:")
                            appendLine(reflectionNotes.ifBlank { "(In progress)" })
                        }
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "Healing Worksheet: ${lesson.title}")
                            putExtra(Intent.EXTRA_TEXT, exportText)
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Export or Save Worksheet"))
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("export_worksheet_button")
                ) {
                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Export / Save Worksheet Copy")
                }
            }

            Spacer(Modifier.height(12.dp))

            // Knowledge Check Quiz
            if (lesson.quizOptions.isNotEmpty()) {
                SanctuaryCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Quiz, contentDescription = null, tint = HotPink)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "KNOWLEDGE CHECK",
                            style = MaterialTheme.typography.labelSmall,
                            color = HotPink,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = lesson.quizQuestion,
                        style = MaterialTheme.typography.titleSmall
                    )
                    Spacer(Modifier.height(8.dp))
                    lesson.quizOptions.forEachIndexed { index, option ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedQuizIndex = index
                                    quizChecked = false
                                }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selectedQuizIndex == index,
                                onClick = {
                                    selectedQuizIndex = index
                                    quizChecked = false
                                }
                            )
                            Text(
                                text = option,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    if (quizChecked) {
                        Spacer(Modifier.height(8.dp))
                        Surface(
                            color = if (quizPassed) SageSoft else BlushPink,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (quizPassed) {
                                    "Beautiful clarity! You've mastered this reflection."
                                } else {
                                    "Take another gentle look at the Core Teaching above—there's no rush."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (quizPassed) SagePeace else DeepMagenta,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = { quizChecked = true },
                        enabled = selectedQuizIndex >= 0,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Check Answer")
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            Button(
                onClick = {
                    val score = if (quizPassed) 100L else 80L
                    onSaveAndComplete(score, reflectionNotes)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("complete_lesson_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DeepMagenta)
            ) {
                Icon(Icons.Default.CheckCircle, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(if (isCompleted) "Update Saved Progress" else "Mark Lesson Complete & Save")
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}
