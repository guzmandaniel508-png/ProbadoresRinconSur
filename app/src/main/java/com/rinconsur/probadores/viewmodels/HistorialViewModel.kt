package com.rinconsur.probadores.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.rinconsur.probadores.repository.data.AppDatabase
import com.rinconsur.probadores.repository.models.RegistroConProbador
import com.rinconsur.probadores.repository.models.RegistroUso
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

/** Historial de usos de probadores (para medir tiempos y detectar cuellos de botella). */
class HistorialViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AppDatabase.getDatabase(application).registroUsoDao()

    val registros: StateFlow<List<RegistroConProbador>> = dao.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun eliminar(registro: RegistroUso) {
        viewModelScope.launch(Dispatchers.IO) { dao.delete(registro) }
    }
}
