package com.droidcon.global.fakes

import com.droidcon.global.data.local.SpeakerDao
import com.droidcon.global.domain.model.Speaker
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class FakeSpeakerDao(initialSpeakers: List<Speaker> = emptyList()) : SpeakerDao {
    private val storedSpeakers = MutableStateFlow(initialSpeakers)

    override fun observeSpeakerForSession(sessionId: String): Flow<Speaker?> {
        return storedSpeakers.map { speakers -> speakers.find { it.sessionId == sessionId } }
    }

    override suspend fun upsertAll(speakers: List<Speaker>) {
        storedSpeakers.update { current ->
            (current.associateBy { it.id } + speakers.associateBy { it.id }).values.toList()
        }
    }

    override suspend fun deleteAll() {
        storedSpeakers.value = emptyList()
    }
}
