package com.droidcon.global.fakes

import com.droidcon.global.data.local.SessionDao
import com.droidcon.global.domain.model.Session
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class FakeSessionDao(initialSessions: List<Session> = emptyList()) : SessionDao {
    private val storedSessions = MutableStateFlow(initialSessions)

    override fun observeSessions(): Flow<List<Session>> {
        return storedSessions.map { sessions -> sessions.sortedBy { it.startTime } }
    }

    override fun observeSession(id: String): Flow<Session?> {
        return storedSessions.map { sessions -> sessions.find { it.id == id } }
    }

    override suspend fun upsertAll(sessions: List<Session>) {
        storedSessions.update { current ->
            (current.associateBy { it.id } + sessions.associateBy { it.id }).values.toList()
        }
    }

    override suspend fun deleteAll() {
        storedSessions.value = emptyList()
    }
}
