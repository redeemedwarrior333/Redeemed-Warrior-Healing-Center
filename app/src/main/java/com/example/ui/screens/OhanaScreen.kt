package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.CommunityPost
import com.example.data.model.OhanaBoard
import com.example.data.model.UiState
import com.example.ui.theme.BlushPink
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldSoft
import com.example.ui.theme.DeepMagenta
import com.example.ui.theme.DeepMagentaDark
import com.example.ui.theme.HotPink
import com.example.ui.theme.SanctuaryCard

@Composable
fun OhanaScreen(
    currentUserId: String,
    displayName: String,
    postsState: UiState<List<CommunityPost>>,
    selectedBoard: OhanaBoard?,
    onSelectBoard: (OhanaBoard?) -> Unit,
    onCreatePost: (anonymous: Boolean, board: OhanaBoard, title: String, content: String) -> Unit,
    onHeartPost: (String) -> Unit,
    onDeletePost: (String) -> Unit,
    onReportPost: (postId: String, reason: String) -> Unit,
    onBlockAuthor: (String) -> Unit
) {
    var showNewPostDialog by remember { mutableStateOf(false) }
    var showGuidelinesDialog by remember { mutableStateOf(false) }
    var reportTargetPostId by remember { mutableStateOf<String?>(null) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showNewPostDialog = true },
                containerColor = DeepMagenta,
                contentColor = Color.White,
                modifier = Modifier.testTag("new_ohana_post_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Share in Ohana")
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

                // Ohana Hero Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(132.dp)
                        .clip(RoundedCornerShape(20.dp))
                ) {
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
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, DeepMagentaDark.copy(alpha = 0.88f))
                                )
                            )
                    )
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "WARRIOR WOMEN OHANA",
                                style = MaterialTheme.typography.titleMedium,
                                color = ChampagneGoldSoft,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = stringResource(R.string.ohana_motto),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White
                            )
                        }
                        OutlinedButton(
                            onClick = { showGuidelinesDialog = true },
                            border = BorderStroke(1.dp, ChampagneGoldSoft),
                            modifier = Modifier.testTag("ohana_guidelines_button")
                        ) {
                            Icon(
                                Icons.Default.Shield,
                                contentDescription = null,
                                tint = ChampagneGoldSoft,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("Safety", color = ChampagneGoldSoft, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedBoard == null,
                            onClick = { onSelectBoard(null) },
                            label = { Text("All Circles") }
                        )
                    }
                    items(OhanaBoard.entries) { board ->
                        FilterChip(
                            selected = selectedBoard == board,
                            onClick = { onSelectBoard(if (selectedBoard == board) null else board) },
                            label = { Text(board.displayName) }
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                when (postsState) {
                    is UiState.Loading -> Text("Connecting with your sisterhood...")
                    is UiState.Error -> {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = postsState.message,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                    is UiState.Success -> {
                        val posts = postsState.data
                        if (posts.isEmpty()) {
                            SanctuaryCard(containerColor = MaterialTheme.colorScheme.secondaryContainer) {
                                Text(
                                    text = "A Safe, Gentle Sisterhood",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "Participation in Ohana is always optional. There are no private DMs so you are protected from unsolicited messages. Share an encouragement, prayer request, or milestone whenever you feel ready—anonymously or by name.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        } else {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                contentPadding = PaddingValues(bottom = 84.dp)
                            ) {
                                items(posts, key = { it.id }) { post ->
                                    val board = OhanaBoard.fromRaw(post.board)
                                    val isOwn = post.authorId == currentUserId
                                    var menuExpanded by remember { mutableStateOf(false) }

                                    SanctuaryCard {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Surface(
                                                    color = BlushPink,
                                                    shape = RoundedCornerShape(8.dp)
                                                ) {
                                                    Text(
                                                        text = board.displayName,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = DeepMagenta,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                    )
                                                }
                                                Text(
                                                    text = if (post.anonymousPost) "Warrior Sister (Anonymous)" else post.authorDisplayName,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.align(Alignment.CenterVertically)
                                                )
                                            }
                                            Box {
                                                IconButton(onClick = { menuExpanded = true }) {
                                                    Icon(Icons.Default.MoreVert, contentDescription = "Post safety options")
                                                }
                                                DropdownMenu(
                                                    expanded = menuExpanded,
                                                    onDismissRequest = { menuExpanded = false }
                                                ) {
                                                    if (isOwn) {
                                                        DropdownMenuItem(
                                                            text = { Text("Delete My Post") },
                                                            leadingIcon = { Icon(Icons.Default.DeleteOutline, null) },
                                                            onClick = {
                                                                menuExpanded = false
                                                                onDeletePost(post.id)
                                                            }
                                                        )
                                                    } else {
                                                        DropdownMenuItem(
                                                            text = { Text("Report Post") },
                                                            onClick = {
                                                                menuExpanded = false
                                                                reportTargetPostId = post.id
                                                            }
                                                        )
                                                        DropdownMenuItem(
                                                            text = { Text("Block Author") },
                                                            onClick = {
                                                                menuExpanded = false
                                                                onBlockAuthor(post.authorId)
                                                            }
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        Text(
                                            text = post.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(Modifier.height(6.dp))
                                        Text(
                                            text = post.content,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                        Spacer(Modifier.height(10.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.End
                                        ) {
                                            OutlinedButton(
                                                onClick = { onHeartPost(post.id) },
                                                border = BorderStroke(1.dp, HotPink.copy(alpha = 0.45f))
                                            ) {
                                                Icon(
                                                    Icons.Default.Favorite,
                                                    contentDescription = "Send Encouragement",
                                                    tint = HotPink,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(Modifier.width(6.dp))
                                                Text(
                                                    text = "Send Strength (${post.heartCount})",
                                                    color = HotPink,
                                                    style = MaterialTheme.typography.labelMedium
                                                )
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

    if (showNewPostDialog) {
        OhanaNewPostDialog(
            displayName = displayName,
            onDismiss = { showNewPostDialog = false },
            onPublish = { anon, board, title, content ->
                onCreatePost(anon, board, title, content)
                showNewPostDialog = false
            }
        )
    }

    if (showGuidelinesDialog) {
        AlertDialog(
            onDismissRequest = { showGuidelinesDialog = false },
            title = { Text("Ohana Community Guidelines & Safety") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("• Speak with compassion, dignity, and respect—never shame, diagnose, or judge.")
                    Text("• Zero tolerance for harassment, bullying, manipulation, or solicitation.")
                    Text("• Private messaging is intentionally disabled to protect every woman's safety.")
                    Text("• Post anonymously anytime, and use Report or Block on any post to stay protected.")
                }
            },
            confirmButton = {
                Button(onClick = { showGuidelinesDialog = false }) { Text("I Agree") }
            }
        )
    }

    if (reportTargetPostId != null) {
        var reason by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { reportTargetPostId = null },
            title = { Text("Report Post for Moderation") },
            text = {
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text("Why does this feel unsafe or disrespectful?") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onReportPost(reportTargetPostId!!, reason)
                        reportTargetPostId = null
                    },
                    enabled = reason.isNotBlank()
                ) { Text("Submit Report") }
            },
            dismissButton = {
                TextButton(onClick = { reportTargetPostId = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun OhanaNewPostDialog(
    displayName: String,
    onDismiss: () -> Unit,
    onPublish: (anonymous: Boolean, board: OhanaBoard, title: String, content: String) -> Unit
) {
    var board by remember { mutableStateOf(OhanaBoard.ENCOURAGEMENT) }
    var anonymous by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Share With Ohana") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Choose Circle", style = MaterialTheme.typography.labelMedium)
                @OptIn(ExperimentalLayoutApi::class)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    OhanaBoard.entries.forEach { b ->
                        FilterChip(
                            selected = board == b,
                            onClick = { board = b },
                            label = { Text(b.displayName, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Post Anonymously", style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = if (anonymous) "Shows as Warrior Sister" else "Shows as $displayName",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Switch(checked = anonymous, onCheckedChange = { anonymous = it })
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Headline") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("Encouragement, Prayer, or Story") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onPublish(anonymous, board, title, content) },
                enabled = title.isNotBlank() && content.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = DeepMagenta)
            ) {
                Text("Share")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
