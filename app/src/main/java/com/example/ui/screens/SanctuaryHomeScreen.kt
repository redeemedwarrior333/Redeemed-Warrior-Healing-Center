package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Shield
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AcademySeedData
import com.example.data.model.AppSettings
import com.example.data.model.Course
import com.example.data.model.CourseProgress
import com.example.data.model.DailySanctuaryInspiration
import com.example.data.model.UserProfile
import com.example.ui.theme.BlushPink
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldSoft
import com.example.ui.theme.DeepMagenta
import com.example.ui.theme.DeepMagentaDark
import com.example.ui.theme.Espresso
import com.example.ui.theme.GoldFiligreeDivider
import com.example.ui.theme.HotPink
import com.example.ui.theme.SanctuaryCard
import com.example.ui.theme.WarriorCrownCrest
import com.example.ui.theme.sanctuaryHeroBrush

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SanctuaryHomeScreen(
    profile: UserProfile?,
    appSettings: AppSettings,
    inspiration: DailySanctuaryInspiration,
    courses: List<Course>,
    progressMap: Map<String, CourseProgress>,
    journalCount: Int,
    onOpenWarriorAi: () -> Unit,
    onOpenJournal: () -> Unit,
    onOpenCourse: (String) -> Unit,
    onOpenOhana: () -> Unit,
    onOpenProfile: () -> Unit,
    onEditPathway: () -> Unit,
    onQuickSaveReflection: (String) -> Unit
) {
    var quickReflection by remember { mutableStateOf("") }
    var reflectionSaved by remember { mutableStateOf(false) }

    val recommendedCourseIds = remember(profile?.focusAreas) {
        AcademySeedData.recommendedCoursesForFocusAreas(profile?.focusAreas.orEmpty())
    }
    val resumeProgress = progressMap.values.maxByOrNull { it.updatedAt?.seconds ?: 0L }
    val resumeCourse = courses.firstOrNull { it.id == resumeProgress?.courseId }
        ?: courses.firstOrNull { it.id in recommendedCourseIds }
        ?: courses.firstOrNull()

    val totalCompletedLessons = progressMap.values.sumOf { it.completedLessonIds.size }
    val totalSeedLessons = 30

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.widthIn(max = 680.dp)) {
            // Luxury Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    WarriorCrownCrest(size = 34.dp)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Welcome Home, ${profile?.displayName ?: "Warrior"}",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "WARRIOR WOMAN'S INNER HEALING CENTER",
                            style = MaterialTheme.typography.labelSmall,
                            color = ChampagneGold,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                IconButton(
                    onClick = onOpenProfile,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(BlushPink)
                        .testTag("open_profile_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Profile & Preferences",
                        tint = DeepMagenta
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // Today's Healing Message Hero Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.6f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(sanctuaryHeroBrush())
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = "TODAY'S HEALING MESSAGE",
                            style = MaterialTheme.typography.labelSmall,
                            color = ChampagneGoldSoft,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = appSettings.dailyWelcomeBanner.ifBlank { inspiration.healingMessage },
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = inspiration.healingMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = BlushPink
                        )
                        Spacer(Modifier.height(14.dp))
                        Surface(
                            color = Color.White.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.4f))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "DAILY AFFIRMATION",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ChampagneGoldSoft,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "\"${inspiration.affirmation}\"",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White,
                                    fontStyle = FontStyle.Italic
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Optional Faith-Based Bible Verse Card
            if (profile?.faithContentEnabled != false) {
                SanctuaryCard(
                    containerColor = ChampagneGoldSoft.copy(alpha = 0.45f),
                    borderColor = ChampagneGold.copy(alpha = 0.6f)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Book,
                            contentDescription = null,
                            tint = DeepMagenta,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "OPTIONAL DAILY SCRIPTURE",
                            style = MaterialTheme.typography.labelSmall,
                            color = DeepMagenta,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "\"${inspiration.bibleVerse}\"",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontStyle = FontStyle.Italic
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "— ${inspiration.bibleReference}",
                        style = MaterialTheme.typography.labelMedium,
                        color = ChampagneGold,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(14.dp))
            }

            // Quick Action Sanctuary Shortcuts
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SanctuaryShortcutCard(
                    title = "Warrior Within AI",
                    subtitle = "Talk safely & decode feelings",
                    icon = Icons.Default.AutoAwesome,
                    containerColor = BlushPink,
                    contentColor = Espresso,
                    iconTint = HotPink,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("shortcut_warrior_ai"),
                    onClick = onOpenWarriorAi
                )
                SanctuaryShortcutCard(
                    title = "Private Journal",
                    subtitle = "$journalCount private entries",
                    icon = Icons.Default.EditNote,
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    iconTint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("shortcut_journal"),
                    onClick = onOpenJournal
                )
            }

            Spacer(Modifier.height(14.dp))

            // Resume Course Progress & Healing Goal
            if (resumeCourse != null) {
                val completedInCourse = progressMap[resumeCourse.id]?.completedLessonIds?.size ?: 0
                val courseLessons = AcademySeedData.defaultLessonsForCourse(resumeCourse.id).size.coerceAtLeast(1)
                val progressFraction = (completedInCourse.toFloat() / courseLessons.toFloat()).coerceIn(0f, 1f)

                SanctuaryCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.School, contentDescription = null, tint = HotPink)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (resumeProgress != null) "CONTINUE YOUR ACADEMY PATH" else "RECOMMENDED FIRST COURSE",
                                style = MaterialTheme.typography.labelSmall,
                                color = HotPink,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "$completedInCourse / $courseLessons lessons",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = resumeCourse.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = resumeCourse.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { progressFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = HotPink,
                        trackColor = BlushPink
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = { onOpenCourse(resumeCourse.id) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("resume_course_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = DeepMagenta)
                    ) {
                        Text(if (completedInCourse > 0) "Resume Exactly Where You Stopped" else "Start This Course")
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }
                Spacer(Modifier.height(14.dp))
            }

            // Daily Reflection Quick Capture
            SanctuaryCard {
                Text(
                    text = "TODAY'S GENTLE REFLECTION",
                    style = MaterialTheme.typography.labelSmall,
                    color = ChampagneGold,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = inspiration.reflectionPrompt,
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = quickReflection,
                    onValueChange = {
                        quickReflection = it
                        reflectionSaved = false
                    },
                    placeholder = { Text("Write a few honest words—kept private in your journal...") },
                    maxLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("daily_reflection_input")
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (reflectionSaved) {
                        Text(
                            text = "Saved to your Private Journal",
                            style = MaterialTheme.typography.labelMedium,
                            color = DeepMagenta
                        )
                    } else {
                        Spacer(Modifier.width(1.dp))
                    }
                    Button(
                        onClick = {
                            if (quickReflection.isNotBlank()) {
                                onQuickSaveReflection(quickReflection)
                                quickReflection = ""
                                reflectionSaved = true
                            }
                        },
                        enabled = quickReflection.isNotBlank(),
                        modifier = Modifier.testTag("save_daily_reflection_button")
                    ) {
                        Text("Save Reflection")
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Personal Goal & Pathway Card
            SanctuaryCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "YOUR HEALING PATHWAY",
                        style = MaterialTheme.typography.labelSmall,
                        color = DeepMagenta,
                        fontWeight = FontWeight.Bold
                    )
                    OutlinedButton(
                        onClick = onEditPathway,
                        modifier = Modifier.testTag("customize_pathway_button")
                    ) {
                        Text("Customize")
                    }
                }
                if (!profile?.personalGoal.isNullOrBlank()) {
                    Text(
                        text = "Goal: ${profile?.personalGoal}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(Modifier.height(8.dp))
                }
                if (profile?.focusAreas.isNullOrEmpty()) {
                    Text(
                        text = "Tap Customize anytime to pick your focus areas (boundaries, confidence, emotional healing, identity, or faith).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        profile?.focusAreas?.forEach { area ->
                            AssistChip(
                                onClick = onEditPathway,
                                label = { Text(area, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                }
                GoldFiligreeDivider()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Academy Progress: $totalCompletedLessons / $totalSeedLessons lessons",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Journal: $journalCount entries",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // Optional Ohana Community Invitation Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenOhana)
                    .testTag("ohana_invite_card"),
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.5f))
            ) {
                Box(modifier = Modifier.height(130.dp)) {
                    Image(
                        painter = painterResource(id = R.drawable.img_ohana_sanctuary),
                        contentDescription = "Warrior Women Ohana",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(DeepMagentaDark.copy(alpha = 0.88f), DeepMagenta.copy(alpha = 0.55f))
                                )
                            )
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Groups, contentDescription = null, tint = ChampagneGoldSoft)
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "WARRIOR WOMEN OHANA",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ChampagneGoldSoft,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.ohana_motto),
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White
                            )
                        }
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Visit Ohana",
                            tint = Color.White
                        )
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            // Redeemed Warrior Footer Blessing
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.Shield,
                    contentDescription = null,
                    tint = ChampagneGold,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "REDEEMED WARRIOR",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = stringResource(R.string.redeemed_motto),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "One woman healing. Another woman finding hope. A family of warriors rising together.",
                    style = MaterialTheme.typography.labelSmall,
                    color = ChampagneGold,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun SanctuaryShortcutCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    iconTint: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = iconTint,
                modifier = Modifier.size(26.dp)
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = contentColor,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = contentColor.copy(alpha = 0.78f)
            )
        }
    }
}
