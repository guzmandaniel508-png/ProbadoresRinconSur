package com.rinconsur.probadores.repository.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.rinconsur.probadores.repository.models.RegistroConProbador
import com.rinconsur.probadores.repository.models.RegistroUso
import kotlinx.coroutines.flow.Flow

@Dao
interface RegistroUsoDao {
    @Insert
    suspend fun insert(registro: RegistroUso): Long

    @Query("SELECT * FROM registros_uso WHERE id = :id")
    suspend fun getById(id: Int): RegistroUso?

    @Update
    suspend fun update(registro: RegistroUso)

    /** Inserta o reemplaza (según el id): guarda en Room lo que devolvió el microservicio. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(registro: RegistroUso)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(registros: List<RegistroUso>)

    @Query("DELETE FROM registros_uso")
    suspend fun deleteAll()

    @Delete
    suspend fun delete(registro: RegistroUso)

    @Query(
        "SELECT r.*, p.codigo AS codigo, p.zona AS zona FROM registros_uso r " +
                "INNER JOIN probadores p ON p.id = r.probadorId ORDER BY r.fin DESC"
    )
    fun getAll(): Flow<List<RegistroConProbador>>

    /** Duración promedio de uso en segundos (null si aún no hay historial). */
    @Query("SELECT AVG(duracionSeg) FROM registros_uso")
    fun promedioDuracionSeg(): Flow<Double?>
}
