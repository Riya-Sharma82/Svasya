package com.svasya.presentation.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.svasya.presentation.theme.SvasyaColors

// ── Metric card ───────────────────────────────────────────────────────────
@Composable
fun MetricCard(
    icon: String,
    value: String,
    unit: String? = null,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(accent.copy(alpha = 0.10f))
            .border(1.dp, accent.copy(alpha = 0.20f), RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(icon, fontSize = 22.sp)

        Row(verticalAlignment = Alignment.Baseline, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = value,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = accent,
                letterSpacing = (-0.5).sp,
            )
            if (unit != null) {
                Text(unit, fontSize = 13.sp, color = accent.copy(alpha = 0.7f), fontWeight = FontWeight.Medium)
            }
        }

        Text(
            text = label,
            fontSize = 12.sp,
            color = SvasyaColors.TextMuted,
            fontWeight = FontWeight.Medium,
            letterSpacing = 0.5.sp,
        )
    }
}

// ── Mood selector ─────────────────────────────────────────────────────────
private val MOODS = listOf("😞", "😐", "🙂", "😊", "😁")

@Composable
fun MoodSelector(
    selected: Int?,
    onMoodSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        MOODS.forEachIndexed { index, emoji ->
            val isSelected = selected == index
            val scale by animateFloatAsState(
                targetValue = if (isSelected) 1.2f else 1f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                label = "mood_scale_$index",
            )

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(
                        if (isSelected) SvasyaColors.Primary.copy(alpha = 0.15f)
                        else Color.Transparent
                    )
                    .border(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) SvasyaColors.Primary else SvasyaColors.Divider,
                        shape = CircleShape,
                    )
                    .clickable { onMoodSelected(index) },
            ) {
                Text(
                    text = emoji,
                    fontSize = (22 * scale).sp,
                )
            }
        }
    }
}

// ── Weekly steps bar chart ────────────────────────────────────────────────
@Composable
fun WeeklyStepsChart(
    days: List<Pair<String, Int>>,   // label → steps
    todayIndex: Int,
    modifier: Modifier = Modifier,
) {
    val maxSteps = days.maxOfOrNull { it.second }?.coerceAtLeast(1) ?: 1

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        days.forEachIndexed { i, (label, steps) ->
            val fraction by animateFloatAsState(
                targetValue = steps / maxSteps.toFloat(),
                animationSpec = tween(durationMillis = 800, delayMillis = i * 60, easing = EaseOutBack),
                label = "bar_$i",
            )
            val isHigh = steps >= maxSteps * 0.8f
            val isToday = i == todayIndex

            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp),
                    contentAlignment = Alignment.BottomCenter,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(fraction)
                            .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                            .background(
                                when {
                                    isHigh -> SvasyaColors.Primary
                                    else   -> SvasyaColors.Surface
                                }
                            )
                            .then(
                                if (isToday) Modifier.border(
                                    1.5.dp,
                                    SvasyaColors.Primary,
                                    RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp),
                                ) else Modifier
                            ),
                    )
                }
                Text(
                    text = label,
                    fontSize = 11.sp,
                    color = SvasyaColors.TextMuted,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

// ── AI Insight banner ─────────────────────────────────────────────────────
@Composable
fun AiInsightBanner(text: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(
                androidx.compose.ui.graphics.Brush.horizontalGradient(
                    listOf(SvasyaColors.PrimaryDim, SvasyaColors.PurpleDim)
                )
            )
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("✦", fontSize = 22.sp)
        Text(
            text = "AI insight: $text",
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = SvasyaColors.TextPrimary,
            lineHeight = 20.sp,
        )
    }
}
