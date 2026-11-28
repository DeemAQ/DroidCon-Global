package com.droidcon.global

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.droidcon.global.core.ui.theme.DroidConTheme
import com.droidcon.global.sessions.ui.SessionsMasterDetail

@Composable
fun App() {
    DroidConTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            SessionsMasterDetail()
        }
    }
}
