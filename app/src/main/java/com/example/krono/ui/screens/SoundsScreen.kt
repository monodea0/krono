package com.example.krono.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.krono.data.KronoCatalog
import com.example.krono.state.KronoUiState
import com.example.krono.state.KronoViewModel
import com.example.krono.state.formatClock
import com.example.krono.ui.components.ObsidianCard
import com.example.krono.ui.components.TickMarkSlider
import com.example.krono.ui.theme.KronoColors

@Composable
fun SoundsScreen(state: KronoUiState, vm: KronoViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(horizontal = 18.dp)
            .padding(top = 18.dp, bottom = 128.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column {
            Text("Sounds", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = KronoColors.TextPrimary)
            Text("Ambient sleep, rain & deep-focus mixer", fontSize = 13.sp, color = KronoColors.TextSecondary)
        }

        // Master Player
        ObsidianCard {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(KronoColors.Gold)
                            .clickable { vm.toggleAmbientAudio() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            if (state.audioPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = "Play/Pause",
                            tint = KronoColors.Bg,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Column {
                        Text(state.activeMixName, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text(
                            if (state.audioPlaying) "Playing live synthesized mix" else "Tap play to blend channels",
                            fontSize = 11.sp,
                            color = KronoColors.TextSecondary
                        )
                    }
                }
                if (state.sleepSecondsLeft > 0) {
                    Text(formatClock(state.sleepSecondsLeft), fontSize = 12.sp, fontFamily = FontFamily.Monospace, color = KronoColors.GoldPale)
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Master Volume", fontSize = 11.sp, color = KronoColors.TextSecondary)
                Text("${(state.masterVolume * 100).toInt()}%", fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = KronoColors.GoldPale)
            }
            TickMarkSlider(
                value = state.masterVolume,
                valueRange = 0f..1f,
                onValueChange = { vm.setMasterVolume(it) }
            )
            // Sleep Timer Chips
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                listOf(0, 15, 30, 45, 60).forEach { m ->
                    val active = state.sleepMinutesSelected == m
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (active) KronoColors.GoldSoft else KronoColors.Surface900)
                            .border(1.dp, if (active) KronoColors.Gold else KronoColors.Border, RoundedCornerShape(10.dp))
                            .clickable { vm.setSleepTimer(m) }
                            .padding(vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(if (m == 0) "Off" else "${m}m", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = if (active) KronoColors.GoldPale else KronoColors.TextSecondary)
                    }
                }
            }
        }

        // Scene Presets
        Text("SOUNDSCAPES", fontSize = 10.sp, letterSpacing = 1.2.sp, fontWeight = FontWeight.SemiBold, color = KronoColors.TextSecondary)
        KronoCatalog.soundPresets.chunked(2).forEach { row ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { preset ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(KronoColors.Card)
                            .border(1.dp, KronoColors.Border, RoundedCornerShape(16.dp))
                            .clickable { vm.applySoundPreset(preset) }
                            .padding(14.dp)
                    ) {
                        Text(preset.name, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // Mixer Channels
        Text("MIXER CHANNELS", fontSize = 10.sp, letterSpacing = 1.2.sp, fontWeight = FontWeight.SemiBold, color = KronoColors.TextSecondary)
        KronoCatalog.soundChannels.forEach { ch ->
            val vol = state.mixerVolumes[ch.id] ?: 0f
            ObsidianCard(borderColor = if (vol > 0f) KronoColors.Gold.copy(alpha = 0.4f) else KronoColors.Border) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text(ch.name, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Text(ch.description, fontSize = 10.sp, color = KronoColors.TextSecondary)
                    }
                    Text("${(vol * 100).toInt()}%", fontSize = 12.sp, fontFamily = FontFamily.Monospace, color = if (vol > 0f) KronoColors.GoldPale else KronoColors.TextSecondary)
                }
                TickMarkSlider(
                    value = vol,
                    valueRange = 0f..1f,
                    onValueChange = { vm.setChannelVolume(ch.id, it) },
                    tickCount = 11
                )
            }
        }
    }
}
