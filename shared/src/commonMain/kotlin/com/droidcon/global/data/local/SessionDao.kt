package com.droidcon.global.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.droidcon.global.domain.model.Session
import kotlinx.coroutines.flow.Flow

@Dao
interface SessionDao {
    @Query("SELECT * FROM sessions ORDER BY startTime")
    fun observeSessions(): Flow<List<Session>>

    @Query("SELECT * FROM sessions WHERE id = :id")
    fun observeSession(id: String): Flow<Session?>

    @Upsert
    suspend fun upsertAll(sessions: List<Session>)

    @Query("DELETE FROM sessions")
    suspend fun deleteAll()

    @Transaction
    suspend fun replaceAll(sessions: List<Session>) {
        deleteAll()
        upsertAll(sessions)
    }
}
