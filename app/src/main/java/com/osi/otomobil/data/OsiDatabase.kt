package com.osi.otomobil.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        CarEntity::class,
        UserEntity::class,
        FavoriteEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class OsiDatabase : RoomDatabase() {

    abstract fun carDao(): CarDao

    abstract fun userDao(): UserDao

    abstract fun favoriteDao(): FavoriteDao

    companion object {

        @Volatile
        private var INSTANCE: OsiDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {

                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS users (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        name TEXT NOT NULL,
                        email TEXT NOT NULL,
                        passwordHash TEXT NOT NULL,
                        passwordSalt TEXT NOT NULL
                    )
                """.trimIndent())

                db.execSQL("""
                    CREATE UNIQUE INDEX IF NOT EXISTS
                    index_users_email ON users(email)
                """.trimIndent())
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {

                db.execSQL(
                    "ALTER TABLE cars ADD COLUMN ownerUserId INTEGER"
                )

                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS favorites (
                        userId INTEGER NOT NULL,
                        carId INTEGER NOT NULL,
                        PRIMARY KEY(userId, carId)
                    )
                """.trimIndent())

                db.execSQL("""
                    UPDATE cars
                    SET ownerUserId = (
                        SELECT MIN(id) FROM users
                    )
                    WHERE isMyListing = 1
                    AND EXISTS (SELECT 1 FROM users)
                """.trimIndent())

                db.execSQL("""
                    INSERT OR IGNORE INTO favorites (userId, carId)
                    SELECT (SELECT MIN(id) FROM users), id
                    FROM cars
                    WHERE isFavorite = 1
                    AND EXISTS (SELECT 1 FROM users)
                """.trimIndent())

                db.execSQL("UPDATE cars SET isFavorite = 0")
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {

                db.execSQL("""
                    ALTER TABLE cars
                    ADD COLUMN city TEXT NOT NULL DEFAULT ''
                """.trimIndent())

                db.execSQL("""
                    ALTER TABLE cars
                    ADD COLUMN district TEXT NOT NULL DEFAULT ''
                """.trimIndent())
            }
        }

        // 4. sürümden 5. sürüme: ilan telefon numarası.
        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {

                db.execSQL("""
                    ALTER TABLE cars
                    ADD COLUMN phoneNumber TEXT NOT NULL DEFAULT ''
                """.trimIndent())
            }
        }

        fun getDatabase(context: Context): OsiDatabase {
            return INSTANCE ?: synchronized(this) {

                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    OsiDatabase::class.java,
                    "osi_database"
                )
                    .addMigrations(
                        MIGRATION_1_2,
                        MIGRATION_2_3,
                        MIGRATION_3_4,
                        MIGRATION_4_5
                    )
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}