package com.droidcon.global.fakes

import com.droidcon.global.core.domain.DataError
import com.droidcon.global.core.domain.EmptyResult
import com.droidcon.global.core.domain.Result
import com.droidcon.global.domain.model.Session
import com.droidcon.global.domain.repository.SessionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeSessionRepository(initialSessions: List<Session> = emptyList()) : SessionRepository {
    private val storedSessions = MutableStateFlow(initialSessions)

    var refreshResult: EmptyResult<DataError> = Result.Success(Unit)
    var refreshCount = 0
        private set

    override fun observeSessions(): Flow<List<Session>> = storedSessions

    override fun observeSession(id: String): Flow<Session?> {
        return storedSessions.map { sessions -> sessions.find { it.id == id } }
    }

    override suspend fun refreshSessions(): EmptyResult<DataError> {
        refreshCount++
        return refreshResult
    }
}
