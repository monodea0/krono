package com.example.krono.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.krono.ui.theme.KronoColors

@Composable
fun <T> CompactSegmentedPills(
    items: List<T>,
    selected: T,
    label: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(KronoColors.Card)
            .border(1.dp, KronoColors.Border.copy(alpha = 0.7f), CircleShape)
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        items.forEach { item ->
            val active = item == selected
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(if (active) KronoColors.GoldSoft else Color.Transparent)
                    .clickable { onSelect(item) }
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label(item),
                    fontSize = 11.sp,
                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                    color = if (active) KronoColors.GoldPale else KronoColors.TextSecondary
                )
            }
        }
    }
}

@Composable
fun TickMarkSlider(
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    tickCount: Int = 15,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxWidth().height(34.dp), contentAlignment = Alignment.Center) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(tickCount) { idx ->
                val tall = idx % 5 == 0
                Box(
                    modifier = Modifier
                        .width(1.5.dp)
                        .height(if (tall) 16.dp else 9.dp)
                        .background(if (tall) KronoColors.Gold.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.16f))
                )
            }
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = KronoColors.GoldLight,
                activeTrackColor = KronoColors.Gold,
                inactiveTrackColor = KronoColors.Border
            )
        )
    }
}

@Composable
fun ObsidianCard(
    modifier: Modifier = Modifier,
    borderColor: Color = KronoColors.Border,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(KronoColors.Card)
            .border(1.dp, borderColor, RoundedCornerShape(22.dp))
            .padding(16.dp),
        content = content
    )
}
