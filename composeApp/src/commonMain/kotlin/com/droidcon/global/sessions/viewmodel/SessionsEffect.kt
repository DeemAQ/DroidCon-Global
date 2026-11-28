package com.droidcon.global.sessions.viewmodel

import com.droidcon.global.core.presentation.Effect
import com.droidcon.global.core.presentation.UiText

sealed interface SessionsEffect : Effect {
    data class ShowError(val message: UiText) : SessionsEffect
}
