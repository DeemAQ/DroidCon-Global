package com.droidcon.global.data.repository

import com.droidcon.global.core.domain.DataError
import com.droidcon.global.core.domain.Result
import com.droidcon.global.fakes.FakeSessionDao
import com.droidcon.global.fakes.mockHttpClient
import com.droidcon.global.fakes.testSession
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals

class SessionRepositoryITest {

    @Test
    fun observeSessions_emitsCachedSessionsWithoutNetwork() = runTest {
        var requestCount = 0
        val cachedSession = testSession(id = "1")
        val repository = SessionRepositoryI(
            httpClient = mockHttpClient {
                requestCount++
                error("Test")
            },
            sessionDao = FakeSessionDao(listOf(cachedSession))
        )

        assertEquals(listOf(cachedSession), repository.observeSessions().first())
        assertEquals(0, requestCount)
    }

    @Test
    fun refreshSessions_success_replacesCache() = runTest {
        var requestedPath = ""
        val remoteSession = testSession(id = "1")
        val repository = SessionRepositoryI(
            httpClient = mockHttpClient { request ->
                requestedPath = request.url.encodedPath
                respond(
                    content = Json.encodeToString(listOf(remoteSession)),
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, "application/json")
                )
            },
            sessionDao = FakeSessionDao(listOf(testSession(id = "2")))
        )

        val result = repository.refreshSessions()

        assertEquals(Result.Success(Unit), result)
        assertEquals("/api/v1/sessions", requestedPath)
        assertEquals(listOf(remoteSession), repository.observeSessions().first())
    }

    @Test
    fun refreshSessions_noInternet_keepsCache() = runTest {
        val cachedSession = testSession(id = "1")
        val repository = SessionRepositoryI(
            httpClient = mockHttpClient { throw IOException("Test") },
            sessionDao = FakeSessionDao(listOf(cachedSession))
        )

        val result = repository.refreshSessions()

        assertEquals(Result.Error(DataError.NoInternet), result)
        assertEquals(listOf(cachedSession), repository.observeSessions().first())
    }

    @Test
    fun refreshSessions_serverError_returnsServerError() = runTest {
        val repository = SessionRepositoryI(
            httpClient = mockHttpClient {
                respond(content = "", status = HttpStatusCode.InternalServerError)
            },
            sessionDao = FakeSessionDao()
        )

        val result = repository.refreshSessions()

        assertEquals(Result.Error(DataError.ServerError), result)
    }
}
