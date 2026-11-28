package com.droidcon.global.di

import androidx.lifecycle.SavedStateHandle
import org.koin.core.scope.Scope

internal actual fun Scope.savedStateHandle(): SavedStateHandle = SavedStateHandle()
