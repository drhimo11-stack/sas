package com.shield.app.stats

import java.util.Calendar
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

data class StatsSnapshot(
    val today: Int,
    val week: Int,
    val total: Int,
    val topHosts: List<HostCount>
)

class StatsRepository(private val dao: BlockedAttemptDao) {
    suspend fun record(host: String, timestamp: Long = System.currentTimeMillis()) {
        dao.insert(BlockedAttempt(host = host, timestamp = timestamp))
    }

    fun stats(): Flow<StatsSnapshot> {
        val day = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }
        val week = Calendar.getInstance().apply {
            firstDayOfWeek = Calendar.SATURDAY
            set(Calendar.DAY_OF_WEEK, firstDayOfWeek)
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }
        return combine(
            dao.countBetween(day.timeInMillis, day.timeInMillis + 86_400_000L),
            dao.countBetween(week.timeInMillis, System.currentTimeMillis() + 1),
            dao.totalCount(),
            dao.topHosts()
        ) { today, weekCount, total, top ->
            StatsSnapshot(today, weekCount, total, top)
        }
    }
}
