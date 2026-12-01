package com.rinconsur.probadores.repository.retrofit

import com.rinconsur.probadores.repository.models.RegistroUso
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/**
 * Interfaz de Retrofit: cada función es un endpoint del microservicio Spring Boot (CRUD de RegistroUso).
 * Retrofit genera la implementación en tiempo de ejecución; las funciones son `suspend`
 * para llamarse desde corrutinas (viewModelScope) sin bloquear el hilo principal.
 * El data class RegistroUso (el mismo de Room) se convierte a/desde JSON con Gson.
 */
interface RegistroUsoApiService {

    /** READ (lista)  ->  GET /api/registros */
    @GET("api/registros")
    suspend fun obtenerRegistros(): List<RegistroUso>

    /** READ (uno)  ->  GET /api/registros/{id} */
    @GET("api/registros/{id}")
    suspend fun obtenerRegistro(@Path("id") id: Int): RegistroUso

    /** CREATE  ->  POST /api/registros  (el servidor asigna el id y lo devuelve) */
    @POST("api/registros")
    suspend fun crearRegistro(@Body registro: RegistroUso): RegistroUso

    /** UPDATE  ->  PUT /api/registros/{id} */
    @PUT("api/registros/{id}")
    suspend fun actualizarRegistro(@Path("id") id: Int, @Body registro: RegistroUso): RegistroUso

    /** DELETE  ->  DELETE /api/registros/{id}  (responde 204 sin cuerpo) */
    @DELETE("api/registros/{id}")
    suspend fun eliminarRegistro(@Path("id") id: Int): Response<Unit>
}