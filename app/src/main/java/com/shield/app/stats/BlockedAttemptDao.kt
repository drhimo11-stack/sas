package com.shield.app.stats

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BlockedAttemptDao {
    @Insert
    suspend fun insert(attempt: BlockedAttempt)

    @Query("SELECT COUNT(*) FROM blocked_attempts WHERE timestamp >= :start AND timestamp < :end")
    fun countBetween(start: Long, end: Long): Flow<Int>

    @Query("SELECT COUNT(*) FROM blocked_attempts")
    fun totalCount(): Flow<Int>

    @Query("SELECT host, COUNT(*) AS count FROM blocked_attempts GROUP BY host ORDER BY count DESC LIMIT 10")
    fun topHosts(): Flow<List<HostCount>>
}

data class HostCount(val host: String, val count: Int)
