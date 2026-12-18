package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        PlotEntity::class,
        LivestockEntity::class,
        FarmTaskEntity::class,
        SupplyEntity::class,
        TransactionEntity::class,
        RecordEventEntity::class,
        FarmContactEntity::class,
        FarmReminderEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AgroDatabase : RoomDatabase() {
    abstract fun agroDao(): AgroDao

    companion object {
        @Volatile
        private var INSTANCE: AgroDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE parcelas ADD COLUMN tipoCultivo TEXT NOT NULL DEFAULT 'Cereales y Granos'"
                )
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE parcelas ADD COLUMN fotoPath TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE ganado ADD COLUMN fotoPath TEXT NOT NULL DEFAULT ''")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `bitacora_eventos` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `ownerType` TEXT NOT NULL,
                        `ownerId` INTEGER NOT NULL,
                        `titulo` TEXT NOT NULL,
                        `detalle` TEXT NOT NULL,
                        `fecha` TEXT NOT NULL,
                        `creadoEn` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `contactos` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `nombre` TEXT NOT NULL,
                        `rol` TEXT NOT NULL,
                        `telefono` TEXT NOT NULL,
                        `saldoPendiente` REAL NOT NULL,
                        `nota` TEXT NOT NULL,
                        `actualizadoEn` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `recordatorios` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `titulo` TEXT NOT NULL,
                        `categoria` TEXT NOT NULL,
                        `fechaMs` INTEGER NOT NULL,
                        `fechaTexto` TEXT NOT NULL,
                        `repetirDias` INTEGER NOT NULL,
                        `activo` INTEGER NOT NULL,
                        `creadoEn` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): AgroDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AgroDatabase::class.java,
                    "agrogestion_db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
