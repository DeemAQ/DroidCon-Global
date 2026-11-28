package com.droidcon.global.core.data.database

import androidx.room.Room
import androidx.room.RoomDatabase
import java.io.File

private const val DATABASE_DIRECTORY = ".droidcon"

fun databaseBuilder(): RoomDatabase.Builder<AppDatabase> {
    val databaseFile = File(System.getProperty("user.home"), "$DATABASE_DIRECTORY/${AppDatabase.NAME}")
    databaseFile.parentFile?.mkdirs()

    return Room.databaseBuilder<AppDatabase>(name = databaseFile.absolutePath)
}
