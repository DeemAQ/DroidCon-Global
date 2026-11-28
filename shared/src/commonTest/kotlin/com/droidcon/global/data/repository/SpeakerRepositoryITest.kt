package com.droidcon.global.data.repository

import com.droidcon.global.core.domain.Result
import com.droidcon.global.fakes.FakeSpeakerDao
import com.droidcon.global.fakes.mockHttpClient
import com.droidcon.global.fakes.testSpeaker
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class SpeakerRepositoryITest {

    @Test
    fun refreshSpeakers_storesSpeakersForTheirSessions() = runTest {
        val firstSpeaker = testSpeaker(id = "1", sessionId = "1")
        val secondSpeaker = testSpeaker(id = "2", sessionId = "2")
        val repository = SpeakerRepositoryI(
            httpClient = mockHttpClient {
                respond(
                    content = Json.encodeToString(listOf(firstSpeaker, secondSpeaker)),
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, "application/json")
                )
            },
            speakerDao = FakeSpeakerDao()
        )

        val result = repository.refreshSpeakers()

        assertEquals(Result.Success(Unit), result)
        assertEquals(secondSpeaker, repository.observeSpeakerForSession("2").first())
        assertNull(repository.observeSpeakerForSession("3").first())
    }
}
