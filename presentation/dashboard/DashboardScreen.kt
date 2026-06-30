package com.svasya.presentation.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.svasya.domain.model.HealthData
import com.svasya.domain.model.MedSummary
import com.svasya.domain.model.MoodEntry
import com.svasya.presentation.components.*
import com.svasya.presentation.theme.SvasyaColors
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel = hiltViewModel(),
    onNavigateToMeds: () -> Unit = {},
    onNavigateToDoctors: () -> Unit = {},
    onNavigateToJournal: () -> Unit = {},
    onNavigateToProfile: () -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val aiInsight by viewModel.aiInsight.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = SvasyaColors.Background,
        bottomBar = {
            SvasyaBottomNav(
                onMeds = onNavigateToMeds,
                onDoctors = onNavigateToDoctors,
                onJournal = onNavigateToJournal,
                onProfile = onNavigateToProfile,
            )
        },
    ) { innerPadding ->
        when (val state = uiState) {
            is DashboardUiState.Loading -> LoadingScreen(innerPadding)
            is DashboardUiState.Error   -> ErrorScreen(state.message, innerPadding)
            is DashboardUiState.Success -> DashboardContent(
                state       = state.data,
                insight     = aiInsight?.text,
                onMoodPick  = viewModel::onMoodSelected,
                padding     = innerPadding,
            )
        }
    }
}

// ── Content ───────────────────────────────────────────────────────────────
@Composable
private fun DashboardContent(
    state: DashboardState,
    insight: String?,
    onMoodPick: (Int) -> Unit,
    padding: PaddingValues,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        DashboardHeader(name = "Arjun") // TODO: inject from user session

        if (insight != null) {
            AiInsightBanner(text = insight)
        }

        HealthMetricsGrid(health = state.health, meds = state.meds)

        MoodSection(currentMood = state.mood, onMoodPick = onMoodPick)

        WeeklyStepsSection(health = state.health)

        Spacer(Modifier.height(8.dp))
    }
}

// ── Header ────────────────────────────────────────────────────────────────
@Composable
private fun DashboardHeader(name: String) {
    val greeting = remember {
        when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
            in 0..11  -> "Good morning"
            in 12..16 -> "Good afternoon"
            else      -> "Good evening"
        }
    }
    val dateStr = remember {
        SimpleDateFormat("EEEE, d MMM", Locale.getDefault()).format(Date())
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = "$greeting, ",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = SvasyaColors.TextPrimary,
                )
                Text(
                    text = name,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = SvasyaColors.Primary,
                )
                Text("👋", fontSize = 22.sp)
            }
            Text(
                text = "$dateStr · Saharanpur", // TODO: inject from LocationRepository
                fontSize = 13.sp,
                color = SvasyaColors.TextMuted,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(top = 2.dp),
            )
        }

        // Avatar
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(SvasyaColors.Primary),
        ) {
            Text(
                text = name.first().toString(),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = SvasyaColors.TextPrimary,
            )
        }
    }
}

// ── 2×2 metric grid ───────────────────────────────────────────────────────
@Composable
private fun HealthMetricsGrid(health: HealthData, meds: MedSummary) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MetricCard(
                icon  = "👣",
                value = "%,d".format(health.steps),
                label = "Steps today",
                accent = SvasyaColors.PrimaryText,
                modifier = Modifier.weight(1f),
            )
            MetricCard(
                icon  = "🌙",
                value = "${health.sleepHours}h ${health.sleepMinutes}m",
                label = "Sleep last night",
                accent = SvasyaColors.PurpleAccent,
                modifier = Modifier.weight(1f),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MetricCard(
                icon  = "🫀",
                value = health.heartRateBpm.toString(),
                unit  = "bpm",
                label = "Heart rate",
                accent = SvasyaColors.OrangeAccent,
                modifier = Modifier.weight(1f),
            )
            MetricCard(
                icon  = "💊",
                value = "${meds.takenToday}/${meds.totalToday}",
                label = "Meds taken",
                accent = SvasyaColors.AmberAccent,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

// ── Mood ──────────────────────────────────────────────────────────────────
@Composable
private fun MoodSection(currentMood: MoodEntry?, onMoodPick: (Int) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(
            "Mood today",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = SvasyaColors.TextPrimary,
            letterSpacing = (-0.3).sp,
        )
        MoodSelector(
            selected = currentMood?.level,
            onMoodSelected = onMoodPick,
        )
    }
}

// ── Weekly steps ──────────────────────────────────────────────────────────
@Composable
private fun WeeklyStepsSection(health: HealthData) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(
            "Weekly steps",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = SvasyaColors.TextPrimary,
            letterSpacing = (-0.3).sp,
        )
        WeeklyStepsChart(
            days = health.weeklySteps.map { it.dayLabel to it.steps },
            todayIndex = Calendar.getInstance().get(Calendar.DAY_OF_WEEK) - 2, // Mon=0
        )
    }
}

// ── Bottom nav ────────────────────────────────────────────────────────────
@Composable
private fun SvasyaBottomNav(
    onMeds: () -> Unit,
    onDoctors: () -> Unit,
    onJournal: () -> Unit,
    onProfile: () -> Unit,
) {
    NavigationBar(
        containerColor = SvasyaColors.Background,
        tonalElevation = 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            .background(SvasyaColors.Background),
    ) {
        val items = listOf(
            Triple("🏠", "Home",    null          as (() -> Unit)?),
            Triple("💊", "Meds",    onMeds),
            Triple("🩺", "Doctors", onDoctors),
            Triple("📓", "Journal", onJournal),
            Triple("🤖", "Profile", onProfile),
        )
        items.forEach { (icon, label, action) ->
            NavigationBarItem(
                selected = action == null,     // Home is active
                onClick  = { action?.invoke() },
                icon     = { Text(icon, fontSize = 20.sp) },
                label    = {
                    Text(
                        label,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.4.sp,
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor       = SvasyaColors.Primary,
                    selectedTextColor       = SvasyaColors.Primary,
                    indicatorColor          = SvasyaColors.Primary.copy(alpha = 0.15f),
                    unselectedIconColor     = SvasyaColors.TextMuted,
                    unselectedTextColor     = SvasyaColors.TextMuted,
                ),
            )
        }
    }
}

// ── Loading / Error placeholders ──────────────────────────────────────────
@Composable
private fun LoadingScreen(padding: PaddingValues) {
    Box(
        Modifier.fillMaxSize().padding(padding),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator(color = SvasyaColors.Primary)
    }
}

@Composable
private fun ErrorScreen(message: String, padding: PaddingValues) {
    Box(
        Modifier.fillMaxSize().padding(padding),
        contentAlignment = Alignment.Center,
    ) {
        Text("Error: $message", color = SvasyaColors.OrangeAccent)
    }
}
