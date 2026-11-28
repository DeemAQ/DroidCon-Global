package com.droidcon.global.domain.repository

import com.droidcon.global.core.domain.DataError
import com.droidcon.global.core.domain.EmptyResult
import com.droidcon.global.domain.model.Speaker
import kotlinx.coroutines.flow.Flow

interface SpeakerRepository {
    fun observeSpeakerForSession(sessionId: String): Flow<Speaker?>
    suspend fun refreshSpeakers(): EmptyResult<DataError>
}
