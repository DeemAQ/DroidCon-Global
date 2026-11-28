package com.droidcon.global.sessions.ui

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.droidcon.global.core.ui.components.CenteredMessage
import com.droidcon.global.core.ui.theme.DroidConTheme
import com.droidcon.global.core.ui.util.FormFactorPreviews
import com.droidcon.global.core.ui.util.ObserveAsEvents
import com.droidcon.global.core.ui.util.shouldShowTwoPanes
import com.droidcon.global.resources.Res
import com.droidcon.global.resources.ic_schedule
import com.droidcon.global.resources.select_session
import com.droidcon.global.sessions.viewmodel.SessionsEffect
import com.droidcon.global.sessions.viewmodel.SessionsEvent
import com.droidcon.global.sessions.viewmodel.SessionsViewModel
import com.droidcon.global.sessions.viewmodel.SessionsViewState
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private const val LIST_PANE_WEIGHT = 0.4f
private const val DETAIL_PANE_WEIGHT = 0.6f

@Composable
fun SessionsMasterDetail(
    modifier: Modifier = Modifier,
    viewModel: SessionsViewModel = koinViewModel()
) {
    val state by viewModel.viewState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    ObserveAsEvents(viewModel.effect) { effect ->
        when (effect) {
            is SessionsEffect.ShowError -> {
                scope.launch { snackbarHostState.showSnackbar(effect.message.resolve()) }
            }
        }
    }

    SessionsMasterDetailContent(
        state = state,
        isTwoPane = shouldShowTwoPanes(),
        snackbarHostState = snackbarHostState,
        onEvent = viewModel::handleEvent,
        modifier = modifier
    )
}

@Composable
fun SessionsMasterDetailContent(
    state: SessionsViewState,
    isTwoPane: Boolean,
    snackbarHostState: SnackbarHostState,
    onEvent: (SessionsEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    val detailScrollState = rememberSaveable(state.selectedSessionId, saver = ScrollState.Saver) {
        ScrollState(initial = 0)
    }
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(focusRequester) {
        focusRequester.requestFocus()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .onPreviewKeyEvent { event ->
                if (event.isRefreshShortcut()) {
                    onEvent(SessionsEvent.OnRefresh)
                    true
                } else {
                    false
                }
            }
            .focusRequester(focusRequester)
            .focusable()
    ) {
        if (isTwoPane) {
            TwoPaneLayout(
                state = state,
                listState = listState,
                detailScrollState = detailScrollState,
                snackbarHostState = snackbarHostState,
                onEvent = onEvent
            )
        } else {
            SinglePaneLayout(
                state = state,
                listState = listState,
                detailScrollState = detailScrollState,
                snackbarHostState = snackbarHostState,
                onEvent = onEvent
            )
        }
    }
}

@Composable
private fun TwoPaneLayout(
    state: SessionsViewState,
    listState: LazyListState,
    detailScrollState: ScrollState,
    snackbarHostState: SnackbarHostState,
    onEvent: (SessionsEvent) -> Unit
) {
    Row(modifier = Modifier.fillMaxSize()) {
        SessionListPane(
            state = state,
            listState = listState,
            snackbarHostState = snackbarHostState,
            windowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical + WindowInsetsSides.Start),
            useLargeTopAppBar = false,
            onEvent = onEvent,
            modifier = Modifier.weight(LIST_PANE_WEIGHT)
        )

        VerticalDivider()

        if (state.selectedSessionId == null) {
            CenteredMessage(
                text = stringResource(Res.string.select_session),
                iconRes = Res.drawable.ic_schedule,
                modifier = Modifier.weight(DETAIL_PANE_WEIGHT)
            )
        } else {
            SessionDetailPane(
                details = state.selectedSession,
                scrollState = detailScrollState,
                showBackButton = false,
                windowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical + WindowInsetsSides.End),
                onBackClick = { onEvent(SessionsEvent.OnBackClicked) },
                modifier = Modifier.weight(DETAIL_PANE_WEIGHT)
            )
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun SinglePaneLayout(
    state: SessionsViewState,
    listState: LazyListState,
    detailScrollState: ScrollState,
    snackbarHostState: SnackbarHostState,
    onEvent: (SessionsEvent) -> Unit
) {
    BackHandler(enabled = state.selectedSessionId != null) {
        onEvent(SessionsEvent.OnBackClicked)
    }

    if (state.selectedSessionId == null) {
        SessionListPane(
            state = state,
            listState = listState,
            snackbarHostState = snackbarHostState,
            windowInsets = WindowInsets.safeDrawing,
            useLargeTopAppBar = true,
            onEvent = onEvent
        )
    } else {
        SessionDetailPane(
            details = state.selectedSession,
            scrollState = detailScrollState,
            showBackButton = true,
            windowInsets = WindowInsets.safeDrawing,
            onBackClick = { onEvent(SessionsEvent.OnBackClicked) },
            snackbarHostState = snackbarHostState
        )
    }
}

private fun KeyEvent.isRefreshShortcut(): Boolean {
    if (type != KeyEventType.KeyDown) return false

    return key == Key.F5 || (key == Key.R && (isCtrlPressed || isMetaPressed))
}

@FormFactorPreviews
@Composable
private fun SessionsMasterDetailPreview() {
    DroidConTheme {
        SessionsMasterDetailContent(
            state = SessionsViewState(
                isRefreshing = false,
                sessions = previewSessions,
                selectedSessionId = previewSessionDetails.session.id,
                selectedSession = previewSessionDetails
            ),
            isTwoPane = shouldShowTwoPanes(),
            snackbarHostState = remember { SnackbarHostState() },
            onEvent = {}
        )
    }
}
