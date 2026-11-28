package com.droidcon.global.domain.repository

import com.droidcon.global.core.domain.DataError
import com.droidcon.global.core.domain.EmptyResult
import com.droidcon.global.domain.model.Session
import kotlinx.coroutines.flow.Flow

interface SessionRepository {
    fun observeSessions(): Flow<List<Session>>
    fun observeSession(id: String): Flow<Session?>
    suspend fun refreshSessions(): EmptyResult<DataError>
}
