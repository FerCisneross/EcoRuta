package com.example.ecoruta.feature.routes

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.DirectionsTransit
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ecoruta.core.ai.RecomendacionSalidaIa
import com.example.ecoruta.core.database.RutaHabitualEntity
import com.example.ecoruta.feature.auth.SessionState
import com.example.ecoruta.ui.components.BadgeLineaCdmx
import com.example.ecoruta.ui.components.BadgeOcupacion
import com.example.ecoruta.ui.components.TarjetaSenaletica
import com.example.ecoruta.ui.theme.EcoRutaThemeTokens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MisRutasScreen(
    rutas: List<RutaConEstaciones>,
    recomendacionIa: RecomendacionSalidaIa?,
    cargandoRecomendacion: Boolean,
    session: SessionState,
    onActualizarRecomendacion: () -> Unit,
    onAgregarRuta: () -> Unit,
    onEliminarRuta: (RutaHabitualEntity) -> Unit
) {
    var rutaAEliminar by remember { mutableStateOf<RutaHabitualEntity?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TopAppBar(
            title = {
                Text(
                    text = "Mis rutas habituales",
                    style = MaterialTheme.typography.titleLarge
                )
            },
            actions = {
                Surface(
                    onClick = onAgregarRuta,
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.padding(end = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "AGREGAR",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.background
            )
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
    session: SessionState,
    onAgregarRuta: () -> Unit,
    onEliminarRuta: (RutaHabitualEntity) -> Unit,
    onRegresar: () -> Unit
) {
    var rutaAEliminar by remember { mutableStateOf<RutaHabitualEntity?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mis rutas habituales") },
                navigationIcon = {
                    IconButton(onClick = onRegresar) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Regresar"
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAgregarRuta,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Agregar ruta") }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = 96.dp
                bottom = 88.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                TarjetaRecomendacionIa(
                    recomendacion = recomendacionIa,
                    cargando = cargandoRecomendacion,
                    onActualizar = onActualizarRecomendacion
                )
            }

            item {
                TarjetaSenaletica(
                    colorBarraLateral = if (session is SessionState.Autenticado) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.outline
                    },
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = if (session is SessionState.Autenticado) {
                                Icons.Outlined.CloudDone
                            } else {
                                Icons.Outlined.CloudOff
                            },
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = if (session is SessionState.Autenticado) {
                                "Sincronización activa con tu cuenta (${session.usuario.correo})."
                            } else {
                                "Tus rutas se guardan localmente en este dispositivo."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            if (rutas.isEmpty()) {
                item {
                    TarjetaSenaletica(
                        colorBarraLateral = MaterialTheme.colorScheme.secondary,
                        contentPadding = PaddingValues(20.dp)
                    ) {
                        Text(
                            text = "Aún no tienes rutas guardadas",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Registra tus trayectos frecuentes para revisar rápidamente el estado de tus estaciones de origen y destino antes de salir.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = onAgregarRuta,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("AGREGAR RUTA", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            } else {
                items(rutas, key = { it.ruta.id }) { item ->
                    TarjetaRutaHabitual(
                        item = item,
                        onSolicitarEliminar = { rutaAEliminar = item.ruta }
                    )
                }
            }
        }
    }

    if (rutaAEliminar != null) {
        val ruta = rutaAEliminar!!
        AlertDialog(
            onDismissRequest = { rutaAEliminar = null },
            title = { Text("Eliminar ruta") },
            text = {
                Text("¿Deseas eliminar la ruta \"${ruta.nombre}\" de tus rutas habituales?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onEliminarRuta(ruta)
                        rutaAEliminar = null
                    },
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = { rutaAEliminar = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun TarjetaRecomendacionIa(
    recomendacion: RecomendacionSalidaIa?,
    cargando: Boolean,
    onActualizar: () -> Unit
) {
    var expandida by rememberSaveable { mutableStateOf(true) }

    TarjetaSenaletica(
        colorBarraLateral = MaterialTheme.colorScheme.primary,
        contentPadding = PaddingValues(0.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expandida = !expandida }
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Mejor momento para salir hoy",
                        style = MaterialTheme.typography.titleSmall
                    )
                    if (recomendacion != null) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            Text(
                                text = if (recomendacion.usadaIaRemota) "GEMINI IA" else "ANÁLISIS LOCAL",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Icon(
                    imageVector = if (expandida) {
                        Icons.Outlined.ExpandLess
                    } else {
                        Icons.Outlined.ExpandMore
                    },
                    contentDescription = if (expandida) "Contraer" else "Desplegar",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            AnimatedVisibility(visible = expandida) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 14.dp, bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    if (cargando && recomendacion == null) {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        Text(
                            text = "Analizando tus rutas y reportes vigentes...",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else if (recomendacion != null) {
                        if (cargando) {
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        }
                        Text(
                            text = recomendacion.lineaPrincipal,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = recomendacion.lineaDetalle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(
                                onClick = onActualizar,
                                enabled = !cargando,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Refresh,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Actualizar")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TarjetaRutaHabitual(
    item: RutaConEstaciones,
    onSolicitarEliminar: () -> Unit
) {
    val ruta = item.ruta
    val tokens = EcoRutaThemeTokens.colors
    val nivelMasAlto = listOfNotNull(
        item.origen?.ocupacionActual,
        item.destino?.ocupacionActual
    ).maxByOrNull { it.valor }
    val colorBarra = nivelMasAlto?.let { tokens.colorOcupacion(it) }
        ?: MaterialTheme.colorScheme.primary

    TarjetaSenaletica(colorBarraLateral = colorBarra) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = ruta.nombre,
                    style = MaterialTheme.typography.titleMedium
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Schedule,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "${ruta.horaSalida}  ·  ${ruta.diasSemana}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            IconButton(onClick = onSolicitarEliminar) {
                Icon(
                    imageVector = Icons.Outlined.Delete,
                    contentDescription = "Eliminar ruta",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.DirectionsTransit,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = ruta.mediosTransporte,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = if (ruta.alertasActivas) {
                        Icons.Outlined.NotificationsActive
                    } else {
                        Icons.Outlined.NotificationsOff
                    },
                    contentDescription = null,
                    tint = if (ruta.alertasActivas) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = if (ruta.alertasActivas) "Alertas activas" else "Alertas pausadas",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (ruta.alertasActivas) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        FilaEstadoEstacionRuta(
            etiqueta = "ORIGEN",
            nombre = item.origen?.nombre ?: ruta.origenId,
            linea = item.origen?.linea,
            badge = {
                item.origen?.let { BadgeOcupacion(nivel = it.ocupacionActual) }
            }
        )

        FilaEstadoEstacionRuta(
            etiqueta = "DESTINO",
            nombre = item.destino?.nombre ?: ruta.destinoId,
            linea = item.destino?.linea,
            badge = {
                item.destino?.let { BadgeOcupacion(nivel = it.ocupacionActual) }
            }
        )
    }
}

@Composable
private fun FilaEstadoEstacionRuta(
    etiqueta: String,
    nombre: String,
    linea: String?,
    badge: @Composable () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = etiqueta,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = nombre,
                style = MaterialTheme.typography.titleSmall
            )
            if (!linea.isNullOrBlank()) {
                BadgeLineaCdmx(lineaTexto = linea)
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        badge()
    }
}
