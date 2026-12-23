package com.osi.otomobil.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CarDao {

    @Query("SELECT * FROM cars ORDER BY id DESC")
    fun getAllCars(): Flow<List<CarEntity>>

    @Query("""
        SELECT * FROM cars
        WHERE ownerUserId = :userId
        ORDER BY id DESC
    """)
    fun getMyListings(userId: Int): Flow<List<CarEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCar(car: CarEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllCars(cars: List<CarEntity>)

    @Update
    suspend fun updateCar(car: CarEntity)

    @Query("""
        UPDATE cars
        SET imageUrl = :imageUrl
        WHERE brand = :brand
        AND model = :model
        AND ownerUserId IS NULL
        AND (imageUrl IS NULL OR imageUrl = '')
    """)
    suspend fun updateSampleCarImage(
        brand: String,
        model: String,
        imageUrl: String
    )

    @Query("""
        UPDATE cars SET
            year = :year,
            km = :km,
            price = :price,
            fuel = :fuel,
            transmission = :transmission,
            description = :description,
            city = :city,
            district = :district
        WHERE brand = :brand
        AND model = :model
        AND ownerUserId IS NULL
    """)
    suspend fun updateSampleCarDetails(
        brand: String,
        model: String,
        year: Int,
        km: Int,
        price: Long,
        fuel: String,
        transmission: String,
        description: String,
        city: String,
        district: String
    )

    @Query("""
        DELETE FROM cars
        WHERE id = :carId AND ownerUserId = :userId
    """)
    suspend fun deleteMyCar(carId: Int, userId: Int)

    @Query("""
        UPDATE cars SET
            brand = :brand,
            model = :model,
            year = :year,
            km = :km,
            price = :price,
            fuel = :fuel,
            transmission = :transmission,
            description = :description,
            imageUrl = :imageUrl,
            city = :city,
            district = :district,
            phoneNumber = :phoneNumber
        WHERE id = :carId AND ownerUserId = :userId
    """)
    suspend fun updateMyCar(
        carId: Int,
        userId: Int,
        brand: String,
        model: String,
        year: Int,
        km: Int,
        price: Long,
        fuel: String,
        transmission: String,
        description: String,
        imageUrl: String?,
        city: String,
        district: String,
        phoneNumber: String
    )

    @Query("DELETE FROM cars")
    suspend fun deleteAllCars()

    @Delete
    suspend fun deleteCar(car: CarEntity)
}