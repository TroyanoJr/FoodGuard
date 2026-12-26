package com.troyadev.foodguard.ui.screens

import androidx.compose.ui.res.stringResource
import com.troyadev.foodguard.R
import com.troyadev.foodguard.data.model.ChartValues
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.troyadev.foodguard.data.model.BusinessDates
import com.troyadev.foodguard.data.model.CategoryWaste
import com.troyadev.foodguard.data.model.Statistics
import com.troyadev.foodguard.data.model.Week
import com.troyadev.foodguard.ui.components.ErrorState
import com.troyadev.foodguard.ui.components.LoadingState
import com.troyadev.foodguard.ui.theme.ErrorRed
import com.troyadev.foodguard.ui.theme.OutlineBorder
import com.troyadev.foodguard.ui.theme.PrimaryGreen
import com.troyadev.foodguard.ui.theme.PrimaryText
import com.troyadev.foodguard.ui.theme.SecondaryGreen
import com.troyadev.foodguard.ui.theme.SecondaryText
import com.troyadev.foodguard.ui.theme.SurfaceWhite
import com.troyadev.foodguard.viewmodel.LoadState
import java.util.Locale

@Composable
fun StatisticsScreen(
    statisticsState: LoadState<Statistics>,
    currentMonth: String,
    revision: Long,
    onLoadStatistics: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(revision) { onLoadStatistics(currentMonth) }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Text(
                text = stringResource(R.string.fg_ui_051),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = PrimaryText
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Month Selector Bar
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = {
                        onLoadStatistics(BusinessDates.shiftMonth(currentMonth, -1))
                    }, enabled = currentMonth > "1900-01") {
                        Icon(Icons.Default.ChevronLeft, contentDescription = stringResource(R.string.fg_ui_052), tint = PrimaryGreen)
                    }

                    Text(
                        text = currentMonth,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = PrimaryText
                        )
                    )

                    IconButton(
                        onClick = {
                            val nextMonth = BusinessDates.shiftMonth(currentMonth, 1)
                            if (nextMonth <= BusinessDates.month()) {
                                onLoadStatistics(nextMonth)
                            }
                        },
                        enabled = currentMonth < BusinessDates.month()
                    ) {
                        Icon(
                            Icons.Default.ChevronRight,
                            contentDescription = stringResource(R.string.fg_ui_053),
                            tint = if (currentMonth < BusinessDates.month()) PrimaryGreen else SecondaryText
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            when (statisticsState) {
                is LoadState.Loading -> LoadingState()
                is LoadState.Error -> ErrorState(
                    message = statisticsState.failure.zh,
                    onRetry = { onLoadStatistics(currentMonth) }
                )
                is LoadState.Data -> {
                    val stats = statisticsState.value
                    if (stats.month == currentMonth) StatisticsContent(statistics = stats) else LoadingState()
                }
                is LoadState.Idle -> Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun StatisticsContent(statistics: Statistics) {
    // Summary Cards (Utilization & Financial Loss)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = stringResource(R.string.fg_ui_054),
                    style = MaterialTheme.typography.bodySmall.copy(color = SecondaryText)
                )
                Spacer(modifier = Modifier.height(4.dp))
                // F06: Null percentage displays dash
                val utilStr = ChartValues.percentageLabel(statistics.utilizationRate)
                Text(
                    text = utilStr,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = PrimaryGreen
                    )
                )
            }
        }

        Card(
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = stringResource(R.string.fg_ui_055),
                    style = MaterialTheme.typography.bodySmall.copy(color = SecondaryText)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "¥ ${statistics.totalLoss.toPlainString()}",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = ErrorRed
                    )
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(20.dp))

    // Donut Chart Card (Batch Counts)
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = stringResource(R.string.fg_ui_056),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = PrimaryText
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            val total = statistics.consumedCount + statistics.wastedCount
            if (total == 0L) {
                Text(
                    text = stringResource(R.string.fg_ui_057),
                    style = MaterialTheme.typography.bodyMedium.copy(color = SecondaryText),
                    modifier = Modifier.align(Alignment.CenterHorizontally).padding(16.dp)
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    DonutChart(
                        consumed = statistics.consumedCount,
                        wasted = statistics.wastedCount,
                        modifier = Modifier.size(120.dp)
                    )

                    Column {
                        LegendItem(color = PrimaryGreen, label = stringResource(R.string.fg_ui_058), count = "${statistics.consumedCount}")
                        Spacer(modifier = Modifier.height(8.dp))
                        LegendItem(color = ErrorRed, label = stringResource(R.string.fg_ui_059), count = "${statistics.wastedCount}")
                    }
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(20.dp))

    // Weekly Trend Bar Chart
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = stringResource(R.string.fg_ui_060),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = PrimaryText
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (statistics.weeklyTrend.isEmpty()) {
                Text(
                    text = stringResource(R.string.fg_ui_061),
                    style = MaterialTheme.typography.bodyMedium.copy(color = SecondaryText)
                )
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    LegendItem(PrimaryGreen, stringResource(R.string.fg_ui_062), "")
                    LegendItem(ErrorRed, stringResource(R.string.fg_ui_063), "")
                }
                Spacer(Modifier.height(8.dp))
                WeeklyTrendBarChart(
                    weeks = statistics.weeklyTrend,
                    modifier = Modifier
                        .fillMaxWidth()
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(20.dp))

    // Waste by Category Card
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = stringResource(R.string.fg_ui_064),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = PrimaryText
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (statistics.wasteByCategory.isEmpty()) {
                Text(
                    text = stringResource(R.string.fg_ui_065),
                    style = MaterialTheme.typography.bodyMedium.copy(color = PrimaryGreen)
                )
            } else {
                statistics.wasteByCategory.forEach { catWaste ->
                    CategoryWasteItem(catWaste = catWaste)
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

// F06: Donut arc geometry inside bounds, no zero-value arcs
@Composable
private fun DonutChart(
    consumed: Long,
    wasted: Long,
    modifier: Modifier = Modifier
) {
    val total = consumed + wasted
    if (total == 0L) return

    val consumedAngle = ChartValues.consumedSweep(consumed, wasted)
    val wastedAngle = 360f - consumedAngle

    Canvas(modifier = modifier) {
        val strokeWidthPx = 20.dp.toPx()
        val topLeftOffset = Offset(strokeWidthPx / 2f, strokeWidthPx / 2f)
        val arcSize = Size(size.width - strokeWidthPx, size.height - strokeWidthPx)

        if (consumed > 0L) {
            drawArc(
                color = PrimaryGreen,
                startAngle = -90f,
                sweepAngle = consumedAngle,
                useCenter = false,
                topLeft = topLeftOffset,
                size = arcSize,
                style = Stroke(width = strokeWidthPx)
            )
        }

        if (wasted > 0L) {
            drawArc(
                color = ErrorRed,
                startAngle = -90f + consumedAngle,
                sweepAngle = wastedAngle,
                useCenter = false,
                topLeft = topLeftOffset,
                size = arcSize,
                style = Stroke(width = strokeWidthPx)
            )
        }
    }
}

@Composable
private fun LegendItem(color: Color, label: String, count: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "$label: ",
            style = MaterialTheme.typography.bodyMedium.copy(color = SecondaryText)
        )
        Text(
            text = count,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Bold,
                color = PrimaryText
            )
        )
    }
}

// F06: Zero count produces zero height mark
@Composable
private fun WeeklyTrendBarChart(
    weeks: List<Week>,
    modifier: Modifier = Modifier
) {
    val maxVal = weeks.maxOfOrNull { maxOf(it.consumedCount, it.wastedCount) }?.coerceAtLeast(1) ?: 1

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.Bottom
    ) {
        weeks.forEach { week ->
            val weekDescription = stringResource(R.string.fg_ui_066 , week.week, week.consumedCount, week.wastedCount)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f).semantics(mergeDescendants = true) {
                    contentDescription = weekDescription
                }
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.Bottom,
                    modifier = Modifier.height(120.dp)
                ) {
                    // Consumed bar: 0 count produces 0 height ratio
                    val consumedRatio = ChartValues.countRatio(week.consumedCount, maxVal)
                    if (consumedRatio > 0f) {
                        Box(
                            modifier = Modifier
                                .width(12.dp)
                                .fillMaxHeight(consumedRatio)
                                .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                .background(PrimaryGreen)
                        )
                    } else {
                        Spacer(modifier = Modifier.width(12.dp))
                    }

                    // Wasted bar: 0 count produces 0 height ratio
                    val wastedRatio = ChartValues.countRatio(week.wastedCount, maxVal)
                    if (wastedRatio > 0f) {
                        Box(
                            modifier = Modifier
                                .width(12.dp)
                                .fillMaxHeight(wastedRatio)
                                .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                .background(ErrorRed)
                        )
                    } else {
                        Spacer(modifier = Modifier.width(12.dp))
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = stringResource(R.string.fg_ui_067 , week.week),
                    style = MaterialTheme.typography.labelSmall.copy(color = SecondaryText)
                )
            }
        }
    }
}

// F06: Null percentage displays dash —, zero progress produces 0 width
@Composable
private fun CategoryWasteItem(catWaste: CategoryWaste) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = catWaste.category.zh,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = PrimaryText
                )
            )
            val pctText = ChartValues.percentageLabel(catWaste.percentage)
            Text(
                text = "¥ ${catWaste.loss.toPlainString()} ($pctText)",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = ErrorRed
                )
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        val progress = ChartValues.percentageRatio(catWaste.percentage)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(OutlineBorder)
        ) {
            if (progress > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(progress)
                        .clip(RoundedCornerShape(4.dp))
                        .background(ErrorRed)
                )
            }
        }
    }
}

