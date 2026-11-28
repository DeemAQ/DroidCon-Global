package com.droidcon.global.di

import androidx.lifecycle.SavedStateHandle
import com.droidcon.global.sessions.viewmodel.SessionsViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.core.scope.Scope
import org.koin.dsl.module

val presentationModule: Module = module {
    viewModel {
        SessionsViewModel(
            savedStateHandle = savedStateHandle(),
            observeSessionsUseCase = get(),
            observeSessionDetailsUseCase = get(),
            refreshScheduleUseCase = get()
        )
    }
}

internal expect fun Scope.savedStateHandle(): SavedStateHandle
