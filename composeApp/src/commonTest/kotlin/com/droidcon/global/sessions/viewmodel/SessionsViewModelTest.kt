package com.droidcon.global.sessions.viewmodel

import androidx.lifecycle.SavedStateHandle
import com.droidcon.global.core.domain.DataError
import com.droidcon.global.core.domain.Result
import com.droidcon.global.core.presentation.UiText
import com.droidcon.global.domain.model.SessionDetails
import com.droidcon.global.domain.usecase.ObserveSessionDetailsUseCase
import com.droidcon.global.domain.usecase.ObserveSessionsUseCase
import com.droidcon.global.domain.usecase.RefreshScheduleUseCase
import com.droidcon.global.fakes.FakeSessionRepository
import com.droidcon.global.fakes.FakeSpeakerRepository
import com.droidcon.global.fakes.testSession
import com.droidcon.global.fakes.testSpeaker
import com.droidcon.global.resources.Res
import com.droidcon.global.resources.error_no_internet
import com.droidcon.global.resources.error_server
import com.droidcon.global.resources.offline_showing_saved_schedule
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class SessionsViewModelTest {
    private val testDispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun init_startsRefreshing_thenStops() = runTest {
        val sessionRepository = FakeSessionRepository()
        val viewModel = createViewModel(sessionRepository = sessionRepository)

        assertTrue(viewModel.viewState.value.isLoading)

        advanceUntilIdle()

        assertFalse(viewModel.viewState.value.isRefreshing)
        assertEquals(1, sessionRepository.refreshCount)
    }

    @Test
    fun cachedSessions_areShown() = runTest {
        val sessions = listOf(testSession(id = "1"), testSession(id = "2"))
        val viewModel = createViewModel(sessionRepository = FakeSessionRepository(sessions))

        advanceUntilIdle()

        assertEquals(sessions, viewModel.viewState.value.sessions)
        assertFalse(viewModel.viewState.value.isLoading)
    }

    @Test
    fun refreshFails_withEmptyCache_showsErrorState() = runTest {
        val sessionRepository = FakeSessionRepository().apply {
            refreshResult = Result.Error(DataError.NoInternet)
        }
        val viewModel = createViewModel(sessionRepository = sessionRepository)
        val effects = mutableListOf<SessionsEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.effect.toList(effects)
        }

        advanceUntilIdle()

        assertEquals(UiText.StringResource(Res.string.error_no_internet), viewModel.viewState.value.error)
        assertTrue(effects.isEmpty())
    }

    @Test
    fun refreshFailsOffline_withCache_emitsOfflineMessage() = runTest {
        val sessionRepository = FakeSessionRepository(listOf(testSession(id = "1"))).apply {
            refreshResult = Result.Error(DataError.NoInternet)
        }
        val viewModel = createViewModel(sessionRepository = sessionRepository)
        val effects = mutableListOf<SessionsEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.effect.toList(effects)
        }

        advanceUntilIdle()

        assertEquals(
            listOf<SessionsEffect>(SessionsEffect.ShowError(UiText.StringResource(Res.string.offline_showing_saved_schedule))),
            effects
        )
        assertNull(viewModel.viewState.value.error)
    }

    @Test
    fun refreshFailsOnServer_withCache_emitsServerMessage() = runTest {
        val sessionRepository = FakeSessionRepository(listOf(testSession(id = "1"))).apply {
            refreshResult = Result.Error(DataError.ServerError)
        }
        val viewModel = createViewModel(sessionRepository = sessionRepository)
        val effects = mutableListOf<SessionsEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.effect.toList(effects)
        }

        advanceUntilIdle()

        assertEquals(listOf<SessionsEffect>(SessionsEffect.ShowError(UiText.StringResource(Res.string.error_server))), effects)
    }

    @Test
    fun refreshEvent_afterError_clearsErrorAndRefreshesAgain() = runTest {
        val sessionRepository = FakeSessionRepository().apply {
            refreshResult = Result.Error(DataError.NoInternet)
        }
        val viewModel = createViewModel(sessionRepository = sessionRepository)
        advanceUntilIdle()

        sessionRepository.refreshResult = Result.Success(Unit)
        viewModel.handleEvent(SessionsEvent.OnRefresh)
        advanceUntilIdle()

        assertNull(viewModel.viewState.value.error)
        assertEquals(2, sessionRepository.refreshCount)
    }

    @Test
    fun sessionClicked_selectsSessionWithItsSpeaker() = runTest {
        val session = testSession(id = "1")
        val speaker = testSpeaker(id = "1", sessionId = "1")
        val viewModel = createViewModel(
            sessionRepository = FakeSessionRepository(listOf(session)),
            speakerRepository = FakeSpeakerRepository(listOf(speaker))
        )

        viewModel.handleEvent(SessionsEvent.OnSessionClicked("1"))
        advanceUntilIdle()

        assertEquals("1", viewModel.viewState.value.selectedSessionId)
        assertEquals(SessionDetails(session = session, speaker = speaker), viewModel.viewState.value.selectedSession)
    }

    @Test
    fun backClicked_clearsSelection() = runTest {
        val viewModel = createViewModel(sessionRepository = FakeSessionRepository(listOf(testSession(id = "1"))))
        viewModel.handleEvent(SessionsEvent.OnSessionClicked("1"))
        advanceUntilIdle()

        viewModel.handleEvent(SessionsEvent.OnBackClicked)
        advanceUntilIdle()

        assertNull(viewModel.viewState.value.selectedSessionId)
        assertNull(viewModel.viewState.value.selectedSession)
    }

    @Test
    fun selectedSession_isRestoredFromSavedState() = runTest {
        val session = testSession(id = "1")
        val speaker = testSpeaker(id = "1", sessionId = "1")
        val sessionRepository = FakeSessionRepository(listOf(session))
        val speakerRepository = FakeSpeakerRepository(listOf(speaker))
        val savedStateHandle = SavedStateHandle()
        createViewModel(
            sessionRepository = sessionRepository,
            speakerRepository = speakerRepository,
            savedStateHandle = savedStateHandle
        ).handleEvent(SessionsEvent.OnSessionClicked("1"))
        advanceUntilIdle()

        val restoredViewModel = createViewModel(
            sessionRepository = sessionRepository,
            speakerRepository = speakerRepository,
            savedStateHandle = savedStateHandle
        )
        advanceUntilIdle()

        assertEquals("1", restoredViewModel.viewState.value.selectedSessionId)
        assertEquals(SessionDetails(session = session, speaker = speaker), restoredViewModel.viewState.value.selectedSession)
    }

    private fun createViewModel(
        sessionRepository: FakeSessionRepository,
        speakerRepository: FakeSpeakerRepository = FakeSpeakerRepository(),
        savedStateHandle: SavedStateHandle = SavedStateHandle()
    ): SessionsViewModel {
        return SessionsViewModel(
            savedStateHandle = savedStateHandle,
            observeSessionsUseCase = ObserveSessionsUseCase(sessionRepository),
            observeSessionDetailsUseCase = ObserveSessionDetailsUseCase(
                sessionRepository = sessionRepository,
                speakerRepository = speakerRepository
            ),
            refreshScheduleUseCase = RefreshScheduleUseCase(
                sessionRepository = sessionRepository,
                speakerRepository = speakerRepository,
                dispatcher = testDispatcher
            )
        )
    }
}
