package com.rinconsur.probadores.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.rinconsur.probadores.repository.data.AppDatabase
import com.rinconsur.probadores.repository.data.RegistroUsoRepository
import com.rinconsur.probadores.repository.data.mensajeDeError
import com.rinconsur.probadores.repository.models.RegistroConProbador
import com.rinconsur.probadores.repository.models.RegistroUso
import com.rinconsur.probadores.repository.retrofit.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Historial de usos: lista (Room) sincronizada con el microservicio (Retrofit) y eliminación remota. */
class HistorialViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = RegistroUsoRepository(AppDatabase.getDatabase(application), RetrofitClient.instance)

    val registros: StateFlow<List<RegistroConProbador>> = repo.observar()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando.asStateFlow()

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()
    fun limpiarMensaje() { _mensaje.value = null }

    init { sincronizar() }

    /** GET al microservicio y actualiza la copia local. */
    fun sincronizar() {
        viewModelScope.launch {
            _cargando.value = true
            repo.sincronizar().onFailure {
                _mensaje.value = "No se pudo sincronizar: ${mensajeDeError(it)}. Se muestran datos locales."
            }
            _cargando.value = false
        }
    }

    /** DELETE en el microservicio y luego en Room. */
    fun eliminar(registro: RegistroUso) {
        viewModelScope.launch {
            repo.eliminar(registro)
                .onSuccess { _mensaje.value = "Registro eliminado" }
                .onFailure { _mensaje.value = "No se pudo eliminar: ${mensajeDeError(it)}" }
        }
    }
}