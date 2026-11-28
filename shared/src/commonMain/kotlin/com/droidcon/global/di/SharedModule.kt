package com.droidcon.global.di

import com.droidcon.global.core.data.database.AppDatabase
import com.droidcon.global.core.data.database.createDatabase
import com.droidcon.global.core.data.network.HttpClientFactory
import com.droidcon.global.data.repository.SessionRepositoryI
import com.droidcon.global.data.repository.SpeakerRepositoryI
import com.droidcon.global.domain.repository.SessionRepository
import com.droidcon.global.domain.repository.SpeakerRepository
import com.droidcon.global.domain.usecase.ObserveSessionDetailsUseCase
import com.droidcon.global.domain.usecase.ObserveSessionsUseCase
import com.droidcon.global.domain.usecase.RefreshScheduleUseCase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import org.koin.core.module.Module
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val sharedModule: Module = module {
    single<CoroutineDispatcher> { Dispatchers.IO }
    single { HttpClientFactory.create(engine = get()) }

    single { createDatabase(builder = get()) }
    single { get<AppDatabase>().sessionDao }
    single { get<AppDatabase>().speakerDao }

    singleOf(::SessionRepositoryI) { bind<SessionRepository>() }
    singleOf(::SpeakerRepositoryI) { bind<SpeakerRepository>() }

    singleOf(::ObserveSessionsUseCase)
    singleOf(::ObserveSessionDetailsUseCase)
    singleOf(::RefreshScheduleUseCase)
}
