package com.droidcon.global

import android.app.Application
import com.droidcon.global.data.sync.SyncScheduler
import com.droidcon.global.di.initKoin
import org.koin.android.ext.android.inject
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.androidx.workmanager.koin.workManagerFactory

class MyApplication : Application() {
    private val syncScheduler: SyncScheduler by inject()

    override fun onCreate() {
        super.onCreate()

        initKoin {
            androidLogger()
            androidContext(this@MyApplication)
            workManagerFactory()
        }

        syncScheduler.schedule()
    }
}
