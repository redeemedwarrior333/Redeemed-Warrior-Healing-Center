package com.example.ui.theme

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

fun sanctuaryHeroBrush(): Brush = Brush.linearGradient(
    colors = listOf(DeepMagentaDark, DeepMagenta, Color(0xFF9C165B))
)

fun champagneGoldBrush(): Brush = Brush.linearGradient(
    colors = listOf(ChampagneGold, ChampagneGoldLight, ChampagneGold)
)

@Composable
fun WarriorCrownCrest(
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    tint: Color = ChampagneGold
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        // Crown silhouette
        val crownPath = Path().apply {
            moveTo(w * 0.16f, h * 0.72f)
            lineTo(w * 0.12f, h * 0.34f)
            lineTo(w * 0.34f, h * 0.50f)
            lineTo(w * 0.50f, h * 0.18f)
            lineTo(w * 0.66f, h * 0.50f)
            lineTo(w * 0.88f, h * 0.34f)
            lineTo(w * 0.84f, h * 0.72f)
            close()
        }
        drawPath(
            path = crownPath,
            color = tint,
            style = Stroke(width = w * 0.065f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        // Crown base band
        drawLine(
            color = tint,
            start = Offset(w * 0.18f, h * 0.83f),
            end = Offset(w * 0.82f, h * 0.83f),
            strokeWidth = w * 0.065f,
            cap = StrokeCap.Round
        )
        // Subtle crown jewel dots
        drawCircle(color = HotPinkVibrant, radius = w * 0.045f, center = Offset(w * 0.50f, h * 0.16f))
        drawCircle(color = tint, radius = w * 0.035f, center = Offset(w * 0.12f, h * 0.31f))
        drawCircle(color = tint, radius = w * 0.035f, center = Offset(w * 0.88f, h * 0.31f))
    }
}

@Composable
fun GoldFiligreeDivider(
    modifier: Modifier = Modifier,
    showCrossAccent: Boolean = false
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(Color.Transparent, ChampagneGold.copy(alpha = 0.65f))
                    )
                )
        )
        Spacer(Modifier.width(12.dp))
        if (showCrossAccent) {
            Canvas(modifier = Modifier.size(16.dp)) {
                drawLine(
                    color = ChampagneGold,
                    start = Offset(size.width * 0.5f, 0f),
                    end = Offset(size.width * 0.5f, size.height),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = ChampagneGold,
                    start = Offset(size.width * 0.2f, size.height * 0.35f),
                    end = Offset(size.width * 0.8f, size.height * 0.35f),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        } else {
            Icon(
                imageVector = Icons.Default.Favorite,
                contentDescription = null,
                tint = ChampagneGold,
                modifier = Modifier.size(14.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(ChampagneGold.copy(alpha = 0.65f), Color.Transparent)
                    )
                )
        )
    }
}

@Composable
fun SanctuaryCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerLowest,
    borderColor: Color = ChampagneGold.copy(alpha = 0.45f),
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            content = content
        )
    }
}

@Composable
fun CrisisSupportBanner(
    modifier: Modifier = Modifier,
    onDismiss: (() -> Unit)? = null
) {
    val context = LocalContext.current
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("crisis_support_banner"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CrisisSoft),
        border = BorderStroke(1.5.dp, CrisisCrimson.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Shield,
                    contentDescription = "Immediate Safety Support",
                    tint = CrisisCrimson,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "You Are Not Alone — Immediate Support Is Available",
                    style = MaterialTheme.typography.titleSmall,
                    color = CrisisCrimson,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = "If you are in immediate physical danger, thinking about hurting yourself, or feeling unsafe, please reach out to trained professionals right now. This app is an educational wellness sanctuary and does not provide emergency monitoring or medical care.",
                style = MaterialTheme.typography.bodySmall,
                color = Espresso
            )
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:988"))
                        context.startActivity(intent)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("call_988_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = CrisisCrimson)
                ) {
                    Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Call/Text 988", style = MaterialTheme.typography.labelMedium)
                }
                OutlinedButton(
                    onClick = {
                        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:911"))
                        context.startActivity(intent)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("call_911_button"),
                    border = BorderStroke(1.dp, CrisisCrimson)
                ) {
                    Text(
                        "Call 911",
                        color = CrisisCrimson,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            OutlinedButton(
                onClick = {
                    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:18007997233"))
                    context.startActivity(intent)
                },
                modifier = Modifier.fillMaxWidth(),
                border = BorderStroke(1.dp, CrisisCrimson.copy(alpha = 0.5f))
            ) {
                Text(
                    "National Domestic Violence Hotline (1-800-799-7233)",
                    color = CrisisCrimson,
                    style = MaterialTheme.typography.labelSmall
                )
            }
            if (onDismiss != null) {
                Spacer(Modifier.height(4.dp))
                androidx.compose.material3.TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("I am safe right now — dismiss", color = EspressoMuted)
                }
            }
        }
    }
}
