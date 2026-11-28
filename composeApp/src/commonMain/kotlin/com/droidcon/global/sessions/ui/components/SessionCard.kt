package com.droidcon.global.sessions.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.droidcon.global.core.ui.theme.DroidConTheme
import com.droidcon.global.core.ui.util.formatEndTime
import com.droidcon.global.core.ui.util.formatTime
import com.droidcon.global.core.ui.util.toLocalDateTime
import com.droidcon.global.domain.model.Session
import com.droidcon.global.resources.Res
import com.droidcon.global.resources.ic_meeting_room
import com.droidcon.global.resources.service_session
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
fun SessionCard(
    session: Session,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) {
                MaterialTheme.colorScheme.secondaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceContainerHighest
            }
        ),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(16.dp)) {
            TimeColumn(
                session = session,
                modifier = Modifier.width(88.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = session.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                RoomLabel(room = session.room)
                if (session.isServiceSession) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(Res.string.service_session),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }
            }
        }
    }
}

@Composable
private fun TimeColumn(
    session: Session,
    modifier: Modifier = Modifier
) {
    val start = remember(session.startTime) { session.startTime.toLocalDateTime() }
    val end = remember(session.endTime) { session.endTime.toLocalDateTime() }

    Column(modifier = modifier) {
        Text(
            text = start?.formatTime().orEmpty(),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary
        )
        if (start != null && end != null) {
            Text(
                text = end.formatEndTime(start),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun RoomLabel(room: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            painter = painterResource(Res.drawable.ic_meeting_room),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = room,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Preview
@Composable
private fun SessionCardPreview() {
    DroidConTheme {
        SessionCard(
            session = Session(
                id = "1",
                title = "Test",
                description = "Test",
                startTime = "2026-07-19T09:00:00Z",
                endTime = "2026-07-19T10:00:00Z",
                room = "Test",
                speakerId = "Test",
                isServiceSession = false
            ),
            isSelected = false,
            onClick = {}
        )
    }
}
