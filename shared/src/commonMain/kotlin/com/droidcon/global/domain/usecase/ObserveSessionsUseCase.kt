package com.droidcon.global.domain.usecase

import com.droidcon.global.domain.model.Session
import com.droidcon.global.domain.repository.SessionRepository
import kotlinx.coroutines.flow.Flow

class ObserveSessionsUseCase(
    private val repository: SessionRepository
) {
    operator fun invoke(): Flow<List<Session>> = repository.observeSessions()
}
