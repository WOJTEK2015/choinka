package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        TreeEntity::class,
        PlacedOrnamentEntity::class,
        LightStrandEntity::class,
        CustomOrnamentEntity::class,
        PurchasedProductEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class ChoinkaDatabase : RoomDatabase() {
    abstract fun choinkaDao(): ChoinkaDao

    companion object {
        @Volatile
        private var INSTANCE: ChoinkaDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `purchased_products` (
                        `productId` TEXT NOT NULL,
                        `purchaseToken` TEXT NOT NULL,
                        `purchasedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`productId`)
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): ChoinkaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ChoinkaDatabase::class.java,
                    "choinka_studio.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
