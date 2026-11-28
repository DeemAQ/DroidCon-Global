package com.droidcon.global

import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.droidcon.global.di.initKoin
import com.droidcon.global.resources.Res
import com.droidcon.global.resources.app_title
import org.jetbrains.compose.resources.stringResource

fun main() {
    initKoin()

    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = stringResource(Res.string.app_title),
            state = rememberWindowState(width = 1200.dp, height = 800.dp)
        ) {
            App()
        }
    }
}
