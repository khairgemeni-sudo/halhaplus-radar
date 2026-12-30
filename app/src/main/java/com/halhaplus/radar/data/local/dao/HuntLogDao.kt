package com.halhaplus.radar.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.halhaplus.radar.data.local.entity.HuntLogEntity
import com.halhaplus.radar.data.local.entity.HuntStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface HuntLogDao {
    @Query("SELECT * FROM hunt_logs ORDER BY timestamp DESC")
    fun observeAllLogs(): Flow<List<HuntLogEntity>>

    @Query("SELECT * FROM hunt_logs ORDER BY timestamp DESC LIMIT :limit")
    fun observeRecentLogs(limit: Int): Flow<List<HuntLogEntity>>

    @Query("SELECT COUNT(*) FROM hunt_logs WHERE timestamp >= :startOfDayMillis")
    fun observeTodayHuntsCount(startOfDayMillis: Long): Flow<Int>

    @Query(
        "SELECT COUNT(*) FROM hunt_logs WHERE status = :repliedStatus AND timestamp >= :startOfDayMillis"
    )
    fun observeTodayRepliedCount(
        startOfDayMillis: Long,
        repliedStatus: String = HuntStatus.REPLIED
    ): Flow<Int>

    @Query(
        "SELECT COUNT(*) FROM hunt_logs WHERE status = :repliedStatus AND timestamp >= :startOfDayMillis"
    )
    suspend fun getTodayRepliedCount(
        startOfDayMillis: Long,
        repliedStatus: String = HuntStatus.REPLIED
    ): Int

    @Query(
        """
        SELECT COUNT(*) FROM hunt_logs
        WHERE status = :repliedStatus
          AND timestamp >= :sinceTimestamp
          AND (
              (senderName != '' AND senderName = :senderName)
              OR (groupName != '' AND groupName = :groupName)
          )
        """
    )
    suspend fun countRecentRepliesForSenderOrGroup(
        senderName: String,
        groupName: String,
        sinceTimestamp: Long,
        repliedStatus: String = HuntStatus.REPLIED
    ): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: HuntLogEntity): Long

    @Query("UPDATE hunt_logs SET status = :status, replySent = :replySent WHERE id = :huntId")
    suspend fun updateLogReplyStatus(huntId: Long, status: String, replySent: String?)

    @Query("DELETE FROM hunt_logs")
    suspend fun clearAllLogs()
}
