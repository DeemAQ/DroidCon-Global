package com.droidcon.global.core.data.database

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase

fun databaseBuilder(context: Context): RoomDatabase.Builder<AppDatabase> {
    val appContext = context.applicationContext
    val databaseFile = appContext.getDatabasePath(AppDatabase.NAME)

    return Room.databaseBuilder<AppDatabase>(
        context = appContext,
        name = databaseFile.absolutePath
    )
}
