
package com.osi.otomobil.data

import androidx.room.Entity

@Entity(
    tableName = "favorites",
    primaryKeys = ["userId", "carId"]
)
data class FavoriteEntity(
    val userId: Int,
    val carId: Int
)
