package com.droidcon.global.core.ui.util

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.format
import kotlinx.datetime.format.DayOfWeekNames
import kotlinx.datetime.format.MonthNames
import kotlinx.datetime.format.Padding
import kotlinx.datetime.format.char
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

private val dayHeaderFormat = LocalDate.Format {
    dayOfWeek(DayOfWeekNames.ENGLISH_ABBREVIATED)
    chars(", ")
    monthName(MonthNames.ENGLISH_ABBREVIATED)
    char(' ')
    day(padding = Padding.NONE)
}

private val fullDateFormat = LocalDate.Format {
    dayOfWeek(DayOfWeekNames.ENGLISH_FULL)
    chars(", ")
    monthName(MonthNames.ENGLISH_FULL)
    char(' ')
    day(padding = Padding.NONE)
    chars(", ")
    year()
}

private val timeFormat = LocalDateTime.Format {
    hour()
    char(':')
    minute()
}

private val dateTimeFormat = LocalDateTime.Format {
    monthName(MonthNames.ENGLISH_ABBREVIATED)
    char(' ')
    day(padding = Padding.NONE)
    chars(", ")
    hour()
    char(':')
    minute()
}

fun String.toLocalDateTime(timeZone: TimeZone = TimeZone.currentSystemDefault()): LocalDateTime? {
    return Instant.parseOrNull(this)?.toLocalDateTime(timeZone)
}

fun LocalDate.formatDayHeader(): String = format(dayHeaderFormat)

fun LocalDate.formatFullDate(): String = format(fullDateFormat)

fun LocalDateTime.formatTime(): String = format(timeFormat)

fun LocalDateTime.formatEndTime(start: LocalDateTime): String {
    return if (date == start.date) format(timeFormat) else format(dateTimeFormat)
}
