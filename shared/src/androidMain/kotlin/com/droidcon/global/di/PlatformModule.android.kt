package com.droidcon.global.di

import com.droidcon.global.core.data.database.databaseBuilder
import com.droidcon.global.data.sync.SyncScheduler
import com.droidcon.global.data.sync.SyncWorker
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.okhttp.OkHttp
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.workmanager.dsl.workerOf
import org.koin.core.module.Module
import org.koin.dsl.module

actual val platformModule: Module = module {
    single<HttpClientEngine> { OkHttp.create() }
    single { databaseBuilder(context = androidContext()) }
    single { SyncScheduler(context = androidContext()) }
    workerOf(::SyncWorker)
}
