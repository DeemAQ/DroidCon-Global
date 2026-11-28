package com.droidcon.global.fakes

import com.droidcon.global.domain.model.Session
import com.droidcon.global.domain.model.Speaker

fun testSession(
    id: String,
    startTime: String = "2026-07-19T17:38:47.910Z"
): Session {
    return Session(
        id = id,
        title = "Test",
        description = "Test",
        startTime = startTime,
        endTime = "2026-07-19T18:38:47.910Z",
        room = "Test",
        speakerId = "Test",
        isServiceSession = false
    )
}

fun testSpeaker(id: String, sessionId: String): Speaker {
    return Speaker(
        id = id,
        name = "Test",
        bio = "Test",
        avatar = "",
        company = "Test",
        sessionId = sessionId
    )
}
