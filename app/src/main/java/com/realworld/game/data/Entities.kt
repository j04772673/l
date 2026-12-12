package com.realworld.game.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "trips")
data class TripEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val vehicle: String,
    val startTime: Long,
    val endTime: Long = 0,
    val distanceM: Double = 0.0,
    val movingSec: Long = 0,
    val elapsedSec: Long = 0,
    val avgMph: Double = 0.0,
    val maxMph: Double = 0.0,
    val finished: Boolean = false
)

@Entity(
    tableName = "track_points",
    foreignKeys = [ForeignKey(
        entity = TripEntity::class,
        parentColumns = ["id"],
        childColumns = ["tripId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("tripId")]
)
data class TrackPointEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tripId: Long,
    val lat: Double,
    val lon: Double,
    val time: Long,
    val accuracy: Float,
    val speedMph: Double
)
