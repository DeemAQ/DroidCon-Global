package com.droidcon.global.sessions.ui.components

import androidx.compose.runtime.Composable
import com.droidcon.global.core.ui.util.formatEndTime
import com.droidcon.global.core.ui.util.formatTime
import com.droidcon.global.core.ui.util.toLocalDateTime
import com.droidcon.global.domain.model.Session
import com.droidcon.global.resources.Res
import com.droidcon.global.resources.time_range
import org.jetbrains.compose.resources.stringResource

@Composable
fun Session.formattedTimeRange(): String {
    val start = startTime.toLocalDateTime() ?: return ""
    val end = endTime.toLocalDateTime() ?: return start.formatTime()

    return stringResource(Res.string.time_range, start.formatTime(), end.formatEndTime(start))
}
