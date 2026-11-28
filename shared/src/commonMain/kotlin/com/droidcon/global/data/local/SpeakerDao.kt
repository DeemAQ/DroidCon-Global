package com.droidcon.global.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.droidcon.global.domain.model.Speaker
import kotlinx.coroutines.flow.Flow

@Dao
interface SpeakerDao {
    @Query("SELECT * FROM speakers WHERE sessionId = :sessionId LIMIT 1")
    fun observeSpeakerForSession(sessionId: String): Flow<Speaker?>

    @Upsert
    suspend fun upsertAll(speakers: List<Speaker>)

    @Query("DELETE FROM speakers")
    suspend fun deleteAll()

    @Transaction
    suspend fun replaceAll(speakers: List<Speaker>) {
        deleteAll()
        upsertAll(speakers)
    }
}
