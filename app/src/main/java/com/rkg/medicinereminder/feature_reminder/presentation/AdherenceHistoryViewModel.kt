package com.rkg.medicinereminder.feature_reminder.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

import com.rkg.medicinereminder.feature_reminder.domain.usecase.BuildDoseHistoryUseCase
import com.rkg.medicinereminder.feature_reminder.domain.usecase.GetDoseHistoryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import javax.inject.Inject

@HiltViewModel
class AdherenceHistoryViewModel @Inject constructor(
    getDoseHistory: GetDoseHistoryUseCase,
    private val buildDoseHistory: BuildDoseHistoryUseCase
) : ViewModel() {

    private data class Selection(val month: YearMonth, val date: LocalDate)

    private val selection = MutableStateFlow(Selection(YearMonth.now(), LocalDate.now()))

    /** The current time now and every minute after, so a dose turns Missed without reopening the screen. */
    private val minuteTicker: Flow<Long> = flow {
        while (true) {
            emit(System.currentTimeMillis())
            delay(TICK_MILLIS)
        }
    }

    val uiState: StateFlow<HistoryUiState> =
        combine(getDoseHistory(), minuteTicker, selection) { reminders, now, selected ->
            val zone = ZoneId.systemDefault()
            val days = buildDoseHistory(reminders, now, zone)
            val today = Instant.ofEpochMilli(now).atZone(zone).toLocalDate()
            val currentMonth = YearMonth.from(today)
            val earliestMonth = days.keys.minOrNull()?.let { YearMonth.from(it) } ?: currentMonth
            val inMonth = days.values.filter { YearMonth.from(it.date) == selected.month }

            HistoryUiState(
                isLoading = false,
                today = today,
                visibleMonth = selected.month,
                selectedDate = selected.date,
                days = days,
                monthTotals = MonthTotals(
                    taken = inMonth.sumOf { it.taken },
                    skipped = inMonth.sumOf { it.skipped },
                    missed = inMonth.sumOf { it.missed }
                ),
                canGoPrevious = selected.month.isAfter(earliestMonth),
                canGoNext = selected.month.isBefore(currentMonth)
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HistoryUiState())

    fun onSelectDate(date: LocalDate) = selection.update { it.copy(date = date) }

    fun onPreviousMonth() {
        if (uiState.value.canGoPrevious) selection.update { it.copy(month = it.month.minusMonths(1)) }
    }

    fun onNextMonth() {
        if (uiState.value.canGoNext) selection.update { it.copy(month = it.month.plusMonths(1)) }
    }

    fun onGoToToday() {
        selection.value = Selection(YearMonth.now(), LocalDate.now())
    }

    private companion object {
        const val TICK_MILLIS = 60_000L
    }
}