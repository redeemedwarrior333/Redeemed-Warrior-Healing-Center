package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AcademySeedData
import com.example.data.model.UserProfile
import com.example.ui.theme.BlushPink
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepMagenta
import com.example.ui.theme.GoldFiligreeDivider
import com.example.ui.theme.SanctuaryCard
import com.example.ui.theme.WarriorCrownCrest

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingPathScreen(
    profile: UserProfile?,
    onComplete: (
        displayName: String,
        focusAreas: List<String>,
        personalGoal: String,
        faithEnabled: Boolean,
        aiMemoryConsent: Boolean,
        notificationsEnabled: Boolean
    ) -> Unit,
    onSkip: () -> Unit
) {
    var displayName by remember(profile?.displayName) { mutableStateOf(profile?.displayName ?: "Warrior") }
    val selectedAreas = remember(profile?.focusAreas) {
        mutableStateListOf<String>().apply {
            addAll(profile?.focusAreas.orEmpty())
        }
    }
    var personalGoal by remember(profile?.personalGoal) { mutableStateOf(profile?.personalGoal.orEmpty()) }
    var faithEnabled by remember(profile?.faithContentEnabled) { mutableStateOf(profile?.faithContentEnabled ?: true) }
    var aiMemoryConsent by remember(profile?.aiMemoryConsent) { mutableStateOf(profile?.aiMemoryConsent ?: true) }
    var notificationsEnabled by remember(profile?.notificationsEnabled) { mutableStateOf(profile?.notificationsEnabled ?: true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.widthIn(max = 600.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                WarriorCrownCrest(size = 38.dp)
                OutlinedButton(
                    onClick = onSkip,
                    modifier = Modifier.testTag("onboarding_skip_button")
                ) {
                    Text("Skip for Now")
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Your Personalized Healing Path",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "You never have to share traumatic details. Simply choose what your heart wants to gently nurture right now—you can change these anytime.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(16.dp))

            SanctuaryCard {
                Text(
                    text = "How should your sanctuary greet you?",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = displayName,
                    onValueChange = { displayName = it },
                    label = { Text("Preferred Name") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("onboarding_name_input")
                )

                Spacer(Modifier.height(16.dp))
                Text(
                    text = "What would you like to focus on? (Optional)",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AcademySeedData.focusAreaOptions.forEach { area ->
                        val selected = area in selectedAreas
                        FilterChip(
                            selected = selected,
                            onClick = {
                                if (selected) selectedAreas.remove(area) else selectedAreas.add(area)
                            },
                            label = { Text(area) },
                            leadingIcon = if (selected) {
                                {
                                    Icon(
                                        Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = DeepMagenta
                                    )
                                }
                            } else null,
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BlushPink,
                                selectedLabelColor = DeepMagenta
                            ),
                            modifier = Modifier.testTag("focus_chip_${area.lowercase().replace(" ", "_")}")
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))
                OutlinedTextField(
                    value = personalGoal,
                    onValueChange = { personalGoal = it },
                    label = { Text("One gentle intention for this season (Optional)") },
                    placeholder = { Text("e.g., Protect my peace and speak kindly to myself") },
                    maxLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("onboarding_goal_input")
                )

                GoldFiligreeDivider()

                PreferenceSwitchRow(
                    title = "Include Optional Faith & Scripture Encouragement",
                    subtitle = "Show daily Bible verses and optional prayer companion prompts",
                    checked = faithEnabled,
                    onCheckedChange = { faithEnabled = it }
                )
                Spacer(Modifier.height(8.dp))
                PreferenceSwitchRow(
                    title = "Remember Warrior Within AI Conversations",
                    subtitle = "Save your AI chat reflections privately so you can resume anytime",
                    checked = aiMemoryConsent,
                    onCheckedChange = { aiMemoryConsent = it }
                )
                Spacer(Modifier.height(8.dp))
                PreferenceSwitchRow(
                    title = "Daily Encouraging Progress Reminders",
                    subtitle = "Gentle daily check-in nudges inside your sanctuary",
                    checked = notificationsEnabled,
                    onCheckedChange = { notificationsEnabled = it }
                )

                Spacer(Modifier.height(20.dp))
                Button(
                    onClick = {
                        onComplete(
                            displayName,
                            selectedAreas.toList(),
                            personalGoal,
                            faithEnabled,
                            aiMemoryConsent,
                            notificationsEnabled
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("save_healing_path_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DeepMagenta,
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = "Create My Healing Pathway",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun PreferenceSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.width(12.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
