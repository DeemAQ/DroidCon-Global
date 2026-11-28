package com.droidcon.global.data.repository

import com.droidcon.global.core.data.network.ApiRoutes
import com.droidcon.global.core.data.network.safeCall
import com.droidcon.global.core.domain.DataError
import com.droidcon.global.core.domain.EmptyResult
import com.droidcon.global.core.domain.asEmptyDataResult
import com.droidcon.global.core.domain.onSuccess
import com.droidcon.global.data.local.SessionDao
import com.droidcon.global.domain.model.Session
import com.droidcon.global.domain.repository.SessionRepository
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import kotlinx.coroutines.flow.Flow

class SessionRepositoryI(
    private val httpClient: HttpClient,
    private val sessionDao: SessionDao
) : SessionRepository {
    override fun observeSessions(): Flow<List<Session>> {
        return sessionDao.observeSessions()
    }

    override fun observeSession(id: String): Flow<Session?> {
        return sessionDao.observeSession(id)
    }

    override suspend fun refreshSessions(): EmptyResult<DataError> {
        return safeCall {
            httpClient.get(ApiRoutes.SESSIONS).body<List<Session>>()
        }.onSuccess { sessions ->
            sessionDao.replaceAll(sessions)
        }.asEmptyDataResult()
    }
}
