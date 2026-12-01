package com.rinconsur.probadores

import com.rinconsur.probadores.repository.models.RegistroUso
import com.rinconsur.probadores.repository.retrofit.RegistroUsoApiService
import com.rinconsur.probadores.repository.retrofit.RetrofitClient
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Dos pruebas de Retrofit con servidor falso.
 * MockWebServer = servidor HTTP falso dentro de la prueba (reemplaza a Spring Boot).
 * MockResponse  = la respuesta simulada que le pedimos que devuelva.
 */
class RegistroUsoApiServiceTest {

    private lateinit var servidor: MockWebServer
    private lateinit var api: RegistroUsoApiService

    @Before
    fun preparar() {
        servidor = MockWebServer()
        servidor.start()
        api = RetrofitClient.crearApi(servidor.url("/").toString())
    }

    @After
    fun limpiar() {
        servidor.shutdown()
    }

    // Prueba 1: GET. Retrofit pide la lista y Gson convierte el JSON en el data class
    @Test
    fun obtenerRegistros_hacePeticionGet_yConvierteElJson() {
        servidor.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody("""[{"id":7,"probadorId":2,"inicio":1000,"fin":601000,"prendas":3,"duracionSeg":600}]""")
        )

        val lista = runBlocking { api.obtenerRegistros() }
        val peticion = servidor.takeRequest()

        assertEquals("GET", peticion.method)
        assertEquals("/api/registros", peticion.path)
        assertEquals(1, lista.size)
        assertEquals(3, lista[0].prendas)
    }

    // Prueba 2: POST. Retrofit envía el data class como JSON y lee el id que asigna el servidor
    @Test
    fun crearRegistro_hacePeticionPost_conElJson_yDevuelveElIdAsignado() {
        servidor.enqueue(
            MockResponse()
                .setResponseCode(201)
                .setHeader("Content-Type", "application/json")
                .setBody("""{"id":15,"probadorId":2,"inicio":1000,"fin":601000,"prendas":3,"duracionSeg":600}""")
        )
        val nuevo = RegistroUso(probadorId = 2, inicio = 1000, fin = 601000, prendas = 3, duracionSeg = 600)

        val guardado = runBlocking { api.crearRegistro(nuevo) }
        val peticion = servidor.takeRequest()

        assertEquals("POST", peticion.method)
        assertEquals("/api/registros", peticion.path)
        assertTrue(peticion.body.readUtf8().contains("\"prendas\":3"))
        assertEquals(15, guardado.id)
    }
}

