package com.droidcon.global.data.repository

import com.droidcon.global.core.data.network.ApiRoutes
import com.droidcon.global.core.data.network.safeCall
import com.droidcon.global.core.domain.DataError
import com.droidcon.global.core.domain.EmptyResult
import com.droidcon.global.core.domain.asEmptyDataResult
import com.droidcon.global.core.domain.onSuccess
import com.droidcon.global.data.local.SpeakerDao
import com.droidcon.global.domain.model.Speaker
import com.droidcon.global.domain.repository.SpeakerRepository
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import kotlinx.coroutines.flow.Flow

class SpeakerRepositoryI(
    private val httpClient: HttpClient,
    private val speakerDao: SpeakerDao
) : SpeakerRepository {
    override fun observeSpeakerForSession(sessionId: String): Flow<Speaker?> {
        return speakerDao.observeSpeakerForSession(sessionId)
    }

    override suspend fun refreshSpeakers(): EmptyResult<DataError> {
        return safeCall {
            httpClient.get(ApiRoutes.SPEAKERS).body<List<Speaker>>()
        }.onSuccess { speakers ->
            speakerDao.replaceAll(speakers)
        }.asEmptyDataResult()
    }
}
