package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AppSettings
import com.example.data.model.PayPalBillingRequest
import com.example.data.model.PayPalUrlValidator
import com.example.data.model.SubscriptionTier
import com.example.data.model.UserProfile
import com.example.ui.theme.BlushPink
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldSoft
import com.example.ui.theme.CrisisSupportBanner
import com.example.ui.theme.DeepMagenta
import com.example.ui.theme.Espresso
import com.example.ui.theme.GoldFiligreeDivider
import com.example.ui.theme.HotPink
import com.example.ui.theme.SagePeace
import com.example.ui.theme.SageSoft
import com.example.ui.theme.SanctuaryCard
import java.util.Locale

@Composable
fun ProfileSettingsScreen(
    profile: UserProfile?,
    appSettings: AppSettings,
    billingRequests: List<PayPalBillingRequest>,
    darkSanctuaryMode: Boolean,
    reminderWindow: String,
    isAdmin: Boolean,
    onSavePreferences: (
        displayName: String,
        focusAreas: List<String>,
        personalGoal: String,
        faithEnabled: Boolean,
        aiMemoryConsent: Boolean,
        notificationsEnabled: Boolean,
        onboardingCompleted: Boolean
    ) -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onSelectReminderWindow: (String) -> Unit,
    onSubmitPayPalVerification: (tier: SubscriptionTier, paypalReference: String, amountUsd: Double) -> Unit,
    onCancelBillingRequest: (requestId: String) -> Unit,
    onOpenPathwayEditor: () -> Unit,
    onOpenAdminDashboard: () -> Unit,
    onSignOut: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var displayName by remember(profile?.displayName) { mutableStateOf(profile?.displayName ?: "Warrior") }
    var personalGoal by remember(profile?.personalGoal) { mutableStateOf(profile?.personalGoal.orEmpty()) }
    var faithEnabled by remember(profile?.faithContentEnabled) { mutableStateOf(profile?.faithContentEnabled ?: true) }
    var aiMemoryConsent by remember(profile?.aiMemoryConsent) { mutableStateOf(profile?.aiMemoryConsent ?: true) }
    var notificationsEnabled by remember(profile?.notificationsEnabled) { mutableStateOf(profile?.notificationsEnabled ?: true) }
    var verifyTargetTier by remember { mutableStateOf<SubscriptionTier?>(null) }
    var browserLaunchMessage by remember { mutableStateOf<String?>(null) }

    val activeTier = SubscriptionTier.fromRaw(profile?.subscriptionTier)
    val reminderOptions = listOf("8:00 AM Morning Peace", "1:00 PM Midday Pause", "8:30 PM Evening Release")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.widthIn(max = 680.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Spacer(Modifier.width(6.dp))
                Column {
                    Text(
                        text = "PROFILE, PREFERENCES & TIERS",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = profile?.email.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            if (isAdmin) {
                SanctuaryCard(containerColor = ChampagneGoldSoft.copy(alpha = 0.7f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "OWNER & ADMIN STUDIO",
                                style = MaterialTheme.typography.labelMedium,
                                color = DeepMagenta,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Create courses, moderate Ohana, configure pricing & AI settings.",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = onOpenAdminDashboard,
                            colors = ButtonDefaults.buttonColors(containerColor = DeepMagenta),
                            modifier = Modifier.testTag("open_admin_dashboard_button")
                        ) {
                            Icon(Icons.Default.AdminPanelSettings, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Open")
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }

            SanctuaryCard {
                Text(
                    text = "SANCTUARY PROFILE",
                    style = MaterialTheme.typography.labelSmall,
                    color = HotPink,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = displayName,
                    onValueChange = { displayName = it },
                    label = { Text("Display Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = personalGoal,
                    onValueChange = { personalGoal = it },
                    label = { Text("Current Healing Goal") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onOpenPathwayEditor,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Edit Focus Areas (${profile?.focusAreas?.size ?: 0} selected)")
                }

                GoldFiligreeDivider()

                PreferenceSwitchRow(
                    title = "Faith & Scripture Content",
                    subtitle = "Include daily Bible verses and optional spiritual encouragement",
                    checked = faithEnabled,
                    onCheckedChange = { faithEnabled = it }
                )
                PreferenceSwitchRow(
                    title = "Save Warrior Within AI History",
                    subtitle = "Persist conversations privately to resume later",
                    checked = aiMemoryConsent,
                    onCheckedChange = { aiMemoryConsent = it }
                )
                PreferenceSwitchRow(
                    title = "Daily Progress Reminders",
                    subtitle = "Encouraging sanctuary check-in reminders",
                    checked = notificationsEnabled,
                    onCheckedChange = { notificationsEnabled = it }
                )
                if (notificationsEnabled) {
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        reminderOptions.forEach { win ->
                            OutlinedButton(
                                onClick = { onSelectReminderWindow(win) },
                                border = BorderStroke(
                                    1.dp,
                                    if (reminderWindow == win) DeepMagenta else ChampagneGold.copy(alpha = 0.4f)
                                ),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = win.substringBefore(" "),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (reminderWindow == win) DeepMagenta else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
                PreferenceSwitchRow(
                    title = "Evening Velvet Sanctuary Theme",
                    subtitle = "Switch between Warm Ivory and Velvet Dark Sanctuary",
                    checked = darkSanctuaryMode,
                    onCheckedChange = onToggleDarkMode
                )

                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = {
                        onSavePreferences(
                            displayName,
                            profile?.focusAreas.orEmpty(),
                            personalGoal,
                            faithEnabled,
                            aiMemoryConsent,
                            notificationsEnabled,
                            true
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("save_profile_preferences_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = DeepMagenta)
                ) {
                    Text("Save Preferences")
                }
            }

            Spacer(Modifier.height(14.dp))

            // Membership Tiers & PayPal Billing
            SanctuaryCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.WorkspacePremium, contentDescription = null, tint = ChampagneGold)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "PAYPAL MEMBERSHIP BILLING",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Surface(
                        color = BlushPink,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.Payments,
                                contentDescription = null,
                                tint = DeepMagenta,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "PayPal",
                                style = MaterialTheme.typography.labelSmall,
                                color = DeepMagenta,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Current Plan: ${activeTier.label}",
                    style = MaterialTheme.typography.titleSmall,
                    color = HotPink
                )
                if (appSettings.paypalBusinessHandle.isNotBlank()) {
                    Text(
                        text = "PayPal Merchant: ${appSettings.paypalBusinessHandle}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(8.dp))
                Surface(
                    color = ChampagneGoldSoft,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = if (appSettings.paymentsActive) {
                                "PayPal billing is active. Complete your PayPal checkout for Warrior Plus or Warrior Elite, then submit your PayPal Transaction or Subscription ID below for tier activation."
                            } else {
                                "PayPal is configured as the billing provider. The Center Owner must enable live PayPal checkout links in the Owner Studio before checkout opens."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = Espresso
                        )
                        if (isAdmin && !appSettings.paymentsActive) {
                            Spacer(Modifier.height(6.dp))
                            OutlinedButton(
                                onClick = onOpenAdminDashboard,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Configure PayPal Links in Owner Studio", color = DeepMagenta)
                            }
                        }
                    }
                }

                if (!browserLaunchMessage.isNullOrBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = browserLaunchMessage!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Spacer(Modifier.height(10.dp))

                SubscriptionTier.entries.forEach { tier ->
                    val tierPrice = when (tier) {
                        SubscriptionTier.FREE_WARRIOR -> 0.0
                        SubscriptionTier.WARRIOR_PLUS -> appSettings.warriorPlusMonthlyPrice
                        SubscriptionTier.WARRIOR_ELITE -> appSettings.warriorEliteMonthlyPrice
                    }
                    val priceText = when (tier) {
                        SubscriptionTier.FREE_WARRIOR -> "$0 / month"
                        else -> "$${String.format(Locale.US, "%.2f", tierPrice)} / month"
                    }
                    val checkoutUrl = when (tier) {
                        SubscriptionTier.FREE_WARRIOR -> ""
                        SubscriptionTier.WARRIOR_PLUS -> appSettings.paypalPlusCheckoutUrl.trim()
                        SubscriptionTier.WARRIOR_ELITE -> appSettings.paypalEliteCheckoutUrl.trim()
                    }
                    val canCheckoutPayPal = appSettings.paymentsActive &&
                        PayPalUrlValidator.isValidPayPalHttpsUrl(checkoutUrl)
                    val isCurrent = tier == activeTier
                    val pendingForTier = billingRequests.firstOrNull {
                        it.requestedTier == tier.name && it.status == "PENDING"
                    }

                    Surface(
                        color = if (isCurrent) BlushPink else MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(
                            1.dp,
                            if (isCurrent) DeepMagenta else ChampagneGold.copy(alpha = 0.4f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = tier.label,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (isCurrent) DeepMagenta else MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = priceText,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = HotPink,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = tier.tagline,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isCurrent) Espresso.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(6.dp))
                            tier.benefits.forEach { benefit ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.Check,
                                        contentDescription = null,
                                        tint = if (isCurrent) DeepMagenta else HotPink,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = benefit,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (isCurrent) Espresso else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }

                            if (tier != SubscriptionTier.FREE_WARRIOR && !isCurrent) {
                                Spacer(Modifier.height(10.dp))
                                if (pendingForTier != null) {
                                    Surface(
                                        color = ChampagneGoldSoft,
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "Verification Pending",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = DeepMagenta,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = "PayPal Ref: ${pendingForTier.paypalReference}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = Espresso
                                                )
                                            }
                                            TextButton(onClick = { onCancelBillingRequest(pendingForTier.id) }) {
                                                Text("Cancel", color = MaterialTheme.colorScheme.error)
                                            }
                                        }
                                    }
                                } else {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Button(
                                            onClick = {
                                                browserLaunchMessage = null
                                                try {
                                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(checkoutUrl))
                                                    context.startActivity(intent)
                                                } catch (_: Exception) {
                                                    browserLaunchMessage = "Could not open PayPal checkout in your browser."
                                                }
                                            },
                                            enabled = canCheckoutPayPal,
                                            colors = ButtonDefaults.buttonColors(containerColor = DeepMagenta),
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("paypal_checkout_${tier.name.lowercase()}")
                                        ) {
                                            Icon(
                                                Icons.AutoMirrored.Filled.OpenInNew,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = if (canCheckoutPayPal) "Pay with PayPal" else "Link Not Set",
                                                style = MaterialTheme.typography.labelMedium
                                            )
                                        }
                                        OutlinedButton(
                                            onClick = { verifyTargetTier = tier },
                                            enabled = appSettings.paymentsActive,
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("paypal_verify_${tier.name.lowercase()}")
                                        ) {
                                            Icon(
                                                Icons.Default.VerifiedUser,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(Modifier.width(4.dp))
                                            Text("Verify ID", style = MaterialTheme.typography.labelMedium)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Manage or cancel recurring PayPal billing
                val manageUrl = appSettings.paypalManageUrl.trim()
                    .ifBlank { AppSettings.DEFAULT_PAYPAL_MANAGE_URL }
                if (PayPalUrlValidator.isValidPayPalHttpsUrl(manageUrl)) {
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = {
                            browserLaunchMessage = null
                            try {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(manageUrl)))
                            } catch (_: Exception) {
                                browserLaunchMessage = "Could not open PayPal subscription portal."
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("manage_paypal_subscription_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Manage / Cancel Subscription in PayPal")
                    }
                }

                // User's recent PayPal billing history
                if (billingRequests.isNotEmpty()) {
                    GoldFiligreeDivider()
                    Text(
                        text = "RECENT PAYPAL SUBMISSIONS",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(6.dp))
                    billingRequests.take(5).forEach { req ->
                        val reqTier = SubscriptionTier.fromRaw(req.requestedTier)
                        val statusColor = when (req.status) {
                            "APPROVED" -> SagePeace
                            "DECLINED" -> MaterialTheme.colorScheme.error
                            else -> HotPink
                        }
                        val statusContainer = when (req.status) {
                            "APPROVED" -> SageSoft
                            "DECLINED" -> MaterialTheme.colorScheme.errorContainer
                            else -> BlushPink
                        }
                        Surface(
                            color = statusContainer.copy(alpha = 0.65f),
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
                                        text = "${reqTier.label} ($${String.format(Locale.US, "%.2f", req.amountUsd)})",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = req.status,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = statusColor,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = "PayPal ID: ${req.paypalReference}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                if (req.adminNote.isNotBlank()) {
                                    Text(
                                        text = "Note: ${req.adminNote}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            CrisisSupportBanner()
            Spacer(Modifier.height(14.dp))

            OutlinedButton(
                onClick = onSignOut,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("sign_out_button"),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error)
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.Logout,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
                Spacer(Modifier.width(8.dp))
                Text("Sign Out", color = MaterialTheme.colorScheme.error)
            }
            Spacer(Modifier.height(24.dp))
        }
    }

    val tierToVerify = verifyTargetTier
    if (tierToVerify != null) {
        var paypalReference by remember(tierToVerify) { mutableStateOf("") }
        val amountUsd = when (tierToVerify) {
            SubscriptionTier.WARRIOR_PLUS -> appSettings.warriorPlusMonthlyPrice
            SubscriptionTier.WARRIOR_ELITE -> appSettings.warriorEliteMonthlyPrice
            SubscriptionTier.FREE_WARRIOR -> 0.0
        }
        AlertDialog(
            onDismissRequest = { verifyTargetTier = null },
            title = { Text("Confirm PayPal Payment") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "After completing PayPal checkout for ${tierToVerify.label} ($${String.format(Locale.US, "%.2f", amountUsd)}/mo), paste your PayPal Transaction ID or Subscription ID (e.g., I-XXXX...) below so the owner can verify and activate your tier.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = paypalReference,
                        onValueChange = { paypalReference = it },
                        label = { Text("PayPal Transaction or Subscription ID") },
                        placeholder = { Text("e.g., I-1AB23456CD or 8XY9...") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("paypal_reference_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSubmitPayPalVerification(tierToVerify, paypalReference, amountUsd)
                        verifyTargetTier = null
                    },
                    enabled = paypalReference.trim().length >= 3,
                    colors = ButtonDefaults.buttonColors(containerColor = DeepMagenta),
                    modifier = Modifier.testTag("submit_paypal_verification_button")
                ) {
                    Text("Submit for Verification")
                }
            },
            dismissButton = {
                TextButton(onClick = { verifyTargetTier = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}
