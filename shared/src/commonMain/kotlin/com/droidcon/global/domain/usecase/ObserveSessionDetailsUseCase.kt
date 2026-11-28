package com.droidcon.global.domain.usecase

import com.droidcon.global.domain.model.SessionDetails
import com.droidcon.global.domain.repository.SessionRepository
import com.droidcon.global.domain.repository.SpeakerRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class ObserveSessionDetailsUseCase(
    private val sessionRepository: SessionRepository,
    private val speakerRepository: SpeakerRepository
) {
    operator fun invoke(sessionId: String): Flow<SessionDetails?> {
        return combine(
            sessionRepository.observeSession(sessionId),
            speakerRepository.observeSpeakerForSession(sessionId)
        ) { session, speaker ->
            session?.let { SessionDetails(session = it, speaker = speaker) }
        }
    }
}
