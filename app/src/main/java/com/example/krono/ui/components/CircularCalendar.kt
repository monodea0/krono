package com.example.krono.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.krono.data.DayActivity
import com.example.krono.ui.theme.KronoColors
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun CustomShieldIcon(
    size: Dp = 12.dp,
    tint: Color = KronoColors.Sage
) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val shield = Path().apply {
            moveTo(w * 0.5f, h * 0.1f)
            lineTo(w * 0.18f, h * 0.24f)
            lineTo(w * 0.18f, h * 0.50f)
            cubicTo(w * 0.18f, h * 0.72f, w * 0.34f, h * 0.87f, w * 0.5f, h * 0.93f)
            cubicTo(w * 0.66f, h * 0.87f, w * 0.82f, h * 0.72f, w * 0.82f, h * 0.50f)
            lineTo(w * 0.82f, h * 0.24f)
            close()
        }
        drawPath(shield, color = tint.copy(alpha = 0.22f))
        drawPath(shield, color = tint, style = Stroke(width = w * 0.09f))
        val check = Path().apply {
            moveTo(w * 0.37f, h * 0.52f)
            lineTo(w * 0.46f, h * 0.62f)
            lineTo(w * 0.64f, h * 0.42f)
        }
        drawPath(check, color = tint, style = Stroke(width = w * 0.09f, cap = StrokeCap.Round))
    }
}

@Composable
fun ExpandableCircularCalendar(
    history: Map<LocalDate, DayActivity>,
    expanded: Boolean,
    selectedDay: LocalDate?,
    isProtectedRest: (LocalDate) -> Boolean,
    onToggleExpand: () -> Unit,
    onSelectDay: (LocalDate) -> Unit
) {
    val today = LocalDate.now()
    val month = YearMonth.from(today)
    val todayMins = history[today]?.minutes ?: 0
    val mon = today.with(DayOfWeek.MONDAY)
    val dayLetters = listOf("M", "T", "W", "T", "F", "S", "S")

    ObsidianCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("ACTIVITY", fontSize = 10.sp, letterSpacing = 1.2.sp, fontWeight = FontWeight.SemiBold, color = KronoColors.TextSecondary)
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (todayMins > 0) KronoColors.GoldSoft else KronoColors.CardElevated)
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = if (todayMins > 0) "${todayMins}m Today" else "Focus Day",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (todayMins > 0) KronoColors.GoldPale else KronoColors.TextSecondary
                        )
                    }
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "${month.month.getDisplayName(TextStyle.FULL, Locale.getDefault())} ${month.year}",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = KronoColors.TextPrimary
                )
            }
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(KronoColors.CardElevated)
                    .border(1.dp, KronoColors.Border, RoundedCornerShape(12.dp))
                    .clickable { onToggleExpand() }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(if (expanded) "Hide" else "Expand", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = KronoColors.TextPrimary)
                Icon(
                    imageVector = if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                    contentDescription = null,
                    tint = KronoColors.TextSecondary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        // Weekly Strip with Circular Progress Rings
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            for (i in 0..6) {
                val d = mon.plusDays(i.toLong())
                val mins = history[d]?.minutes ?: 0
                val rest = isProtectedRest(d)
                val pct = (mins / 150f).coerceIn(0f, 1f)
                val isToday = d == today

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickable { onSelectDay(d) }
                ) {
                    Text(
                        dayLetters[i],
                        fontSize = 10.sp,
                        fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium,
                        color = if (isToday) KronoColors.GoldPale else KronoColors.TextSecondary
                    )
                    Spacer(Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(if (mins > 0) KronoColors.Gold.copy(alpha = 0.08f + pct * 0.2f) else KronoColors.Surface900),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawArc(
                                color = KronoColors.Border,
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(width = 2.6.dp.toPx())
                            )
                            if (pct > 0f) {
                                drawArc(
                                    color = if (mins >= 120) KronoColors.GoldLight else KronoColors.Gold,
                                    startAngle = -90f,
                                    sweepAngle = pct * 360f,
                                    useCenter = false,
                                    style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
                                )
                            } else if (rest) {
                                drawArc(
                                    color = KronoColors.Sage.copy(alpha = 0.45f),
                                    startAngle = 0f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = Stroke(width = 1.6.dp.toPx())
                                )
                            }
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                d.dayOfMonth.toString(),
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = KronoColors.TextPrimary
                            )
                            if (rest && mins == 0) CustomShieldIcon(size = 9.dp)
                        }
                    }
                    Spacer(Modifier.height(3.dp))
                    Text(
                        if (mins > 0) "${mins}m" else "",
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        color = KronoColors.GoldPale
                    )
                }
            }
        }

        // Expandable Full Month Flat Circular Grid
        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(),
            exit = shrinkVertically()
        ) {
            Column(modifier = Modifier.padding(top = 14.dp)) {
                val firstDay = month.atDay(1)
                val offset = firstDay.dayOfWeek.value - 1
                val totalDays = month.lengthOfMonth()
                val cells = offset + totalDays
                val rows = (cells + 6) / 7

                for (r in 0 until rows) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        for (c in 0..6) {
                            val idx = r * 7 + c - offset
                            if (idx in 0 until totalDays) {
                                val d = month.atDay(idx + 1)
                                val mins = history[d]?.minutes ?: 0
                                val rest = isProtectedRest(d)
                                val isToday = d == today
                                val fill = when {
                                    mins >= 150 -> KronoColors.Gold
                                    mins >= 90 -> KronoColors.Gold.copy(alpha = 0.72f)
                                    mins >= 45 -> KronoColors.Gold.copy(alpha = 0.42f)
                                    mins > 0 -> KronoColors.Gold.copy(alpha = 0.20f)
                                    rest -> KronoColors.CardElevated
                                    else -> KronoColors.Surface900
                                }
                                val textCol = if (mins >= 90) KronoColors.Bg else KronoColors.TextPrimary
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .clip(CircleShape)
                                        .background(fill)
                                        .border(
                                            width = if (isToday) 2.dp else 1.dp,
                                            color = if (isToday) KronoColors.GoldLight else if (rest && mins == 0) KronoColors.Sage.copy(alpha = 0.4f) else KronoColors.BorderSoft,
                                            shape = CircleShape
                                        )
                                        .clickable { onSelectDay(d) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            d.dayOfMonth.toString(),
                                            fontSize = 11.sp,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = if (isToday || mins >= 90) FontWeight.Bold else FontWeight.Medium,
                                            color = textCol
                                        )
                                        if (rest && mins == 0) CustomShieldIcon(size = 8.dp)
                                    }
                                }
                            } else {
                                Spacer(Modifier.weight(1f).aspectRatio(1f))
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text("Less", fontSize = 10.sp, color = KronoColors.TextSecondary)
                        listOf(0.0f, 0.25f, 0.5f, 0.75f, 1.0f).forEach { alpha ->
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(if (alpha == 0f) KronoColors.CardElevated else KronoColors.Gold.copy(alpha = alpha))
                            )
                        }
                        Text("More", fontSize = 10.sp, color = KronoColors.TextSecondary)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        CustomShieldIcon(size = 12.dp)
                        Text("Protected rest", fontSize = 10.sp, color = KronoColors.TextSecondary)
                    }
                }
            }
        }

        // Selected day breakdown strip
        selectedDay?.let { d ->
            val act = history[d] ?: DayActivity()
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(KronoColors.Surface900)
                    .border(1.dp, KronoColors.BorderSoft, RoundedCornerShape(14.dp))
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("${d.month.name.take(3)} ${d.dayOfMonth}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Text("${act.minutes}m · ${act.sessions} session${if (act.sessions == 1) "" else "s"}", fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = KronoColors.GoldPale)
            }
        }
    }
}
