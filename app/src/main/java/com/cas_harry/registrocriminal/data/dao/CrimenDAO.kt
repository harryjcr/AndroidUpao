package com.cas_harry.registrocriminal.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.cas_harry.registrocriminal.data.modelo.Crimen
import kotlinx.coroutines.flow.Flow
import java.util.UUID

@Dao
interface CrimenDAO {
    @Query("SELECT * FROM crimen")
    fun getCrimenes(): Flow<List<Crimen>>

    @Query("SELECT * FROM crimen WHERE id=(:id)")
    suspend fun getCrimen(id: UUID): Crimen

    @Insert
    suspend fun ingresarCrimen(crimen: Crimen)

    @Update
    suspend fun actualizarCrimen(crimen: Crimen)

    @Delete
    suspend fun eliminarCrimen(crimen: Crimen)

    @Query("DELETE FROM crimen")
    suspend fun deleteAllCrimenes()
}