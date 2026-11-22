package com.rkg.medicinereminder.feature_reminder.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rkg.medicinereminder.feature_reminder.domain.model.DaySummary
import com.rkg.medicinereminder.feature_reminder.domain.model.DoseStatus
import com.rkg.medicinereminder.feature_reminder.domain.model.HistoryDose
import com.rkg.medicinereminder.ui.theme.BackgroundSoft
import com.rkg.medicinereminder.ui.theme.ErrorSoft
import com.rkg.medicinereminder.ui.theme.MedicinereminderTheme
import com.rkg.medicinereminder.ui.theme.SkippedAmber
import com.rkg.medicinereminder.ui.theme.SurfaceCard
import com.rkg.medicinereminder.ui.theme.SurfaceCardBorder
import com.rkg.medicinereminder.ui.theme.TealPrimary
import com.rkg.medicinereminder.ui.theme.TealPrimaryLight
import com.rkg.medicinereminder.ui.theme.TextPrimary
import com.rkg.medicinereminder.ui.theme.TextSecondary
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.format.TextStyle as DateTextStyle
import java.time.temporal.WeekFields
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdherenceHistoryScreen(viewModel: AdherenceHistoryViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = BackgroundSoft,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "History",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                },
                actions = {
                    TextButton(onClick = viewModel::onGoToToday) {
                        Text("Today", color = TealPrimary, fontWeight = FontWeight.SemiBold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BackgroundSoft,
                    titleContentColor = TextPrimary
                )
            )
        }
    ) { padding ->
        HistoryContent(
            state = state,
            onSelectDate = viewModel::onSelectDate,
            onPreviousMonth = viewModel::onPreviousMonth,
            onNextMonth = viewModel::onNextMonth,
            modifier = Modifier.padding(padding)
        )
    }
}

@Composable
fun HistoryContent(
    state: HistoryUiState,
    onSelectDate: (LocalDate) -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    modifier: Modifier = Modifier
) {
    val locale = Locale.getDefault()
    val firstDayOfWeek = remember(locale) { WeekFields.of(locale).firstDayOfWeek }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceCard),
            border = BorderStroke(1.dp, SurfaceCardBorder)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                MonthHeader(
                    month = state.visibleMonth,
                    locale = locale,
                    canGoPrevious = state.canGoPrevious,
                    canGoNext = state.canGoNext,
                    onPrevious = onPreviousMonth,
                    onNext = onNextMonth
                )
                Spacer(Modifier.height(8.dp))
                WeekdayLabels(firstDayOfWeek, locale)
                Spacer(Modifier.height(4.dp))
                MonthGrid(state, firstDayOfWeek, onSelectDate)
                Spacer(Modifier.height(12.dp))
                Legend()
            }
        }

        MonthTotalsCard(state.monthTotals)
        DayDetails(state, locale)
    }
}

@Composable
private fun MonthHeader(
    month: YearMonth,
    locale: Locale,
    canGoPrevious: Boolean,
    canGoNext: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit
) {
    val title = remember(month, locale) {
        month.format(DateTimeFormatter.ofPattern("MMMM yyyy", locale)) }
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onPrevious, enabled = canGoPrevious) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous month")
        }
        Text(
            text = title,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            color = TextPrimary
        )
        IconButton(onClick = onNext, enabled = canGoNext) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next month")
        }
    }
}

@Composable
private fun WeekdayLabels(firstDayOfWeek: DayOfWeek, locale: Locale) {
    Row(Modifier.fillMaxWidth()) {
        for (offset in 0..6) {
            Text(
                text = firstDayOfWeek.plus(offset.toLong()).getDisplayName(DateTextStyle.SHORT, locale),
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.labelLarge,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun MonthGrid(
    state: HistoryUiState,
    firstDayOfWeek: DayOfWeek,
    onSelectDate: (LocalDate) -> Unit
) {
    val month = state.visibleMonth
    val leadingBlanks = (month.atDay(1).dayOfWeek.value - firstDayOfWeek.value + 7) % 7
    val rows = (leadingBlanks + month.lengthOfMonth() + 6) / 7

    Column {
        for (row in 0 until rows) {
            Row(Modifier.fillMaxWidth()) {
                for (column in 0..6) {
                    val dayOfMonth = row * 7 + column - leadingBlanks + 1
                    Box(
                        modifier = Modifier.weight(1f).aspectRatio(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        if (dayOfMonth in 1..month.lengthOfMonth()) {
                            val date = month.atDay(dayOfMonth)
                            DayCell(
                                date = date,
                                summary = state.days[date],
                                isToday = date == state.today,
                                isSelected = date == state.selectedDate,
                                onClick = { onSelectDate(date) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DayCell(
    date: LocalDate,
    summary: DaySummary?,
    isToday: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(12.dp)
    val description = remember(date, summary) { describeDay(date, summary) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(2.dp)
            .clip(shape)
            .background(if (isSelected) TealPrimaryLight else Color.Transparent)
            .then(
                if (isSelected || isToday) {
                    Modifier.border(if (isSelected) 2.dp else 1.dp, TealPrimary, shape)
                } else {
                    Modifier
                }
            )
            .clickable(onClickLabel = "Show doses for this day", onClick = onClick)
            .clearAndSetSemantics { contentDescription = description },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = date.dayOfMonth.toString(),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
            color = TextPrimary
        )
        Spacer(Modifier.height(3.dp))
        DotsRow(summary)
    }
}

@Composable
private fun DotsRow(summary: DaySummary?) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        modifier = Modifier.height(7.dp)
    ) {
        if (summary != null) {
            if (summary.taken > 0) Dot(TealPrimary)
            if (summary.skipped > 0) Dot(SkippedAmber)
            if (summary.missed > 0) Dot(ErrorSoft)
            if (summary.upcoming > 0) Dot(TextSecondary, hollow = true)
        }
    }
}

@Composable
private fun Dot(color: Color, hollow: Boolean = false) {
    Box(
        Modifier
            .size(7.dp)
            .clip(CircleShape)
            .then(if (hollow) Modifier.border(1.5.dp, color, CircleShape) else Modifier.background(color))
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Legend() {
    // FlowRow wraps onto a second line when the user has a large system font.
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        LegendItem("Taken", TealPrimary)
        LegendItem("Skipped", SkippedAmber)
        LegendItem("Missed", ErrorSoft)
        LegendItem("Upcoming", TextSecondary, hollow = true)
    }
}

@Composable
private fun LegendItem(label: String, color: Color, hollow: Boolean = false) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Dot(color, hollow)
        Spacer(Modifier.width(6.dp))
        Text(label, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
    }
}

@Composable
private fun MonthTotalsCard(totals: MonthTotals) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        border = BorderStroke(1.dp, SurfaceCardBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "Month summary",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth()) {
                TotalCell(totals.taken, "Taken", TealPrimary, Modifier.weight(1f))
                TotalCell(totals.skipped, "Skipped", SkippedAmber, Modifier.weight(1f))
                TotalCell(totals.missed, "Missed", ErrorSoft, Modifier.weight(1f))
            }
            totals.takenPercent?.let { percent ->
                Spacer(Modifier.height(8.dp))
                Text(
                    "$percent% of finished doses were taken",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
private fun TotalCell(count: Int, label: String, color: Color, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            count.toString(),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = color
        )
        Text(label, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
    }
}

@Composable
private fun DayDetails(state: HistoryUiState, locale: Locale) {
    val date = state.selectedDate
    // After paging to another month the old selection is out of view, so show a hint instead.
    val isInVisibleMonth = YearMonth.from(date) == state.visibleMonth

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        border = BorderStroke(1.dp, SurfaceCardBorder)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (!isInVisibleMonth) {
                Text(
                    "Tap a day to see its doses.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextSecondary
                )
            } else {
                val title = remember(date, locale) {
                    date.format(DateTimeFormatter.ofPattern("EEEE, d MMMM", locale))
                }
                Text(
                    title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )
                val doses = state.days[date]?.doses.orEmpty()
                if (doses.isEmpty()) {
                    Text(
                        "No doses on this day.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextSecondary
                    )
                } else {
                    doses.forEach { dose -> DoseRow(dose) }
                }
            }
        }
    }
}

@Composable
private fun DoseRow(dose: HistoryDose) {
    val time = remember(dose.scheduledTimeMillis) {
        Instant.ofEpochMilli(dose.scheduledTimeMillis)
            .atZone(ZoneId.systemDefault())
            .toLocalTime()
            .format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT))
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            time,
            modifier = Modifier.widthIn(min = 84.dp).padding(end = 12.dp),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )
        Column(Modifier.weight(1f)) {
            Text(
                dose.medicineName,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
            if (dose.dosage.isNotBlank()) {
                Text(dose.dosage, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            }
        }
        StatusPill(dose.status)
    }
}

@Composable
private fun StatusPill(status: DoseStatus) {
    val color = statusColor(status)
    Text(
        text = statusLabel(status),
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.SemiBold,
        color = color,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.12f))
            .padding(horizontal = 12.dp, vertical = 6.dp)
    )
}

private fun statusLabel(status: DoseStatus): String = when (status) {
    DoseStatus.TAKEN -> "Taken"
    DoseStatus.SKIPPED -> "Skipped"
    DoseStatus.MISSED -> "Missed"
    DoseStatus.SNOOZED -> "Snoozed"
    DoseStatus.PENDING -> "Upcoming"
}

private fun statusColor(status: DoseStatus): Color = when (status) {
    DoseStatus.TAKEN -> TealPrimary
    DoseStatus.SKIPPED -> SkippedAmber
    DoseStatus.MISSED -> ErrorSoft
    DoseStatus.SNOOZED, DoseStatus.PENDING -> TextSecondary
}

/** What a screen reader says for a day cell, for example "5 November 2026, 2 taken, 1 missed". */
private fun describeDay(date: LocalDate, summary: DaySummary?): String {
    val day = date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG))
    if (summary == null) return "$day, no doses"
    val parts = buildList {
        if (summary.taken > 0) add("${summary.taken} taken")
        if (summary.skipped > 0) add("${summary.skipped} skipped")
        if (summary.missed > 0) add("${summary.missed} missed")
        if (summary.upcoming > 0) add("${summary.upcoming} upcoming")
    }
    return "$day, ${parts.joinToString(", ")}"
}

@Preview(showBackground = true)
@Composable
private fun HistoryPreview() {
    val zone = ZoneId.systemDefault()
    val today = LocalDate.now()

    fun dose(id: Long, daysAgo: Long, hour: Int, status: DoseStatus) = HistoryDose(
        id = id,
        medicineName = "Paracetamol",
        dosage = "500mg",
        scheduledTimeMillis = today.minusDays(daysAgo).atTime(hour, 0).atZone(zone).toInstant().toEpochMilli(),
        status = status
    )

    val days = listOf(
        dose(1, 0, 8, DoseStatus.TAKEN), dose(2, 0, 20, DoseStatus.PENDING),
        dose(3, 1, 8, DoseStatus.TAKEN), dose(4, 1, 20, DoseStatus.SKIPPED),
        dose(5, 2, 8, DoseStatus.MISSED), dose(6, 2, 20, DoseStatus.TAKEN)
    )
        .groupBy { Instant.ofEpochMilli(it.scheduledTimeMillis).atZone(zone).toLocalDate() }
        .mapValues { (date, doses) -> DaySummary(date, doses) }

    MedicinereminderTheme {
        HistoryContent(
            state = HistoryUiState(
                isLoading = false,
                days = days,
                monthTotals = MonthTotals(taken = 3, skipped = 1, missed = 1),
                canGoPrevious = true
            ),
            onSelectDate = {},
            onPreviousMonth = {},
            onNextMonth = {}
        )
    }
}