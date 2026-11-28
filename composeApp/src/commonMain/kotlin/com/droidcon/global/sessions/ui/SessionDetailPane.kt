package com.droidcon.global.sessions.ui

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import com.droidcon.global.core.ui.components.LoadingState
import com.droidcon.global.core.ui.components.TooltipIconButton
import com.droidcon.global.core.ui.theme.DroidConTheme
import com.droidcon.global.core.ui.util.formatFullDate
import com.droidcon.global.core.ui.util.toLocalDateTime
import com.droidcon.global.domain.model.SessionDetails
import com.droidcon.global.resources.Res
import com.droidcon.global.resources.back
import com.droidcon.global.resources.description
import com.droidcon.global.resources.ic_arrow_back
import com.droidcon.global.resources.ic_calendar_today
import com.droidcon.global.resources.ic_meeting_room
import com.droidcon.global.resources.ic_schedule
import com.droidcon.global.resources.session_details
import com.droidcon.global.resources.speaker
import com.droidcon.global.resources.speaker_to_be_announced
import com.droidcon.global.sessions.ui.components.SpeakerCard
import com.droidcon.global.sessions.ui.components.formattedTimeRange
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SessionDetailPane(
    details: SessionDetails?,
    scrollState: ScrollState,
    showBackButton: Boolean,
    windowInsets: WindowInsets,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState? = null
) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(Res.string.session_details)) },
                navigationIcon = {
                    if (showBackButton) {
                        TooltipIconButton(
                            iconRes = Res.drawable.ic_arrow_back,
                            contentDescription = stringResource(Res.string.back),
                            tooltip = stringResource(Res.string.back),
                            onClick = onBackClick
                        )
                    }
                },
                windowInsets = windowInsets.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top),
                scrollBehavior = scrollBehavior
            )
        },
        snackbarHost = {
            snackbarHostState?.let { SnackbarHost(hostState = it) }
        },
        contentWindowInsets = windowInsets
    ) { innerPadding ->
        if (details == null) {
            LoadingState(modifier = Modifier.padding(innerPadding))
        } else {
            SessionDetailContent(
                details = details,
                scrollState = scrollState,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}

@Composable
private fun SessionDetailContent(
    details: SessionDetails,
    scrollState: ScrollState,
    modifier: Modifier = Modifier
) {
    val session = details.session
    val speaker = details.speaker

    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = session.title,
            style = MaterialTheme.typography.headlineSmall
        )

        Card(modifier = Modifier.fillMaxWidth()) {
            session.startTime.toLocalDateTime()?.let { start ->
                InfoRow(
                    iconRes = Res.drawable.ic_calendar_today,
                    text = start.date.formatFullDate()
                )
            }
            InfoRow(
                iconRes = Res.drawable.ic_schedule,
                text = session.formattedTimeRange()
            )
            InfoRow(
                iconRes = Res.drawable.ic_meeting_room,
                text = session.room
            )
        }

        DetailSection(title = stringResource(Res.string.description)) {
            Text(
                text = session.description,
                style = MaterialTheme.typography.bodyLarge
            )
        }

        DetailSection(title = stringResource(Res.string.speaker)) {
            if (speaker == null) {
                Text(
                    text = stringResource(Res.string.speaker_to_be_announced),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                SpeakerCard(speaker = speaker)
            }
        }
    }
}

@Composable
private fun DetailSection(
    title: String,
    content: @Composable () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )
        content()
    }
}

@Composable
private fun InfoRow(
    iconRes: DrawableResource,
    text: String
) {
    ListItem(
        leadingContent = {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null
            )
        },
        headlineContent = {
            Text(text = text)
        },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent)
    )
}

@Preview
@Composable
private fun SessionDetailPanePreview() {
    DroidConTheme {
        SessionDetailPane(
            details = previewSessionDetails,
            scrollState = rememberScrollState(),
            showBackButton = true,
            windowInsets = WindowInsets.safeDrawing,
            onBackClick = {}
        )
    }
}

@Preview
@Composable
private fun SessionDetailPaneNoSpeakerPreview() {
    DroidConTheme {
        SessionDetailPane(
            details = previewSessionDetails.copy(speaker = null),
            scrollState = rememberScrollState(),
            showBackButton = true,
            windowInsets = WindowInsets.safeDrawing,
            onBackClick = {}
        )
    }
}
