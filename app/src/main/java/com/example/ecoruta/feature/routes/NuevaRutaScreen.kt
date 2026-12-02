package com.example.ecoruta.feature.routes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ecoruta.core.database.EstacionEntity
import com.example.ecoruta.feature.auth.SessionState
import com.example.ecoruta.ui.components.BadgeLineaCdmx
import com.example.ecoruta.ui.components.TarjetaSenaletica
import java.util.Locale

private val MEDIOS_DISPONIBLES = listOf("Metro", "Metrobús", "Trolebús", "Camión")
private val DIAS_DISPONIBLES = listOf("Lun", "Mar", "Mié", "Jue", "Vie", "Sáb", "Dom")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NuevaRutaScreen(
    estaciones: List<EstacionEntity>,
    session: SessionState,
    onGuardarRuta: (
        nombre: String,
        origenId: String,
        destinoId: String,
        mediosTransporte: List<String>,
        diasSemana: List<String>,
        horaSalida: String,
        alertasActivas: Boolean
    ) -> Unit,
    onRegresar: () -> Unit
) {
    var nombre by rememberSaveable { mutableStateOf("") }
    var origenId by rememberSaveable { mutableStateOf(estaciones.firstOrNull()?.id.orEmpty()) }
    var destinoId by rememberSaveable {
        mutableStateOf(estaciones.getOrNull(1)?.id.orEmpty())
    }
    var hora by rememberSaveable { mutableIntStateOf(7) }
    var minuto by rememberSaveable { mutableIntStateOf(30) }
    var alertasActivas by rememberSaveable { mutableStateOf(true) }
    var mostrarSelectorHora by remember { mutableStateOf(false) }
    var mensajeError by remember { mutableStateOf<String?>(null) }

    val mediosSeleccionados = remember { mutableStateListOf("Metro") }
    val diasSeleccionados = remember { mutableStateListOf("Lun", "Mar", "Mié", "Jue", "Vie") }

    if (origenId.isEmpty() && estaciones.isNotEmpty()) {
        origenId = estaciones.first().id
    }
    if (destinoId.isEmpty() && estaciones.size > 1) {
        destinoId = estaciones[1].id
    }

    val estacionOrigen = estaciones.find { it.id == origenId }
    val estacionDestino = estaciones.find { it.id == destinoId }
    val horaFormateada = String.format(Locale.getDefault(), "%02d:%02d", hora, minuto)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Nueva ruta habitual",
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onRegresar) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Regresar"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = nombre,
                onValueChange = {
                    nombre = it
                    mensajeError = null
                },
                label = { Text("Nombre de la ruta") },
                placeholder = { Text("Ej. Casa a UPIICSA") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            SelectorEstacionDropdown(
                etiqueta = "Estación de origen",
                seleccionada = estacionOrigen,
                estaciones = estaciones,
                onSeleccionar = {
                    origenId = it.id
                    mensajeError = null
                }
            )

            SelectorEstacionDropdown(
                etiqueta = "Estación de destino",
                seleccionada = estacionDestino,
                estaciones = estaciones,
                onSeleccionar = {
                    destinoId = it.id
                    mensajeError = null
                }
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Medios de transporte",
                    style = MaterialTheme.typography.titleSmall
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MEDIOS_DISPONIBLES.forEach { medio ->
                        val seleccionado = medio in mediosSeleccionados
                        FilterChip(
                            selected = seleccionado,
                            onClick = {
                                if (seleccionado) {
                                    mediosSeleccionados.remove(medio)
                                } else {
                                    mediosSeleccionados.add(medio)
                                }
                                mensajeError = null
                            },
                            label = { Text(medio, fontWeight = FontWeight.Bold) },
                            shape = RoundedCornerShape(8.dp)
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Días de la semana",
                    style = MaterialTheme.typography.titleSmall
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DIAS_DISPONIBLES.forEach { dia ->
                        val seleccionado = dia in diasSeleccionados
                        FilterChip(
                            selected = seleccionado,
                            onClick = {
                                if (seleccionado) {
                                    diasSeleccionados.remove(dia)
                                } else {
                                    diasSeleccionados.add(dia)
                                }
                                mensajeError = null
                            },
                            label = { Text(dia, fontWeight = FontWeight.Bold) },
                            shape = RoundedCornerShape(8.dp)
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Hora habitual de salida",
                    style = MaterialTheme.typography.titleSmall
                )
                TarjetaSenaletica(
                    colorBarraLateral = MaterialTheme.colorScheme.primary,
                    contentPadding = PaddingValues(14.dp),
                    onClick = { mostrarSelectorHora = true }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Schedule,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = horaFormateada,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Text(
                            text = "CAMBIAR",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 12.dp)
                ) {
                    Text(
                        text = "Alertas activas",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Recibe avisos de saturación antes de tu horario de salida.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = alertasActivas,
                    onCheckedChange = { alertasActivas = it }
                )
            }

            Text(
                text = if (session is SessionState.Autenticado) {
                    "Esta ruta se guardará localmente y se sincronizará con Firestore."
                } else {
                    "Esta ruta se guardará de forma local en este dispositivo."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (mensajeError != null) {
                Text(
                    text = mensajeError!!,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = {
                    when {
                        nombre.isBlank() -> {
                            mensajeError = "Ingresa un nombre para identificar tu ruta."
                        }
                        origenId.isBlank() || destinoId.isBlank() -> {
                            mensajeError = "Selecciona las estaciones de origen y destino."
                        }
                        origenId == destinoId -> {
                            mensajeError = "La estación de origen y destino deben ser diferentes."
                        }
                        mediosSeleccionados.isEmpty() -> {
                            mensajeError = "Selecciona al menos un medio de transporte."
                        }
                        diasSeleccionados.isEmpty() -> {
                            mensajeError = "Selecciona al menos un día de la semana."
                        }
                        else -> {
                            val diasOrdenados = DIAS_DISPONIBLES.filter { it in diasSeleccionados }
                            onGuardarRuta(
                                nombre,
                                origenId,
                                destinoId,
                                mediosSeleccionados.toList(),
                                diasOrdenados,
                                horaFormateada,
                                alertasActivas
                            )
                        }
                    }
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("GUARDAR RUTA", fontWeight = FontWeight.ExtraBold)
            }
        }
    }

    if (mostrarSelectorHora) {
        val timePickerState = rememberTimePickerState(
            initialHour = hora,
            initialMinute = minuto,
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { mostrarSelectorHora = false },
            title = { Text("Selecciona hora de salida") },
            text = { TimePicker(state = timePickerState) },
            confirmButton = {
                Button(
                    onClick = {
                        hora = timePickerState.hour
                        minuto = timePickerState.minute
                        mostrarSelectorHora = false
                    },
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Aceptar")
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarSelectorHora = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SelectorEstacionDropdown(
    etiqueta: String,
    seleccionada: EstacionEntity?,
    estaciones: List<EstacionEntity>,
    onSeleccionar: (EstacionEntity) -> Unit
) {
    var expandido by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expandido,
        onExpandedChange = { expandido = it }
    ) {
        OutlinedTextField(
            value = seleccionada?.let { "${it.nombre} (${it.linea})" } ?: "",
            onValueChange = {},
            readOnly = true,
            label = { Text(etiqueta) },
            placeholder = { Text("Selecciona una estación") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandido) },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
        )

        ExposedDropdownMenu(
            expanded = expandido,
            onDismissRequest = { expandido = false }
        ) {
            estaciones.forEach { estacion ->
                DropdownMenuItem(
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = estacion.nombre,
                                style = MaterialTheme.typography.titleSmall
                            )
                            BadgeLineaCdmx(lineaTexto = estacion.linea)
                        }
                    },
                    onClick = {
                        onSeleccionar(estacion)
                        expandido = false
                    }
                )
            }
        }
    }
}
