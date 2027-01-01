package com.example.krono.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.krono.data.KronoTab
import com.example.krono.state.KronoViewModel
import com.example.krono.ui.components.ClockStageOverlay
import com.example.krono.ui.screens.FocusScreen
import com.example.krono.ui.screens.ProfileScreen
import com.example.krono.ui.screens.SoundsScreen
import com.example.krono.ui.theme.KronoColors
import kotlinx.coroutines.delay

@Composable
fun KronoApp(vm: KronoViewModel = viewModel()) {
    val state by vm.state.collectAsState()
    val preset = vm.activePreset(state)

    // System back button / swipe-back rewinds layers instead of exiting the app
    BackHandler(enabled = state.clockStageOpen || state.calendarExpanded || state.activeTab != KronoTab.FOCUS) {
        when {
            state.clockStageOpen -> vm.closeClockStage()
            state.calendarExpanded -> vm.collapseCalendar()
            state.activeTab != KronoTab.FOCUS -> vm.selectTab(KronoTab.FOCUS)
        }
    }

    LaunchedEffect(state.toastMessage) {
        if (state.toastMessage != null) {
            delay(2400)
            vm.clearToast()
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(KronoColors.Bg)) {
        Crossfade(targetState = state.activeTab, label = "tab") { tab ->
            when (tab) {
                KronoTab.FOCUS -> FocusScreen(state, vm)
                KronoTab.SOUNDS -> SoundsScreen(state, vm)
                KronoTab.PROFILE -> ProfileScreen(state, vm)
            }
        }

        // Bottom fade gradient so floating pill nav never clashes with scrolling content
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(98.dp)
                .background(Brush.verticalGradient(listOf(Color.Transparent, KronoColors.Bg.copy(alpha = 0.88f), KronoColors.Bg)))
        )

        // Floating Bottom Pill Navigation (3 tabs: Focus, Sounds, Profile)
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 16.dp)
                .clip(CircleShape)
                .background(Color(0xE61C1B17))
                .border(1.dp, Color.White.copy(alpha = 0.12f), CircleShape)
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PillNavIcon(Icons.Rounded.Timer, state.activeTab == KronoTab.FOCUS) { vm.selectTab(KronoTab.FOCUS) }
            PillNavIcon(Icons.Rounded.CloudQueue, state.activeTab == KronoTab.SOUNDS) { vm.selectTab(KronoTab.SOUNDS) }
            PillNavIcon(Icons.Rounded.Person, state.activeTab == KronoTab.PROFILE) { vm.selectTab(KronoTab.PROFILE) }
        }

        // Toast Pill
        state.toastMessage?.let { msg ->
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 86.dp)
                    .clip(CircleShape)
                    .background(KronoColors.CardElevated)
                    .border(1.dp, KronoColors.Gold.copy(alpha = 0.55f), CircleShape)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(msg, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = KronoColors.GoldPale)
            }
        }

        // Full-Screen Animated Expanding Clock Stage
        ClockStageOverlay(
            state = state,
            presetTitle = preset.name,
            presetMeta = "${preset.workMin}m work · ${preset.breakMin}m break",
            onClose = { vm.closeClockStage() },
            onToggleRun = { vm.toggleTimerRun() },
            onReset = { vm.resetTimer() },
            onSkipOrCoffee = { vm.handleSkipOrCoffee() },
            onToggleAmbient = { vm.toggleAmbientAudio() }
        )
    }
}

@Composable
private fun PillNavIcon(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(width = 48.dp, height = 40.dp)
            .clip(CircleShape)
            .background(if (selected) KronoColors.GoldSoft else Color.Transparent)
            .border(1.dp, if (selected) KronoColors.Gold.copy(alpha = 0.5f) else Color.Transparent, CircleShape)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = if (selected) KronoColors.GoldPale else KronoColors.TextSecondary,
            modifier = Modifier.size(21.dp)
        )
    }
}
