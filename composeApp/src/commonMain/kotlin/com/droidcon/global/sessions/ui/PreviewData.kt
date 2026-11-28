package com.droidcon.global.sessions.ui

import com.droidcon.global.domain.model.Session
import com.droidcon.global.domain.model.SessionDetails
import com.droidcon.global.domain.model.Speaker

internal val previewSessions: List<Session> = listOf(
    previewSession(id = "1", startTime = "2026-07-19T09:00:00Z", endTime = "2026-07-19T10:00:00Z"),
    previewSession(id = "2", startTime = "2026-07-19T11:00:00Z", endTime = "2026-07-19T12:00:00Z"),
    previewSession(id = "3", startTime = "2026-07-20T09:30:00Z", endTime = "2026-07-20T10:30:00Z")
)

internal val previewSpeaker: Speaker = Speaker(
    id = "1",
    name = "Test",
    bio = "Test",
    avatar = "",
    company = "Test",
    sessionId = "1"
)

internal val previewSessionDetails: SessionDetails = SessionDetails(
    session = previewSessions.first(),
    speaker = previewSpeaker
)

private fun previewSession(id: String, startTime: String, endTime: String): Session {
    return Session(
        id = id,
        title = "Test",
        description = "Test",
        startTime = startTime,
        endTime = endTime,
        room = "Test",
        speakerId = "Test",
        isServiceSession = false
    )
}
