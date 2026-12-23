package com.osi.otomobil.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cars")
data class CarEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val brand: String,
    val model: String,
    val year: Int,
    val km: Int,
    val price: Long,
    val fuel: String,
    val transmission: String,
    val description: String,
    val imageUrl: String? = null,

    @ColumnInfo(defaultValue = "''")
    val city: String = "",

    @ColumnInfo(defaultValue = "''")
    val district: String = "",

    // İlan sahibinin WhatsApp telefon numarası.
    @ColumnInfo(defaultValue = "''")
    val phoneNumber: String = "",

    // Eski sistemle uyumluluk için korunuyor.
    val isFavorite: Boolean = false,

    val isMyListing: Boolean = false,

    // İlanın sahibi olan kullanıcının ID bilgisi.
    val ownerUserId: Int? = null
)