package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SecondaryScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AppSettings
import com.example.data.model.CommunityPost
import com.example.data.model.CommunityReport
import com.example.data.model.Course
import com.example.data.model.PayPalBillingRequest
import com.example.data.model.PayPalUrlValidator
import com.example.data.model.SubscriptionTier
import com.example.data.model.UserProfile
import com.example.ui.theme.BlushPink
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepMagenta
import com.example.ui.theme.Espresso
import com.example.ui.theme.HotPink
import com.example.ui.theme.SagePeace
import com.example.ui.theme.SageSoft
import com.example.ui.theme.SanctuaryCard
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    users: List<UserProfile>,
    posts: List<CommunityPost>,
    reports: List<CommunityReport>,
    remoteCourses: List<Course>,
    billingRequests: List<PayPalBillingRequest>,
    settings: AppSettings,
    onSaveSettings: (
        plusPrice: Double,
        elitePrice: Double,
        paymentsActive: Boolean,
        paypalBusinessHandle: String,
        paypalPlusCheckoutUrl: String,
        paypalEliteCheckoutUrl: String,
        paypalManageUrl: String,
        aiToneNote: String,
        welcomeBanner: String
    ) -> Unit,
    onApproveBillingRequest: (PayPalBillingRequest, String) -> Unit,
    onDeclineBillingRequest: (PayPalBillingRequest, String) -> Unit,
    onCreateCourse: (title: String, subtitle: String, description: String, orderIndex: Long, tier: SubscriptionTier, published: Boolean) -> Unit,
    onAddLesson: (
        courseId: String,
        title: String,
        summary: String,
        teachingText: String,
        videoTitle: String,
        activityPrompt: String,
        reflectionQuestion: String,
        worksheetPrompt: String,
        quizQuestion: String,
        quizOptionA: String,
        quizOptionB: String,
        quizOptionC: String,
        correctIndex: Int
    ) -> Unit,
    onHidePostAndResolve: (postId: String, reportId: String?) -> Unit,
    onDismissReport: (String) -> Unit,
    onToggleCoursePublished: (Course) -> Unit,
    onUpdateUserTier: (userId: String, tier: SubscriptionTier) -> Unit,
    onBack: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val pendingPayPalCount = billingRequests.count { it.status == "PENDING" }
    val tabs = listOf(
        "Overview",
        if (pendingPayPalCount > 0) "PayPal ($pendingPayPalCount)" else "PayPal Queue",
        "Courses",
        "Moderation",
        "PayPal & AI",
        "Members"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.widthIn(max = 720.dp).fillMaxSize()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Spacer(Modifier.width(6.dp))
                Column {
                    Text(
                        text = "OWNER & ADMIN DASHBOARD",
                        style = MaterialTheme.typography.headlineSmall,
                        color = DeepMagenta
                    )
                    Text(
                        text = "Redeemed Warrior Center Management",
                        style = MaterialTheme.typography.bodySmall,
                        color = HotPink
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            SecondaryScrollableTabRow(selectedTabIndex = selectedTab, edgePadding = 0.dp) {
                tabs.forEachIndexed { idx, label ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = { Text(label) }
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (selectedTab) {
                    0 -> {
                        val openReports = reports.count { it.status == "OPEN" }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            StatBox("Registered Warriors", users.size.toString(), Modifier.weight(1f))
                            StatBox("Pending PayPal Checks", pendingPayPalCount.toString(), Modifier.weight(1f))
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            StatBox("Active Ohana Posts", posts.size.toString(), Modifier.weight(1f))
                            StatBox("Open Safety Reports", openReports.toString(), Modifier.weight(1f))
                        }
                        SanctuaryCard {
                            Text("PayPal Billing Status", style = MaterialTheme.typography.titleSmall, color = DeepMagenta)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = if (settings.paymentsActive) {
                                    "PayPal billing is LIVE. Check the PayPal Queue tab whenever members submit their PayPal Transaction or Subscription IDs."
                                } else {
                                    "PayPal billing is not yet activated. Add your PayPal Subscription/Checkout URLs and toggle Live PayPal Checkout in the PayPal & AI tab."
                                },
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        SanctuaryCard {
                            Text("Privacy Guarantee", style = MaterialTheme.typography.titleSmall, color = DeepMagenta)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Private Healing Journals are cryptographically isolated by Firestore security rules—even Owner/Admin accounts cannot view member journal entries.",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }

                    1 -> {
                        val pending = billingRequests.filter { it.status == "PENDING" }
                        val resolved = billingRequests.filter { it.status != "PENDING" }

                        SanctuaryCard {
                            Text(
                                text = "Pending PayPal Verifications (${pending.size})",
                                style = MaterialTheme.typography.titleMedium,
                                color = DeepMagenta
                            )
                            Spacer(Modifier.height(6.dp))
                            if (pending.isEmpty()) {
                                Text(
                                    text = "No pending PayPal verifications right now.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                pending.forEach { req ->
                                    val reqTier = SubscriptionTier.fromRaw(req.requestedTier)
                                    var note by remember(req.id) { mutableStateOf("") }
                                    Surface(
                                        color = BlushPink,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 5.dp)
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Text(
                                                text = "${req.userDisplayName} • ${reqTier.label} ($${String.format(Locale.US, "%.2f", req.amountUsd)})",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = DeepMagenta,
                                                fontWeight = FontWeight.Bold
                                            )
                                            if (req.userEmail.isNotBlank()) {
                                                Text(req.userEmail, style = MaterialTheme.typography.bodySmall, color = Espresso)
                                            }
                                            Spacer(Modifier.height(4.dp))
                                            Text(
                                                text = "PayPal Reference: ${req.paypalReference}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = Espresso,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Spacer(Modifier.height(6.dp))
                                            OutlinedTextField(
                                                value = note,
                                                onValueChange = { note = it },
                                                label = { Text("Admin note (Optional)") },
                                                singleLine = true,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                            Spacer(Modifier.height(8.dp))
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Button(
                                                    onClick = { onApproveBillingRequest(req, note) },
                                                    colors = ButtonDefaults.buttonColors(containerColor = DeepMagenta),
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Text("Approve & Activate")
                                                }
                                                OutlinedButton(
                                                    onClick = { onDeclineBillingRequest(req, note) },
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Text("Decline")
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (resolved.isNotEmpty()) {
                            SanctuaryCard {
                                Text(
                                    text = "Processed PayPal History (${resolved.size})",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = DeepMagenta
                                )
                                Spacer(Modifier.height(6.dp))
                                resolved.take(15).forEach { req ->
                                    val reqTier = SubscriptionTier.fromRaw(req.requestedTier)
                                    val approved = req.status == "APPROVED"
                                    Surface(
                                        color = if (approved) SageSoft else MaterialTheme.colorScheme.errorContainer,
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 3.dp)
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    text = "${req.userDisplayName} • ${reqTier.label}",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = req.status,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (approved) SagePeace else MaterialTheme.colorScheme.error,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                            Text("PayPal Ref: ${req.paypalReference}", style = MaterialTheme.typography.bodySmall)
                                            if (req.adminNote.isNotBlank()) {
                                                Text("Note: ${req.adminNote}", style = MaterialTheme.typography.labelSmall)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    2 -> {
                        var courseTitle by remember { mutableStateOf("") }
                        var courseSubtitle by remember { mutableStateOf("") }
                        var courseDesc by remember { mutableStateOf("") }
                        var selectedTier by remember { mutableStateOf(SubscriptionTier.FREE_WARRIOR) }

                        SanctuaryCard {
                            Text("Publish New Academy Course", style = MaterialTheme.typography.titleMedium, color = DeepMagenta)
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = courseTitle,
                                onValueChange = { courseTitle = it },
                                label = { Text("Course Title") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = courseSubtitle,
                                onValueChange = { courseSubtitle = it },
                                label = { Text("Subtitle") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = courseDesc,
                                onValueChange = { courseDesc = it },
                                label = { Text("Description") },
                                minLines = 2,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(8.dp))
                            @OptIn(ExperimentalLayoutApi::class)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                SubscriptionTier.entries.forEach { t ->
                                    FilterChip(
                                        selected = selectedTier == t,
                                        onClick = { selectedTier = t },
                                        label = { Text(t.label, style = MaterialTheme.typography.labelSmall) }
                                    )
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Button(
                                onClick = {
                                    onCreateCourse(
                                        courseTitle,
                                        courseSubtitle,
                                        courseDesc,
                                        (remoteCourses.size + 5).toLong(),
                                        selectedTier,
                                        true
                                    )
                                    courseTitle = ""
                                    courseSubtitle = ""
                                    courseDesc = ""
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = DeepMagenta)
                            ) {
                                Text("Publish Course")
                            }
                        }

                        if (remoteCourses.isNotEmpty()) {
                            SanctuaryCard {
                                Text("Custom Courses (${remoteCourses.size})", style = MaterialTheme.typography.titleMedium, color = DeepMagenta)
                                Spacer(Modifier.height(6.dp))
                                remoteCourses.forEach { course ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(course.title, style = MaterialTheme.typography.titleSmall)
                                            Text(
                                                text = if (course.published) "Published" else "Draft / Hidden",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (course.published) HotPink else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        OutlinedButton(onClick = { onToggleCoursePublished(course) }) {
                                            Text(if (course.published) "Unpublish" else "Publish")
                                        }
                                    }
                                }
                            }
                        }

                        // Add lesson to any course
                        var targetCourseId by remember(remoteCourses) {
                            mutableStateOf(remoteCourses.firstOrNull()?.id ?: "course_1")
                        }
                        var lessonTitle by remember { mutableStateOf("") }
                        var lessonSummary by remember { mutableStateOf("") }
                        var lessonTeaching by remember { mutableStateOf("") }
                        var lessonVideo by remember { mutableStateOf("") }
                        var lessonWorksheet by remember { mutableStateOf("") }

                        SanctuaryCard {
                            Text("Add Lesson, Video Guide & Worksheet", style = MaterialTheme.typography.titleMedium, color = DeepMagenta)
                            Spacer(Modifier.height(6.dp))
                            @OptIn(ExperimentalLayoutApi::class)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                val coreCourses = listOf(
                                    "course_1" to "Course 1",
                                    "course_2" to "Course 2",
                                    "course_3" to "Course 3",
                                    "course_4" to "Course 4"
                                )
                                val allOptions = (coreCourses + remoteCourses.map { it.id to it.title.take(18) })
                                    .distinctBy { it.first }
                                allOptions.forEach { (cid, label) ->
                                    FilterChip(
                                        selected = targetCourseId == cid,
                                        onClick = { targetCourseId = cid },
                                        label = { Text(label, style = MaterialTheme.typography.labelSmall) }
                                    )
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            OutlinedTextField(value = lessonTitle, onValueChange = { lessonTitle = it }, label = { Text("Lesson Title") }, modifier = Modifier.fillMaxWidth())
                            Spacer(Modifier.height(6.dp))
                            OutlinedTextField(value = lessonVideo, onValueChange = { lessonVideo = it }, label = { Text("Video / Audio Guide Title") }, modifier = Modifier.fillMaxWidth())
                            Spacer(Modifier.height(6.dp))
                            OutlinedTextField(value = lessonSummary, onValueChange = { lessonSummary = it }, label = { Text("Short Summary") }, modifier = Modifier.fillMaxWidth())
                            Spacer(Modifier.height(6.dp))
                            OutlinedTextField(value = lessonTeaching, onValueChange = { lessonTeaching = it }, label = { Text("Lesson Teaching Content") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                            Spacer(Modifier.height(6.dp))
                            OutlinedTextField(value = lessonWorksheet, onValueChange = { lessonWorksheet = it }, label = { Text("Worksheet Exercise Prompt") }, modifier = Modifier.fillMaxWidth())
                            Spacer(Modifier.height(10.dp))
                            Button(
                                onClick = {
                                    onAddLesson(
                                        targetCourseId,
                                        lessonTitle,
                                        lessonSummary,
                                        lessonTeaching,
                                        lessonVideo,
                                        "Take 5 quiet minutes to apply this teaching today.",
                                        "What stood out most to your heart in this lesson?",
                                        lessonWorksheet.ifBlank { "Write 3 reflections from this lesson." },
                                        "Did you complete the reflection?",
                                        "Yes, I reflected gently",
                                        "I will revisit this later",
                                        "",
                                        0
                                    )
                                    lessonTitle = ""
                                    lessonSummary = ""
                                    lessonTeaching = ""
                                    lessonVideo = ""
                                    lessonWorksheet = ""
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Add Lesson to Course")
                            }
                        }
                    }

                    3 -> {
                        val openReports = reports.filter { it.status == "OPEN" }
                        SanctuaryCard {
                            Text("Reported Ohana Posts (${openReports.size} open)", style = MaterialTheme.typography.titleMedium, color = DeepMagenta)
                            Spacer(Modifier.height(8.dp))
                            if (openReports.isEmpty()) {
                                Text("All community reports are resolved.", style = MaterialTheme.typography.bodySmall)
                            } else {
                                openReports.forEach { rep ->
                                    Surface(
                                        color = BlushPink,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp)
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Text("Post ID: ${rep.postId}", style = MaterialTheme.typography.labelMedium)
                                            Text("Reason: ${rep.reason}", style = MaterialTheme.typography.bodySmall)
                                            Spacer(Modifier.height(6.dp))
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Button(onClick = { onHidePostAndResolve(rep.postId, rep.id) }) {
                                                    Text("Hide Post")
                                                }
                                                OutlinedButton(onClick = { onDismissReport(rep.id) }) {
                                                    Text("Dismiss Report")
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        SanctuaryCard {
                            Text("Active Ohana Feed (${posts.size})", style = MaterialTheme.typography.titleMedium, color = DeepMagenta)
                            Spacer(Modifier.height(6.dp))
                            if (posts.isEmpty()) {
                                Text("No active community posts right now.", style = MaterialTheme.typography.bodySmall)
                            } else {
                                posts.forEach { post ->
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(post.title, style = MaterialTheme.typography.titleSmall)
                                                Text(
                                                    text = "${post.authorDisplayName} • ${post.content.take(80)}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            Spacer(Modifier.width(8.dp))
                                            OutlinedButton(onClick = { onHidePostAndResolve(post.id, null) }) {
                                                Text("Hide")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    4 -> {
                        var plusPrice by remember(settings.warriorPlusMonthlyPrice) {
                            mutableStateOf(settings.warriorPlusMonthlyPrice.toString())
                        }
                        var elitePrice by remember(settings.warriorEliteMonthlyPrice) {
                            mutableStateOf(settings.warriorEliteMonthlyPrice.toString())
                        }
                        var paymentsActive by remember(settings.paymentsActive) {
                            mutableStateOf(settings.paymentsActive)
                        }
                        var paypalHandle by remember(settings.paypalBusinessHandle) {
                            mutableStateOf(settings.paypalBusinessHandle)
                        }
                        var paypalPlusUrl by remember(settings.paypalPlusCheckoutUrl) {
                            mutableStateOf(settings.paypalPlusCheckoutUrl)
                        }
                        var paypalEliteUrl by remember(settings.paypalEliteCheckoutUrl) {
                            mutableStateOf(settings.paypalEliteCheckoutUrl)
                        }
                        var paypalManageUrl by remember(settings.paypalManageUrl) {
                            mutableStateOf(settings.paypalManageUrl.ifBlank { AppSettings.DEFAULT_PAYPAL_MANAGE_URL })
                        }
                        var aiTone by remember(settings.aiSystemToneNote) {
                            mutableStateOf(settings.aiSystemToneNote)
                        }
                        var banner by remember(settings.dailyWelcomeBanner) {
                            mutableStateOf(settings.dailyWelcomeBanner)
                        }
                        val plusUrlInvalid = paypalPlusUrl.isNotBlank() && !PayPalUrlValidator.isValidPayPalHttpsUrl(paypalPlusUrl)
                        val eliteUrlInvalid = paypalEliteUrl.isNotBlank() && !PayPalUrlValidator.isValidPayPalHttpsUrl(paypalEliteUrl)
                        val manageUrlInvalid = paypalManageUrl.isNotBlank() && !PayPalUrlValidator.isValidPayPalHttpsUrl(paypalManageUrl)

                        SanctuaryCard {
                            Text("PayPal Billing & AI Configuration", style = MaterialTheme.typography.titleMedium, color = DeepMagenta)
                            Spacer(Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Enable Live PayPal Checkout", style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        text = "Allows members to launch your PayPal subscription links and submit receipt IDs.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = paymentsActive,
                                    onCheckedChange = { paymentsActive = it },
                                    modifier = Modifier.testTag("admin_paypal_active_switch")
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            OutlinedTextField(
                                value = paypalHandle,
                                onValueChange = { paypalHandle = it },
                                label = { Text("PayPal Business Email or @Handle") },
                                placeholder = { Text("e.g., godsredeemedwarrior@gmail.com or @RedeemedWarrior") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = paypalPlusUrl,
                                onValueChange = { paypalPlusUrl = it },
                                label = { Text("Warrior Plus PayPal Checkout / Plan URL") },
                                placeholder = { Text("https://www.paypal.com/webapps/billing/plans/subscribe?plan_id=...") },
                                isError = plusUrlInvalid,
                                supportingText = if (plusUrlInvalid) {
                                    { Text("Must start with https://www.paypal.com/ or https://paypal.me/") }
                                } else null,
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("admin_paypal_plus_url_input")
                            )
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = paypalEliteUrl,
                                onValueChange = { paypalEliteUrl = it },
                                label = { Text("Warrior Elite PayPal Checkout / Plan URL") },
                                placeholder = { Text("https://www.paypal.com/webapps/billing/plans/subscribe?plan_id=...") },
                                isError = eliteUrlInvalid,
                                supportingText = if (eliteUrlInvalid) {
                                    { Text("Must start with https://www.paypal.com/ or https://paypal.me/") }
                                } else null,
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("admin_paypal_elite_url_input")
                            )
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = paypalManageUrl,
                                onValueChange = { paypalManageUrl = it },
                                label = { Text("PayPal Manage / Cancel Subscription URL") },
                                isError = manageUrlInvalid,
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = plusPrice,
                                onValueChange = { plusPrice = it },
                                label = { Text("Warrior Plus Monthly Price (USD)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = elitePrice,
                                onValueChange = { elitePrice = it },
                                label = { Text("Warrior Elite Monthly Price (USD)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = banner,
                                onValueChange = { banner = it },
                                label = { Text("Sanctuary Daily Welcome Banner") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = aiTone,
                                onValueChange = { aiTone = it },
                                label = { Text("Warrior Within AI Tone Directive") },
                                minLines = 2,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(12.dp))
                            Button(
                                onClick = {
                                    onSaveSettings(
                                        plusPrice.toDoubleOrNull() ?: 19.99,
                                        elitePrice.toDoubleOrNull() ?: 49.99,
                                        paymentsActive,
                                        paypalHandle,
                                        paypalPlusUrl,
                                        paypalEliteUrl,
                                        paypalManageUrl,
                                        aiTone,
                                        banner
                                    )
                                },
                                enabled = !plusUrlInvalid && !eliteUrlInvalid && !manageUrlInvalid,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("save_owner_paypal_settings_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = DeepMagenta)
                            ) {
                                Text("Save PayPal & Owner Settings")
                            }
                        }
                    }

                    5 -> {
                        if (users.isEmpty()) {
                            SanctuaryCard {
                                Text("No registered warriors found yet.", style = MaterialTheme.typography.bodyMedium)
                            }
                        } else {
                            users.forEach { member ->
                                val currentTier = SubscriptionTier.fromRaw(member.subscriptionTier)
                                SanctuaryCard {
                                    Text(member.displayName, style = MaterialTheme.typography.titleSmall, color = DeepMagenta)
                                    Text(member.email.ifBlank { member.userId }, style = MaterialTheme.typography.bodySmall)
                                    Spacer(Modifier.height(8.dp))
                                    @OptIn(ExperimentalLayoutApi::class)
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        SubscriptionTier.entries.forEach { tier ->
                                            FilterChip(
                                                selected = currentTier == tier,
                                                onClick = { onUpdateUserTier(member.userId, tier) },
                                                label = { Text(tier.label, style = MaterialTheme.typography.labelSmall) }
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

@Composable
private fun StatBox(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = DeepMagenta,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
