package com.rinconsur.probadores.view.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.MeetingRoom
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rinconsur.probadores.view.utils.AnimacionEntradaFormulario
import com.rinconsur.probadores.view.utils.CampoDesplegable
import com.rinconsur.probadores.view.utils.CampoTexto
import com.rinconsur.probadores.viewmodels.RegistroFormViewModel

@Composable
fun RegistroFormScreen(
    registroId: Int,
    onDone: () -> Unit,
    viewModel: RegistroFormViewModel = viewModel()
) {
    val ui by viewModel.ui.collectAsStateWithLifecycle()
    val probadores by viewModel.probadores.collectAsStateWithLifecycle()
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(registroId) {
        viewModel.cargar(registroId)
        visible = true
    }
    LaunchedEffect(ui.terminado) { if (ui.terminado) onDone() }

    AnimacionEntradaFormulario(visible = visible) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                if (ui.esEdicion) "Editar registro" else "Nuevo registro",
                style = MaterialTheme.typography.headlineMedium
            )

            CampoDesplegable(
                value = probadores.firstOrNull { it.id == ui.probadorId }?.let { "${it.codigo} · ${it.zona}" } ?: "",
                label = "Probador",
                icono = Icons.Default.MeetingRoom,
                opciones = probadores.map { "${it.codigo} · ${it.zona}" },
                error = ui.probadorError,
                onSeleccion = { viewModel.onProbadorChange(probadores[it].id) }
            )
            CampoTexto(
                value = ui.prendas,
                onValueChange = viewModel::onPrendasChange,
                label = "Cantidad de prendas",
                icono = Icons.Default.Checkroom,
                error = ui.prendasError,
                ayuda = "Entre 1 y 10 prendas",
                keyboardType = KeyboardType.Number
            )
            CampoTexto(
                value = ui.duracionMin,
                onValueChange = viewModel::onDuracionChange,
                label = "Duración (minutos)",
                icono = Icons.Default.Timer,
                error = ui.duracionError,
                ayuda = "Entre 1 y 240 minutos",
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done
            )

            ui.errorServidor?.let { Text(it, color = MaterialTheme.colorScheme.error) }

            Button(
                onClick = viewModel::guardar,
                enabled = !ui.guardando,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    when {
                        ui.guardando -> "Guardando en el servidor..."
                        ui.esEdicion -> "Guardar cambios"
                        else -> "Crear registro"
                    }
                )
            }
            OutlinedButton(onClick = onDone, modifier = Modifier.fillMaxWidth()) { Text("Cancelar") }
        }
    }
}


