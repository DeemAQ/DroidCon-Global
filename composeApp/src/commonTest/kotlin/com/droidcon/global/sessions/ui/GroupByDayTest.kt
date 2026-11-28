package com.droidcon.global.sessions.ui

import com.droidcon.global.fakes.testSession
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.test.assertEquals

class GroupByDayTest {

    @Test
    fun sessionsOnTheSameDay_shareOneDayInOrder() {
        val morning = testSession(id = "1", startTime = "2026-07-19T09:00:00Z")
        val evening = testSession(id = "2", startTime = "2026-07-19T18:00:00Z")
        val nextDay = testSession(id = "3", startTime = "2026-07-20T08:00:00Z")

        val days = listOf(morning, evening, nextDay).groupByDay(TimeZone.UTC)

        assertEquals(
            listOf(
                ScheduleDay(date = LocalDate(2026, 7, 19), sessions = listOf(morning, evening)),
                ScheduleDay(date = LocalDate(2026, 7, 20), sessions = listOf(nextDay))
            ),
            days
        )
    }

    @Test
    fun sessionWithInvalidStartTime_isLeftOut() {
        val valid = testSession(id = "1", startTime = "2026-07-19T09:00:00Z")
        val invalid = testSession(id = "2", startTime = "Test")

        val days = listOf(valid, invalid).groupByDay(TimeZone.UTC)

        assertEquals(listOf(ScheduleDay(date = LocalDate(2026, 7, 19), sessions = listOf(valid))), days)
    }
}
