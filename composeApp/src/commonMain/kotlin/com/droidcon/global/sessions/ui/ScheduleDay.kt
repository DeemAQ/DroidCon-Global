package com.droidcon.global.sessions.ui

import com.droidcon.global.core.ui.util.toLocalDateTime
import com.droidcon.global.domain.model.Session
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone

data class ScheduleDay(
    val date: LocalDate,
    val sessions: List<Session>
)

fun List<Session>.groupByDay(timeZone: TimeZone): List<ScheduleDay> {
    val datedSessions = mapNotNull { session ->
        session.startTime.toLocalDateTime(timeZone)?.let { start -> start.date to session }
    }

    return datedSessions
        .groupBy(keySelector = { it.first }, valueTransform = { it.second })
        .map { (date, sessions) -> ScheduleDay(date = date, sessions = sessions) }
}
