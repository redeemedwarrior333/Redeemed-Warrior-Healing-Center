package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AiMessage
import com.example.data.model.AppSettings
import com.example.data.model.HealingToolType
import com.example.data.model.UserProfile
import com.example.ui.theme.BlushPink
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldSoft
import com.example.ui.theme.CrisisSupportBanner
import com.example.ui.theme.DeepMagenta
import com.example.ui.theme.Espresso
import com.example.ui.theme.HotPink
import com.example.ui.theme.SanctuaryCard
import com.example.ui.theme.SoftBeige
import com.example.ui.viewmodel.AiStreamUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WarriorAiHubScreen(
    profile: UserProfile?,
    appSettings: AppSettings,
    companionMessages: List<AiMessage>,
    companionStreamState: AiStreamUiState,
    crisisAlertVisible: Boolean,
    onSendMessage: (String) -> Unit,
    onClearHistory: () -> Unit,
    onDismissCrisis: () -> Unit,
    onOpenTool: (HealingToolType) -> Unit,
    onSaveAiInsightToJournal: (String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.widthIn(max = 720.dp).fillMaxSize()) {
            // Top Companion Emblem Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.img_warrior_companion),
                        contentDescription = "The Warrior Within AI Emblem",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "THE WARRIOR WITHIN AI",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Compassionate, trauma-informed companion",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (selectedTab == 0 && companionMessages.isNotEmpty()) {
                    IconButton(
                        onClick = onClearHistory,
                        modifier = Modifier.testTag("clear_ai_chat_button")
                    ) {
                        Icon(
                            Icons.Default.DeleteOutline,
                            contentDescription = "Clear AI Conversation",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            if (crisisAlertVisible) {
                CrisisSupportBanner(
                    onDismiss = onDismissCrisis,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            SecondaryTabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Companion Chat") },
                    modifier = Modifier.testTag("tab_ai_companion")
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("10 Healing Tools") },
                    modifier = Modifier.testTag("tab_ai_tools")
                )
            }

            Spacer(Modifier.height(10.dp))

            if (selectedTab == 0) {
                WarriorCompanionChatPane(
                    messages = companionMessages,
                    streamState = companionStreamState,
                    aiMemoryConsent = profile?.aiMemoryConsent ?: true,
                    onSendMessage = onSendMessage,
                    onSaveToJournal = onSaveAiInsightToJournal,
                    modifier = Modifier.weight(1f)
                )
            } else {
                SpecializedToolsGridPane(
                    faithEnabled = profile?.faithContentEnabled ?: true,
                    onOpenTool = onOpenTool,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun WarriorCompanionChatPane(
    messages: List<AiMessage>,
    streamState: AiStreamUiState,
    aiMemoryConsent: Boolean,
    onSendMessage: (String) -> Unit,
    onSaveToJournal: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    val quickPrompts = listOf(
        "Help me organize my racing thoughts",
        "I feel guilty for setting a boundary",
        "Why did I freeze during that conversation?",
        "Help me set a realistic healing goal for this week"
    )

    LaunchedEffect(messages.size, streamState) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem((messages.size - 1).coerceAtLeast(0))
        }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        if (!aiMemoryConsent) {
            Surface(
                color = ChampagneGoldSoft,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            ) {
                Text(
                    text = "Private Ephemeral Mode: History saving is off in your Preferences.",
                    style = MaterialTheme.typography.labelSmall,
                    color = Espresso,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(vertical = 8.dp)
        ) {
            if (messages.isEmpty()) {
                item {
                    SanctuaryCard(containerColor = MaterialTheme.colorScheme.secondaryContainer) {
                        Text(
                            text = "You're safe here, Warrior.",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Tell me what is weighing on your heart, what happened today, or what you want clarity on. I will listen without judgment, help you untangle your feelings, and walk with you at your pace.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Note: I am an AI wellness companion, not a therapist, doctor, or emergency service.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.78f)
                        )
                    }
                }
            }

            items(messages, key = { it.id.ifBlank { "${it.sender}_${it.text.hashCode()}" } }) { msg ->
                val isUser = msg.sender == "USER"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                ) {
                    Surface(
                        shape = RoundedCornerShape(
                            topStart = 18.dp,
                            topEnd = 18.dp,
                            bottomStart = if (isUser) 18.dp else 4.dp,
                            bottomEnd = if (isUser) 4.dp else 18.dp
                        ),
                        color = if (isUser) DeepMagenta else MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = if (isUser) null else BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.45f)),
                        modifier = Modifier.widthIn(max = 520.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = msg.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (isUser) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                            if (!isUser) {
                                Spacer(Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    AssistChip(
                                        onClick = { onSaveToJournal(msg.text) },
                                        label = { Text("Save to Journal", style = MaterialTheme.typography.labelSmall) },
                                        leadingIcon = {
                                            Icon(
                                                Icons.Default.BookmarkAdd,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            when (streamState) {
                is AiStreamUiState.Loading -> {
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(8.dp)) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(8.dp))
                            Text("Listening with care...", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                is AiStreamUiState.Streaming -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = streamState.text,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                }
                is AiStreamUiState.Error -> {
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = streamState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
                else -> Unit
            }
        }

        // Starter chips
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(vertical = 6.dp)
        ) {
            items(quickPrompts) { prompt ->
                AssistChip(
                    onClick = {
                        if (streamState !is AiStreamUiState.Loading && streamState !is AiStreamUiState.Streaming) {
                            onSendMessage(prompt)
                        }
                    },
                    label = { Text(prompt, style = MaterialTheme.typography.labelSmall) }
                )
            }
        }

        // Message Composer
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                placeholder = { Text("Share what's on your heart...") },
                maxLines = 4,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("ai_companion_input")
            )
            Spacer(Modifier.width(8.dp))
            IconButton(
                onClick = {
                    val toSend = inputText.trim()
                    if (toSend.isNotBlank()) {
                        inputText = ""
                        onSendMessage(toSend)
                    }
                },
                enabled = inputText.isNotBlank() && streamState !is AiStreamUiState.Loading && streamState !is AiStreamUiState.Streaming,
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(DeepMagenta)
                    .testTag("send_ai_message_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Send to Warrior Within AI",
                    tint = Color.White
                )
            }
        }
    }
}

@Composable
private fun SpecializedToolsGridPane(
    faithEnabled: Boolean,
    onOpenTool: (HealingToolType) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(vertical = 8.dp)
    ) {
        item {
            Text(
                text = "Choose a specialized trauma-informed AI tool tailored to what you need right now:",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 4.dp)
            )
        }
        items(HealingToolType.entries) { tool ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenTool(tool) }
                    .testTag("ai_tool_card_${tool.code}"),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(if (tool == HealingToolType.SCRIPTURE_PRAYER) ChampagneGoldSoft else BlushPink),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tool.code,
                            style = MaterialTheme.typography.titleMedium,
                            color = DeepMagenta,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tool.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = tool.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (tool == HealingToolType.SCRIPTURE_PRAYER && !faithEnabled) {
                            Text(
                                text = "Optional spiritual tool (available whenever you choose)",
                                style = MaterialTheme.typography.labelSmall,
                                color = ChampagneGold
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Default.Psychology,
                        contentDescription = null,
                        tint = HotPink,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun SpecializedToolScreen(
    tool: HealingToolType,
    streamState: AiStreamUiState,
    crisisAlertVisible: Boolean,
    onRunTool: (primary: String, secondary: String) -> Unit,
    onSaveToJournal: (String) -> Unit,
    onDismissCrisis: () -> Unit,
    onBack: () -> Unit
) {
    var primaryInput by remember(tool) { mutableStateOf("") }
    var secondaryInput by remember(tool) { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.widthIn(max = 680.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("tool_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to AI Hub")
                }
                Spacer(Modifier.width(6.dp))
                Column {
                    Text(
                        text = "TOOL ${tool.code} • ${tool.title.uppercase()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = HotPink,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = tool.title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            if (crisisAlertVisible) {
                CrisisSupportBanner(
                    onDismiss = onDismissCrisis,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
            }

            SanctuaryCard {
                Text(
                    text = tool.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = primaryInput,
                    onValueChange = { primaryInput = it },
                    label = { Text(tool.primaryInputLabel) },
                    placeholder = { Text(tool.primaryInputHint) },
                    minLines = 3,
                    maxLines = 7,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tool_primary_input")
                )

                if (tool.secondaryInputLabel != null) {
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = secondaryInput,
                        onValueChange = { secondaryInput = it },
                        label = { Text(tool.secondaryInputLabel) },
                        placeholder = { Text(tool.secondaryInputHint.orEmpty()) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tool_secondary_input")
                    )
                }

                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = { onRunTool(primaryInput, secondaryInput) },
                    enabled = primaryInput.isNotBlank() && streamState !is AiStreamUiState.Loading && streamState !is AiStreamUiState.Streaming,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("run_specialized_tool_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = DeepMagenta)
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Receive Guided Reflection")
                }
            }

            Spacer(Modifier.height(14.dp))

            when (streamState) {
                is AiStreamUiState.Loading -> {
                    SanctuaryCard(containerColor = SoftBeige) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(12.dp))
                            Text("Preparing your trauma-informed reflection...")
                        }
                    }
                }
                is AiStreamUiState.Streaming -> {
                    SanctuaryCard {
                        Text(
                            text = streamState.text,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
                is AiStreamUiState.Success -> {
                    SanctuaryCard(containerColor = BlushPink.copy(alpha = 0.45f)) {
                        Text(
                            text = "YOUR GUIDED REFLECTION",
                            style = MaterialTheme.typography.labelSmall,
                            color = DeepMagenta,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = streamState.text,
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Spacer(Modifier.height(12.dp))
                        OutlinedButton(
                            onClick = { onSaveToJournal("${tool.title}:\n${streamState.text}") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("save_tool_to_journal_button")
                        ) {
                            Icon(Icons.Default.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Save Reflection to Private Journal")
                        }
                    }
                }
                is AiStreamUiState.Error -> {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = streamState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Spacer(Modifier.height(8.dp))
                            OutlinedButton(onClick = { onRunTool(primaryInput, secondaryInput) }) {
                                Text("Try Again")
                            }
                        }
                    }
                }
                AiStreamUiState.Idle -> Unit
            }
        }
    }
}
