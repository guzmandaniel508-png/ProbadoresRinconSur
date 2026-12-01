package com.rinconsur.probadores.repository.data

import androidx.room.withTransaction
import com.rinconsur.probadores.repository.models.RegistroConProbador
import com.rinconsur.probadores.repository.models.RegistroUso
import com.rinconsur.probadores.repository.retrofit.RegistroUsoApiService
import kotlinx.coroutines.flow.Flow
import retrofit2.HttpException
import java.io.IOException

/**
 * Repositorio de RegistroUso: une el microservicio (Retrofit) con la caché local (Room).
 *
 *  - La FUENTE DE VERDAD es el microservicio (MySQL).
 *  - Room guarda una copia para mostrar la lista rápido y sin conexión.
 *  - Escritura: primero se llama al servidor; solo si responde bien se actualiza Room.
 *  - Todas las funciones devuelven Result: la UI decide qué mensaje mostrar si falla.
 */
class RegistroUsoRepository(
    private val db: AppDatabase,
    private val api: RegistroUsoApiService
) {
    private val dao = db.registroUsoDao()

    /** La lista que ve la pantalla sale siempre de Room (se actualiza sola con Flow). */
    fun observar(): Flow<List<RegistroConProbador>> = dao.getAll()

    suspend fun obtenerLocal(id: Int): RegistroUso? = dao.getById(id)

    /** GET: trae todo del servidor y reemplaza la copia local (en una transacción). */
    suspend fun sincronizar(): Result<Unit> = runCatching {
        val remotos = api.obtenerRegistros()
        // Room exige que el probador exista (clave foránea): se descartan los que no estén aquí
        val idsProbadores = db.probadorDao().getIds().toSet()
        val validos = remotos.filter { it.probadorId in idsProbadores }
        db.withTransaction {
            dao.deleteAll()
            dao.insertAll(validos)
        }
    }

    /** POST: el servidor genera el id; se guarda en Room el registro que devuelve. */
    suspend fun crear(registro: RegistroUso): Result<RegistroUso> = runCatching {
        val guardado = api.crearRegistro(registro.copy(id = 0))
        dao.upsert(guardado)
        guardado
    }

    /** PUT: actualiza en el servidor y luego en Room. */
    suspend fun actualizar(registro: RegistroUso): Result<RegistroUso> = runCatching {
        val guardado = api.actualizarRegistro(registro.id, registro)
        dao.upsert(guardado)
        guardado
    }

    /** DELETE: borra en el servidor y luego en Room (si ya no existía en el servidor, 404, igual se borra). */
    suspend fun eliminar(registro: RegistroUso): Result<Unit> = runCatching {
        val respuesta = api.eliminarRegistro(registro.id)
        if (!respuesta.isSuccessful && respuesta.code() != 404) throw HttpException(respuesta)
        dao.delete(registro)
    }
}

/** Convierte una excepción de red en un mensaje entendible para el usuario. */
fun mensajeDeError(error: Throwable?): String = when (error) {
    is HttpException -> "el servidor respondió con error ${error.code()}"
    is IOException -> "no hay conexión con el servidor"
    null -> "error desconocido"
    else -> error.message ?: "error desconocido"
}