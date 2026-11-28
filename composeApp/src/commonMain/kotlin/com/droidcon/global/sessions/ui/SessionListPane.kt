package com.droidcon.global.sessions.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.dp
import com.droidcon.global.core.domain.DataError
import com.droidcon.global.core.ui.components.CenteredMessage
import com.droidcon.global.core.ui.components.ErrorState
import com.droidcon.global.core.ui.components.ListSubheader
import com.droidcon.global.core.ui.components.LoadingState
import com.droidcon.global.core.ui.components.TooltipIconButton
import com.droidcon.global.core.ui.theme.DroidConTheme
import com.droidcon.global.core.ui.util.asUiText
import com.droidcon.global.core.ui.util.formatDayHeader
import com.droidcon.global.domain.model.Session
import com.droidcon.global.resources.Res
import com.droidcon.global.resources.app_title
import com.droidcon.global.resources.ic_refresh
import com.droidcon.global.resources.ic_schedule
import com.droidcon.global.resources.no_sessions
import com.droidcon.global.resources.refresh
import com.droidcon.global.resources.refresh_tooltip
import com.droidcon.global.sessions.ui.components.SessionCard
import com.droidcon.global.sessions.viewmodel.SessionsEvent
import com.droidcon.global.sessions.viewmodel.SessionsViewState
import kotlinx.datetime.TimeZone
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

private const val DAY_HEADER_CONTENT_TYPE = "day_header"
private const val SESSION_CONTENT_TYPE = "session"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SessionListPane(
    state: SessionsViewState,
    listState: LazyListState,
    snackbarHostState: SnackbarHostState,
    windowInsets: WindowInsets,
    useLargeTopAppBar: Boolean,
    onEvent: (SessionsEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollBehavior = if (useLargeTopAppBar) {
        TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    } else {
        TopAppBarDefaults.pinnedScrollBehavior()
    }
    val layoutDirection = LocalLayoutDirection.current
    val topAppBarInsets = windowInsets.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top)

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            if (useLargeTopAppBar) {
                LargeTopAppBar(
                    title = { Text(text = stringResource(Res.string.app_title)) },
                    actions = { RefreshAction(onRefresh = { onEvent(SessionsEvent.OnRefresh) }) },
                    windowInsets = topAppBarInsets,
                    scrollBehavior = scrollBehavior
                )
            } else {
                TopAppBar(
                    title = { Text(text = stringResource(Res.string.app_title)) },
                    actions = { RefreshAction(onRefresh = { onEvent(SessionsEvent.OnRefresh) }) },
                    windowInsets = topAppBarInsets,
                    scrollBehavior = scrollBehavior
                )
            }
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        contentWindowInsets = windowInsets
    ) { innerPadding ->
        val bottomPadding = PaddingValues(bottom = innerPadding.calculateBottomPadding())
        val listPadding = PaddingValues(bottom = innerPadding.calculateBottomPadding() + 8.dp)

        PullToRefreshBox(
            isRefreshing = state.isRefreshing && !state.isLoading,
            onRefresh = { onEvent(SessionsEvent.OnRefresh) },
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    top = innerPadding.calculateTopPadding(),
                    start = innerPadding.calculateStartPadding(layoutDirection),
                    end = innerPadding.calculateEndPadding(layoutDirection)
                )
        ) {
            when {
                state.isLoading -> {
                    LoadingState(modifier = Modifier.padding(bottomPadding))
                }

                state.sessions.isEmpty() && state.error != null -> {
                    ErrorState(
                        message = state.error.asString(),
                        onRetry = { onEvent(SessionsEvent.OnRefresh) },
                        modifier = Modifier.padding(bottomPadding)
                    )
                }

                state.sessions.isEmpty() -> {
                    CenteredMessage(
                        text = stringResource(Res.string.no_sessions),
                        iconRes = Res.drawable.ic_schedule,
                        modifier = Modifier.padding(bottomPadding)
                    )
                }

                else -> {
                    SessionList(
                        sessions = state.sessions,
                        selectedSessionId = state.selectedSessionId,
                        listState = listState,
                        contentPadding = listPadding,
                        onSessionClick = { sessionId -> onEvent(SessionsEvent.OnSessionClicked(sessionId)) }
                    )
                }
            }
        }
    }
}

@Composable
private fun RefreshAction(onRefresh: () -> Unit) {
    TooltipIconButton(
        iconRes = Res.drawable.ic_refresh,
        contentDescription = stringResource(Res.string.refresh),
        tooltip = stringResource(Res.string.refresh_tooltip),
        onClick = onRefresh
    )
}

@Composable
private fun SessionList(
    sessions: List<Session>,
    selectedSessionId: String?,
    listState: LazyListState,
    contentPadding: PaddingValues,
    onSessionClick: (String) -> Unit
) {
    val scheduleDays = remember(sessions) { sessions.groupByDay(TimeZone.currentSystemDefault()) }

    LazyColumn(
        state = listState,
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        scheduleDays.forEach { day ->
            stickyHeader(
                key = day.date.toString(),
                contentType = DAY_HEADER_CONTENT_TYPE
            ) {
                ListSubheader(text = day.date.formatDayHeader())
            }

            items(
                items = day.sessions,
                key = { session -> session.id },
                contentType = { SESSION_CONTENT_TYPE }
            ) { session ->
                SessionCard(
                    session = session,
                    isSelected = session.id == selectedSessionId,
                    onClick = { onSessionClick(session.id) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
    }
}

@Preview
@Composable
private fun SessionListPanePreview() {
    DroidConTheme {
        SessionListPane(
            state = SessionsViewState(isRefreshing = false, sessions = previewSessions),
            listState = rememberLazyListState(),
            snackbarHostState = remember { SnackbarHostState() },
            windowInsets = WindowInsets.safeDrawing,
            useLargeTopAppBar = true,
            onEvent = {}
        )
    }
}

@Preview
@Composable
private fun SessionListPaneErrorPreview() {
    DroidConTheme {
        SessionListPane(
            state = SessionsViewState(isRefreshing = false, error = DataError.NoInternet.asUiText()),
            listState = rememberLazyListState(),
            snackbarHostState = remember { SnackbarHostState() },
            windowInsets = WindowInsets.safeDrawing,
            useLargeTopAppBar = true,
            onEvent = {}
        )
    }
}
