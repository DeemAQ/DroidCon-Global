package com.droidcon.global.sessions.viewmodel

import com.droidcon.global.core.presentation.Event

sealed interface SessionsEvent : Event {
    data object OnRefresh : SessionsEvent
    data class OnSessionClicked(val sessionId: String) : SessionsEvent
    data object OnBackClicked : SessionsEvent
}
