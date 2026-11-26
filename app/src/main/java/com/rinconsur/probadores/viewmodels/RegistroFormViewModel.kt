package com.rinconsur.probadores.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.rinconsur.probadores.repository.data.AppDatabase
import com.rinconsur.probadores.repository.models.Probador
import com.rinconsur.probadores.repository.models.RegistroUso
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class RegistroFormUi(
    val id: Int = 0,
    val probadorId: Int? = null,
    val prendas: String = "",
    val duracionMin: String = "",
    val probadorError: String? = null,
    val prendasError: String? = null,
    val duracionError: String? = null,
    val terminado: Boolean = false
) {
    val esEdicion: Boolean get() = id > 0
}

/** Formulario para crear / editar un registro del historial de uso (CRUD de RegistroUso). */
class RegistroFormViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val dao = db.registroUsoDao()

    val probadores: StateFlow<List<Probador>> = db.probadorDao().getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _ui = MutableStateFlow(RegistroFormUi())
    val ui: StateFlow<RegistroFormUi> = _ui.asStateFlow()

    private var original: RegistroUso? = null
    private var cargado = false

    fun cargar(id: Int) {
        if (cargado) return
        cargado = true
        if (id <= 0) return
        viewModelScope.launch {
            val r = withContext(Dispatchers.IO) { dao.getById(id) } ?: return@launch
            original = r
            _ui.update {
                it.copy(
                    id = r.id,
                    probadorId = r.probadorId,
                    prendas = r.prendas.toString(),
                    duracionMin = (r.duracionSeg / 60).toString()
                )
            }
        }
    }

    fun onProbadorChange(id: Int) = _ui.update {
        it.copy(probadorId = id, probadorError = Validaciones.validarSeleccion(id, "Seleccione un probador"))
    }

    fun onPrendasChange(v: String) = _ui.update {
        val x = v.filter { c -> c.isDigit() }.take(2)
        it.copy(prendas = x, prendasError = Validaciones.validarPrendas(x))
    }

    fun onDuracionChange(v: String) = _ui.update {
        val x = v.filter { c -> c.isDigit() }.take(3)
        it.copy(duracionMin = x, duracionError = Validaciones.validarDuracionMin(x))
    }

    fun guardar() {
        val s = _ui.value
        val probError = Validaciones.validarSeleccion(s.probadorId, "Seleccione un probador")
        val prendasError = Validaciones.validarPrendas(s.prendas)
        val duracionError = Validaciones.validarDuracionMin(s.duracionMin)
        if (probError != null || prendasError != null || duracionError != null) {
            _ui.update {
                it.copy(probadorError = probError, prendasError = prendasError, duracionError = duracionError)
            }
            return
        }
        val duracionSeg = s.duracionMin.trim().toLong() * 60
        viewModelScope.launch(Dispatchers.IO) {
            val base = original
            if (base != null) { // UPDATE
                dao.update(
                    base.copy(
                        probadorId = s.probadorId!!,
                        prendas = s.prendas.trim().toInt(),
                        duracionSeg = duracionSeg,
                        fin = base.inicio + duracionSeg * 1000
                    )
                )
            } else { // CREATE
                val fin = System.currentTimeMillis()
                dao.insert(
                    RegistroUso(
                        probadorId = s.probadorId!!,
                        inicio = fin - duracionSeg * 1000,
                        fin = fin,
                        prendas = s.prendas.trim().toInt(),
                        duracionSeg = duracionSeg
                    )
                )
            }
            _ui.update { it.copy(terminado = true) }
        }
    }
}


