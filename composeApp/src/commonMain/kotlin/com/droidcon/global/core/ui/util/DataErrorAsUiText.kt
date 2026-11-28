package com.droidcon.global.core.ui.util

import com.droidcon.global.core.domain.DataError
import com.droidcon.global.core.presentation.UiText
import com.droidcon.global.resources.Res
import com.droidcon.global.resources.error_no_internet
import com.droidcon.global.resources.error_request_timeout
import com.droidcon.global.resources.error_serialization
import com.droidcon.global.resources.error_server
import com.droidcon.global.resources.error_unknown

fun DataError.asUiText(): UiText {
    val resource = when (this) {
        DataError.NoInternet -> Res.string.error_no_internet
        DataError.RequestTimeout -> Res.string.error_request_timeout
        DataError.ServerError -> Res.string.error_server
        DataError.Serialization -> Res.string.error_serialization
        DataError.Unknown -> Res.string.error_unknown
    }
    return UiText.StringResource(resource)
}
