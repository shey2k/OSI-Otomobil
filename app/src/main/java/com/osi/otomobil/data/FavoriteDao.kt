
package com.osi.otomobil.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {

    @Query("""
        SELECT carId FROM favorites
        WHERE userId = :userId
    """)
    fun getFavoriteCarIds(userId: Int): Flow<List<Int>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addFavorite(favorite: FavoriteEntity)

    @Query("""
        DELETE FROM favorites
        WHERE userId = :userId AND carId = :carId
    """)
    suspend fun removeFavorite(
        userId: Int,
        carId: Int
    )

    @Query("""
        DELETE FROM favorites
        WHERE userId = :userId
    """)
    suspend fun clearFavorites(userId: Int)
}
