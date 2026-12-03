package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.data.model.JournalCategory
import com.example.data.model.JournalEntry
import com.example.data.model.OhanaBoard
import com.example.data.model.UiState
import com.example.ui.theme.BlushPink
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldSoft
import com.example.ui.theme.DeepMagenta
import com.example.ui.theme.HotPink
import com.example.ui.theme.SanctuaryCard
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun JournalScreen(
    entriesState: UiState<List<JournalEntry>>,
    selectedCategory: JournalCategory?,
    onSelectCategory: (JournalCategory?) -> Unit,
    onSaveEntry: (
        existingId: String,
        category: JournalCategory,
        title: String,
        content: String,
        mood: String,
        moodIntensity: Int,
        gratitudeNote: String,
        triggerNote: String,
        boundaryNote: String
    ) -> Unit,
    onDeleteEntry: (String) -> Unit,
    onShareMilestoneToOhana: (title: String, content: String) -> Unit
) {
    var editingEntry by remember { mutableStateOf<JournalEntry?>(null) }
    var showComposer by remember { mutableStateOf(false) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingEntry = null
                    showComposer = true
                },
                containerColor = DeepMagenta,
                contentColor = Color.White,
                modifier = Modifier.testTag("new_journal_entry_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "New Journal Entry")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(modifier = Modifier.widthIn(max = 680.dp).fillMaxSize()) {
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "PRIVATE HEALING JOURNAL",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Lock,
                                contentDescription = null,
                                tint = ChampagneGold,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "Encrypted & private by default — yours alone",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedCategory == null,
                            onClick = { onSelectCategory(null) },
                            label = { Text("All") }
                        )
                    }
                    items(JournalCategory.entries) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { onSelectCategory(if (selectedCategory == cat) null else cat) },
                            label = { Text(cat.displayName) }
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                when (entriesState) {
                    is UiState.Loading -> {
                        Text("Opening your private journal...", style = MaterialTheme.typography.bodyMedium)
                    }
                    is UiState.Error -> {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = entriesState.message,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                    is UiState.Success -> {
                        val filtered = entriesState.data.filter {
                            selectedCategory == null || it.category == selectedCategory.name
                        }
                        if (filtered.isEmpty()) {
                            SanctuaryCard(containerColor = MaterialTheme.colorScheme.secondaryContainer) {
                                Text(
                                    text = "Your Sanctuary Pages Are Ready",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "Log a daily emotional check-in, track a trigger or boundary win, write a prayer, or celebrate a healing milestone. Everything saved here stays strictly private unless you choose to celebrate a milestone in Ohana.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Spacer(Modifier.height(12.dp))
                                Button(
                                    onClick = {
                                        editingEntry = null
                                        showComposer = true
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = DeepMagenta)
                                ) {
                                    Text("Write First Entry")
                                }
                            }
                        } else {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                contentPadding = PaddingValues(bottom = 84.dp)
                            ) {
                                items(filtered, key = { it.id }) { entry ->
                                    val category = JournalCategory.fromRaw(entry.category)
                                    val dateText = remember(entry.createdAt) {
                                        entry.createdAt?.toDate()?.let {
                                            SimpleDateFormat("MMM d, yyyy • h:mm a", Locale.getDefault()).format(it)
                                        } ?: "Just now"
                                    }

                                    SanctuaryCard {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            @OptIn(ExperimentalLayoutApi::class)
                                            FlowRow(
                                                modifier = Modifier.weight(1f),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Surface(
                                                    color = BlushPink,
                                                    shape = RoundedCornerShape(8.dp)
                                                ) {
                                                    Text(
                                                        text = category.displayName,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = DeepMagenta,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                    )
                                                }
                                                Surface(
                                                    color = ChampagneGoldSoft,
                                                    shape = RoundedCornerShape(8.dp)
                                                ) {
                                                    Text(
                                                        text = "${entry.mood} (${entry.moodIntensity}/5)",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = DeepMagenta,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                    )
                                                }
                                            }
                                            Row {
                                                IconButton(onClick = {
                                                    editingEntry = entry
                                                    showComposer = true
                                                }) {
                                                    Icon(Icons.Default.Edit, contentDescription = "Edit Entry")
                                                }
                                                IconButton(onClick = { onDeleteEntry(entry.id) }) {
                                                    Icon(Icons.Default.DeleteOutline, contentDescription = "Delete Entry")
                                                }
                                            }
                                        }

                                        Text(
                                            text = entry.title.ifBlank { category.displayName },
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = dateText,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(Modifier.height(8.dp))
                                        Text(
                                            text = entry.content,
                                            style = MaterialTheme.typography.bodyMedium
                                        )

                                        if (!entry.gratitudeNote.isNullOrBlank()) {
                                            Spacer(Modifier.height(6.dp))
                                            Text(
                                                text = "Gratitude: ${entry.gratitudeNote}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = HotPink
                                            )
                                        }
                                        if (!entry.triggerNote.isNullOrBlank()) {
                                            Spacer(Modifier.height(4.dp))
                                            Text(
                                                text = "Trigger noted: ${entry.triggerNote}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        if (!entry.boundaryNote.isNullOrBlank()) {
                                            Spacer(Modifier.height(4.dp))
                                            Text(
                                                text = "Boundary win: ${entry.boundaryNote}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = DeepMagenta
                                            )
                                        }

                                        if (category == JournalCategory.MILESTONE) {
                                            Spacer(Modifier.height(10.dp))
                                            OutlinedButton(
                                                onClick = {
                                                    onShareMilestoneToOhana(entry.title, entry.content)
                                                },
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Icon(Icons.Default.Celebration, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(6.dp))
                                                Text("Optionally Celebrate Anonymously in Ohana")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showComposer) {
        JournalEntryDialog(
            existing = editingEntry,
            onDismiss = { showComposer = false },
            onSave = { cat, title, content, mood, intensity, grat, trig, bound ->
                onSaveEntry(
                    editingEntry?.id.orEmpty(),
                    cat,
                    title,
                    content,
                    mood,
                    intensity,
                    grat,
                    trig,
                    bound
                )
                showComposer = false
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun JournalEntryDialog(
    existing: JournalEntry?,
    onDismiss: () -> Unit,
    onSave: (
        category: JournalCategory,
        title: String,
        content: String,
        mood: String,
        intensity: Int,
        gratitude: String,
        trigger: String,
        boundary: String
    ) -> Unit
) {
    var category by remember(existing) {
        mutableStateOf(JournalCategory.fromRaw(existing?.category))
    }
    var title by remember(existing) { mutableStateOf(existing?.title.orEmpty()) }
    var content by remember(existing) { mutableStateOf(existing?.content.orEmpty()) }
    var mood by remember(existing) { mutableStateOf(existing?.mood?.ifBlank { "Hopeful" } ?: "Hopeful") }
    var intensity by remember(existing) { mutableIntStateOf(existing?.moodIntensity?.toInt() ?: 3) }
    var gratitude by remember(existing) { mutableStateOf(existing?.gratitudeNote.orEmpty()) }
    var trigger by remember(existing) { mutableStateOf(existing?.triggerNote.orEmpty()) }
    var boundary by remember(existing) { mutableStateOf(existing?.boundaryNote.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (existing == null) "New Private Journal Entry" else "Edit Journal Entry")
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Category", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    JournalCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat.displayName, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                Text("Mood: $mood (Intensity $intensity/5)", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AcademySeedData.moodOptions.forEach { m ->
                        FilterChip(
                            selected = mood == m,
                            onClick = { mood = m },
                            label = { Text(m, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
                Slider(
                    value = intensity.toFloat(),
                    onValueChange = { intensity = it.roundToInt().coerceIn(1, 5) },
                    valueRange = 1f..5f,
                    steps = 3
                )

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title (Optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("Your Private Thoughts") },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("journal_content_input")
                )
                OutlinedTextField(
                    value = gratitude,
                    onValueChange = { gratitude = it },
                    label = { Text("Gratitude note (Optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = trigger,
                    onValueChange = { trigger = it },
                    label = { Text("Trigger observed (Optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = boundary,
                    onValueChange = { boundary = it },
                    label = { Text("Boundary progress (Optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(category, title, content, mood, intensity, gratitude, trigger, boundary)
                },
                enabled = content.isNotBlank(),
                modifier = Modifier.testTag("save_journal_dialog_button")
            ) {
                Text("Save Privately")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
