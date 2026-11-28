package com.droidcon.global.domain.usecase

import com.droidcon.global.core.domain.DataError
import com.droidcon.global.core.domain.Result
import com.droidcon.global.core.domain.UseCase
import com.droidcon.global.core.domain.UseCaseDelegate
import com.droidcon.global.domain.repository.SessionRepository
import com.droidcon.global.domain.repository.SpeakerRepository
import kotlinx.coroutines.CoroutineDispatcher

class RefreshScheduleUseCase(
    sessionRepository: SessionRepository,
    speakerRepository: SpeakerRepository,
    dispatcher: CoroutineDispatcher
) : UseCase<Unit, Unit, DataError> by UseCaseDelegate(
    dispatcher,
    {
        when (val sessionsResult = sessionRepository.refreshSessions()) {
            is Result.Error -> sessionsResult
            is Result.Success -> speakerRepository.refreshSpeakers()
        }
    }
)
