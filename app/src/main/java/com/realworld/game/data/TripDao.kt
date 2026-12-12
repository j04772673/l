package com.realworld.game.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TripDao {
    @Insert suspend fun insertTrip(trip: TripEntity): Long
    @Insert suspend fun insertPoint(point: TrackPointEntity)

    @Query(
        "UPDATE trips SET endTime = :end, distanceM = :dist, movingSec = :moving, " +
            "elapsedSec = :elapsed, avgMph = :avg, maxMph = :max, finished = 1 WHERE id = :id"
    )
    suspend fun finishTrip(
        id: Long, end: Long, dist: Double, moving: Long, elapsed: Long, avg: Double, max: Double
    )

    @Query("DELETE FROM trips WHERE id = :id") suspend fun deleteTrip(id: Long)

    @Query("SELECT * FROM trips WHERE finished = 1 ORDER BY startTime DESC")
    fun observeFinished(): Flow<List<TripEntity>>
}
