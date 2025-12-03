package com.cas_harry.registrocriminal.data.repositorio

import android.content.Context
import androidx.room.Room
import kotlinx.coroutines.flow.Flow
import java.util.UUID
import com.cas_harry.registrocriminal.data.database.CrimenDatabase
import com.cas_harry.registrocriminal.data.database.migration_1_2
import com.cas_harry.registrocriminal.data.database.migration_2_3
import com.cas_harry.registrocriminal.data.modelo.Crimen

private const val DATABASE_NAME = "crimen-database"

class CrimenRepository private constructor(context: Context) {

    private val database: CrimenDatabase = Room.databaseBuilder(
        context.applicationContext,
        CrimenDatabase::class.java,
        DATABASE_NAME
    ).addMigrations(migration_1_2, migration_2_3)
    .build()

    fun getCrimenes(): Flow<List<Crimen>> = database.crimenDAO().getCrimenes()

    suspend fun getCrimen(id: UUID): Crimen = database.crimenDAO().getCrimen(id)

    suspend fun ingresarCrimen(crimen: Crimen) {
        database.crimenDAO().ingresarCrimen(crimen)
    }

    suspend fun actualizarCrimen(crimen: Crimen) {
        database.crimenDAO().actualizarCrimen(crimen)
    }

    suspend fun eliminarCrimen(crimen: Crimen) {
        database.crimenDAO().eliminarCrimen(crimen)
    }

    suspend fun deleteAllCrimenes() {
        database.crimenDAO().deleteAllCrimenes()
    }

    companion object {
        private var INSTANCIA: CrimenRepository? = null

        fun inicializar(context: Context) {
            if (INSTANCIA == null) {
                INSTANCIA = CrimenRepository(context)
            }
        }

        fun get(): CrimenRepository {
            return INSTANCIA
                ?: throw IllegalStateException("Debe inicializar el repositorio")
        }
    }
}