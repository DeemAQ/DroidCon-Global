package com.droidcon.global.sessions.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.droidcon.global.core.domain.DataError
import com.droidcon.global.core.domain.onError
import com.droidcon.global.core.presentation.Mvi
import com.droidcon.global.core.presentation.MviDelegate
import com.droidcon.global.core.presentation.UiText
import com.droidcon.global.core.ui.util.asUiText
import com.droidcon.global.domain.usecase.ObserveSessionDetailsUseCase
import com.droidcon.global.domain.usecase.ObserveSessionsUseCase
import com.droidcon.global.domain.usecase.RefreshScheduleUseCase
import com.droidcon.global.resources.Res
import com.droidcon.global.resources.offline_showing_saved_schedule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val SELECTED_SESSION_ID_KEY = "selected_session_id"

class SessionsViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val observeSessionsUseCase: ObserveSessionsUseCase,
    private val observeSessionDetailsUseCase: ObserveSessionDetailsUseCase,
    private val refreshScheduleUseCase: RefreshScheduleUseCase
) : ViewModel(), Mvi<SessionsEvent, SessionsEffect> by MviDelegate() {
    private val _viewState = MutableStateFlow(
        SessionsViewState(selectedSessionId = savedStateHandle[SELECTED_SESSION_ID_KEY])
    )
    val viewState: StateFlow<SessionsViewState> = _viewState.asStateFlow()

    private val selectedSessionId: StateFlow<String?> =
        savedStateHandle.getStateFlow(SELECTED_SESSION_ID_KEY, null)
    private var refreshJob: Job? = null

    init {
        observeSessions()
        observeSelectedSession()
        refreshSchedule()
    }

    override fun handleEvent(event: SessionsEvent) {
        when (event) {
            SessionsEvent.OnRefresh -> {
                refreshSchedule()
            }

            is SessionsEvent.OnSessionClicked -> {
                selectSession(event.sessionId)
            }

            SessionsEvent.OnBackClicked -> {
                selectSession(null)
            }
        }
    }

    private fun observeSessions() {
        viewModelScope.launch {
            observeSessionsUseCase().collect { sessions ->
                _viewState.update { it.copy(sessions = sessions) }
            }
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun observeSelectedSession() {
        viewModelScope.launch {
            selectedSessionId
                .flatMapLatest { sessionId ->
                    if (sessionId == null) flowOf(null) else observeSessionDetailsUseCase(sessionId)
                }
                .collect { details ->
                    _viewState.update { it.copy(selectedSession = details) }
                }
        }
    }

    private fun selectSession(sessionId: String?) {
        savedStateHandle[SELECTED_SESSION_ID_KEY] = sessionId
        _viewState.update { it.copy(selectedSessionId = sessionId) }
    }

    private fun refreshSchedule() {
        if (refreshJob?.isActive == true) return

        refreshJob = viewModelScope.launch {
            _viewState.update { it.copy(isRefreshing = true, error = null) }

            refreshScheduleUseCase(Unit).onError { error ->
                showRefreshError(error)
            }

            _viewState.update { it.copy(isRefreshing = false) }
        }
    }

    private suspend fun showRefreshError(error: DataError) {
        val hasCachedSessions = observeSessionsUseCase().first().isNotEmpty()

        if (hasCachedSessions) {
            emitEffect(SessionsEffect.ShowError(error.asCachedScheduleMessage()))
        } else {
            _viewState.update { it.copy(error = error.asUiText()) }
        }
    }

    private fun DataError.asCachedScheduleMessage(): UiText {
        return if (this == DataError.NoInternet) {
            UiText.StringResource(Res.string.offline_showing_saved_schedule)
        } else {
            asUiText()
        }
    }
}
