package com.droidcon.global.fakes

import com.droidcon.global.core.domain.DataError
import com.droidcon.global.core.domain.EmptyResult
import com.droidcon.global.core.domain.Result
import com.droidcon.global.domain.model.Speaker
import com.droidcon.global.domain.repository.SpeakerRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class FakeSpeakerRepository(private val speakers: List<Speaker> = emptyList()) : SpeakerRepository {
    override fun observeSpeakerForSession(sessionId: String): Flow<Speaker?> {
        return flowOf(speakers.find { it.sessionId == sessionId })
    }

    override suspend fun refreshSpeakers(): EmptyResult<DataError> = Result.Success(Unit)
}
