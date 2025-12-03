package com.cas_harry.registrocriminal.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.cas_harry.registrocriminal.data.dao.CrimenDAO
import com.cas_harry.registrocriminal.data.modelo.Crimen
import com.cas_harry.registrocriminal.data.modelo.CrimenTypeConverter

@Database(entities = [Crimen::class], version = 3)
@TypeConverters(CrimenTypeConverter::class)
abstract class CrimenDatabase : RoomDatabase() {
    abstract fun crimenDAO(): CrimenDAO
}

// Migración de versión 1 a 2: Agregar campo sospechoso
val migration_1_2 = object : Migration(1,2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "ALTER TABLE Crimen ADD COLUMN sospechoso TEXT NOT NULL DEFAULT ''"
        )
    }
}

// Migración de versión 2 a 3: Agregar campo numeroSospechoso
val migration_2_3 = object : Migration(2,3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "ALTER TABLE Crimen ADD COLUMN numeroSospechoso TEXT NOT NULL DEFAULT ''"
        )
    }
}