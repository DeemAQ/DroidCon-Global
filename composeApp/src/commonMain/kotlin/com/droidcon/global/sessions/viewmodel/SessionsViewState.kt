package com.droidcon.global.sessions.viewmodel

import com.droidcon.global.core.presentation.UiText
import com.droidcon.global.domain.model.Session
import com.droidcon.global.domain.model.SessionDetails

data class SessionsViewState(
    val isRefreshing: Boolean = true,
    val sessions: List<Session> = emptyList(),
    val error: UiText? = null,
    val selectedSessionId: String? = null,
    val selectedSession: SessionDetails? = null
) {
    val isLoading: Boolean
        get() = isRefreshing && sessions.isEmpty()
}
