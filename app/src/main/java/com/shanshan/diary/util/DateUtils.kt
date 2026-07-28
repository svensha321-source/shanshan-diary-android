package com.shanshan.diary.util

import com.shanshan.diary.data.ProfileEntity
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters

data class PregnancyProgress(
    val weeks: Long,
    val days: Long,
    val remainingDays: Long,
    val totalDays: Long,
) {
    val label: String get() = "孕 $weeks 周 + $days 天"
}

fun ProfileEntity.progress(date: LocalDate = LocalDate.now()): PregnancyProgress {
    val due = LocalDate.ofEpochDay(dueDateEpochDay)
    val start = lastPeriodEpochDay?.let(LocalDate::ofEpochDay) ?: due.minusDays(280)
    val elapsed = ChronoUnit.DAYS.between(start, date).coerceAtLeast(0)
    return PregnancyProgress(
        weeks = elapsed / 7,
        days = elapsed % 7,
        remainingDays = ChronoUnit.DAYS.between(date, due).coerceAtLeast(0),
        totalDays = elapsed,
    )
}

fun Long.toLocalDateTime(): LocalDateTime =
    Instant.ofEpochMilli(this).atZone(ZoneId.systemDefault()).toLocalDateTime()

fun LocalDateTime.toEpochMillis(): Long =
    atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

fun LocalDate.atStartEpochMillis(): Long = atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()

fun LocalDate.monthGrid(): List<LocalDate> {
    val first = withDayOfMonth(1)
    val start = first.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY))
    return List(42) { start.plusDays(it.toLong()) }
}

val MonthFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy年M月")
val DateFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("M月d日")
val FullDateFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy年M月d日")
val DateTimeTextFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("M月d日 HH:mm")
val TimeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")
