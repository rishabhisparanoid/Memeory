package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.ChartSpec
import com.example.data.model.CurrentAffair
import com.example.ui.theme.AmberWarm
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.IvoryAccent
import com.example.ui.theme.RoseHighlight
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.TealChart

@Composable
fun ChartCard(
    chartSpec: ChartSpec,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    var playAnim by remember(chartSpec.title) { mutableStateOf(false) }
    LaunchedEffect(chartSpec.title) { playAnim = true }
    val animProgress by animateFloatAsState(
        targetValue = if (playAnim) 1f else 0f,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "chartAnim"
    )

    Surface(
        color = Color(0xFF0A0A0D),
        shape = RoundedCornerShape(18.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = chartSpec.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = chartSpec.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "DATA GRAPH",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            when (chartSpec) {
                is ChartSpec.BarSeries -> BarSeriesChart(
                    spec = chartSpec,
                    progress = animProgress,
                    heightDp = if (compact) 115 else 155
                )
                is ChartSpec.TrendLine -> TrendLineChart(
                    spec = chartSpec,
                    progress = animProgress,
                    heightDp = if (compact) 115 else 155
                )
                is ChartSpec.DonutSplit -> DonutSplitChart(
                    spec = chartSpec,
                    progress = animProgress,
                    compact = compact
                )
            }
        }
    }
}

@Composable
private fun BarSeriesChart(
    spec: ChartSpec.BarSeries,
    progress: Float,
    heightDp: Int,
) {
    val maxVal = (spec.bars.maxOfOrNull { it.value } ?: 1f).coerceAtLeast(1f)
    val primaryColor = MaterialTheme.colorScheme.primary
    val highlightColor = SaffronGold
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)

    Column(modifier = Modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(heightDp.dp)
        ) {
            val chartHeight = size.height
            val chartWidth = size.width
            val stepCount = 3
            for (i in 0..stepCount) {
                val y = chartHeight * (i.toFloat() / stepCount)
                drawLine(
                    color = gridColor,
                    start = Offset(0f, y),
                    end = Offset(chartWidth, y),
                    strokeWidth = 1.dp.toPx()
                )
            }

            val count = spec.bars.size.coerceAtLeast(1)
            val slotWidth = chartWidth / count
            val barWidth = (slotWidth * 0.54f).coerceAtMost(42.dp.toPx())

            spec.bars.forEachIndexed { idx, bar ->
                val ratio = (bar.value / maxVal).coerceIn(0f, 1f) * progress
                val barHeight = (chartHeight - 10.dp.toPx()) * ratio
                val left = idx * slotWidth + (slotWidth - barWidth) / 2f
                val top = chartHeight - barHeight
                val color = if (bar.highlight) highlightColor else primaryColor

                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(color, color.copy(alpha = 0.72f))
                    ),
                    topLeft = Offset(left, top),
                    size = Size(barWidth, barHeight),
                    cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            spec.bars.forEach { bar ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${formatNumber(bar.value)}${spec.unit}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (bar.highlight) SaffronGold else MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = bar.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun TrendLineChart(
    spec: ChartSpec.TrendLine,
    progress: Float,
    heightDp: Int,
) {
    val allVals = spec.points.map { it.value } + listOfNotNull(spec.targetValue)
    val minVal = ((allVals.minOrNull() ?: 0f) * 0.85f)
    val maxVal = ((allVals.maxOrNull() ?: 10f) * 1.1f).coerceAtLeast(minVal + 1f)
    val span = (maxVal - minVal).coerceAtLeast(1f)

    val lineColor = TealChart
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
    val targetColor = EmeraldAccent

    Column(modifier = Modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(heightDp.dp)
        ) {
            val w = size.width
            val h = size.height
            val padY = 12.dp.toPx()
            val usableH = h - padY * 2

            for (i in 0..2) {
                val y = padY + usableH * (i / 2f)
                drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 1.dp.toPx())
            }

            spec.targetValue?.let { tv ->
                val normY = 1f - ((tv - minVal) / span).coerceIn(0f, 1f)
                val targetY = padY + usableH * normY
                drawLine(
                    color = targetColor,
                    start = Offset(0f, targetY),
                    end = Offset(w, targetY),
                    strokeWidth = 2.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                )
            }

            if (spec.points.size >= 2) {
                val stepX = w / (spec.points.size - 1).coerceAtLeast(1)
                val coords = spec.points.mapIndexed { idx, pt ->
                    val x = idx * stepX
                    val normY = 1f - ((pt.value - minVal) / span).coerceIn(0f, 1f)
                    val y = padY + usableH * normY
                    Offset(x, y)
                }

                val path = Path().apply {
                    moveTo(coords.first().x, coords.first().y)
                    for (i in 1 until coords.size) {
                        val prev = coords[i - 1]
                        val curr = coords[i]
                        val cx = (prev.x + curr.x) / 2f
                        cubicTo(cx, prev.y, cx, curr.y, curr.x, curr.y)
                    }
                }

                val fillPath = Path().apply {
                    addPath(path)
                    lineTo(coords.last().x, h)
                    lineTo(coords.first().x, h)
                    close()
                }

                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(lineColor.copy(alpha = 0.28f * progress), Color.Transparent)
                    )
                )

                drawPath(
                    path = path,
                    color = lineColor,
                    style = Stroke(
                        width = 3.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )

                coords.forEach { pt ->
                    drawCircle(
                        color = Color.White,
                        radius = 5.5.dp.toPx() * progress,
                        center = pt
                    )
                    drawCircle(
                        color = lineColor,
                        radius = 3.5.dp.toPx() * progress,
                        center = pt
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            spec.points.forEach { pt ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${formatNumber(pt.value)}${spec.unit}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = TealChart
                    )
                    Text(
                        text = pt.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        spec.targetLabel?.let { label ->
            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .width(16.dp)
                        .height(3.dp)
                        .background(EmeraldAccent, RoundedCornerShape(2.dp))
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = EmeraldAccent
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DonutSplitChart(
    spec: ChartSpec.DonutSplit,
    progress: Float,
    compact: Boolean,
) {
    val palette = listOf(SaffronGold, EmeraldAccent, IvoryAccent, TealChart)
    val total = spec.slices.sumOf { it.value.toDouble() }.toFloat().coerceAtLeast(1f)
    val diameter = if (compact) 104.dp else 132.dp

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier.size(diameter),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeWidth = (if (compact) 18.dp else 22.dp).toPx()
                var startAngle = -90f
                spec.slices.forEach { slice ->
                    val sweep = (slice.value / total) * 360f * progress
                    val color = palette[slice.colorIndex % palette.size]
                    drawArc(
                        color = color,
                        startAngle = startAngle,
                        sweepAngle = (sweep - 3f).coerceAtLeast(1f),
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                    )
                    startAngle += sweep
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                val topSlice = spec.slices.maxByOrNull { it.value }
                Text(
                    text = "${formatNumber(topSlice?.value ?: 0f)}${spec.unit}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = topSlice?.label ?: "",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        FlowRow(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            spec.slices.forEach { slice ->
                val color = palette[slice.colorIndex % palette.size]
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(color)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${slice.label} ${formatNumber(slice.value)}${spec.unit}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
fun GsPaperProgressChart(
    readIds: Set<String>,
    affairs: List<CurrentAffair>,
    modifier: Modifier = Modifier,
) {
    val papers = listOf("Easy", "Intermediate", "Hard")
    val paperColors = listOf(EmeraldAccent, SaffronGold, RoseHighlight)

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        papers.forEachIndexed { idx, paper ->
            val total = affairs.count { it.paper.equals(paper, ignoreCase = true) }.coerceAtLeast(1)
            val done = affairs.count { it.paper.equals(paper, ignoreCase = true) && it.id in readIds }
            val frac = (done.toFloat() / total.toFloat()).coerceIn(0f, 1f)
            val barColor = paperColors[idx]

            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = paper,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = barColor
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(frac.coerceAtLeast(0.08f))
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(barColor)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "$done/$total",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

private fun formatNumber(value: Float): String {
    return if (value % 1f == 0f) value.toInt().toString() else String.format("%.1f", value)
}
