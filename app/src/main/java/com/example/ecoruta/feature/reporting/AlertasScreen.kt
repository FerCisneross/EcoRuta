package com.example.ecoruta.feature.reporting

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.ThumbDown
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ecoruta.core.model.FuenteReporte
import com.example.ecoruta.ui.components.BadgeOcupacion
import kotlin.math.max

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlertasScreen(
    alertas: List<AlertaUiItem>,
    filtroActual: FiltroAlertas,
    tieneRutasGuardadas: Boolean,
    onCambiarFiltro: (FiltroAlertas) -> Unit,
    onVotar: (reporteId: String, esConfirmacionSi: Boolean) -> Unit
) {
    val haptic = LocalHapticFeedback.current

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("Alertas vigentes") }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
    onVotar: (reporteId: String, esConfirmacionSi: Boolean) -> Unit,
    onSolicitarReportar: () -> Unit,
    onRegresar: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Alertas vigentes") },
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
                onClick = onSolicitarReportar,
                icon = { Icon(Icons.Outlined.Campaign, contentDescription = null) },
                text = { Text("Reportar") }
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
                top = 16.dp,
                bottom = 96.dp
                bottom = 88.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = filtroActual == FiltroAlertas.EN_MI_RUTA,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onCambiarFiltro(FiltroAlertas.EN_MI_RUTA)
                        },
                        onClick = { onCambiarFiltro(FiltroAlertas.EN_MI_RUTA) },
                        label = { Text("En mi ruta") },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = filtroActual == FiltroAlertas.TODO_EL_SISTEMA,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onCambiarFiltro(FiltroAlertas.TODO_EL_SISTEMA)
                        },
                        onClick = { onCambiarFiltro(FiltroAlertas.TODO_EL_SISTEMA) },
                        label = { Text("Todo el sistema") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (alertas.isEmpty()) {
                item {
                    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Sin alertas vigentes",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = when {
                                    filtroActual == FiltroAlertas.EN_MI_RUTA && !tieneRutasGuardadas ->
                                        "Aún no tienes rutas habituales guardadas. Registra una ruta en Rutas o cambia el filtro a Todo el sistema."
                                        "Aún no tienes rutas habituales guardadas. Registra una ruta en Mis rutas o cambia el filtro a Todo el sistema."
                                    filtroActual == FiltroAlertas.EN_MI_RUTA ->
                                        "No hay reportes vigentes en las estaciones de tus rutas habituales."
                                    else ->
                                        "No hay reportes activos en este momento. Toca Reportar para informar el estado de una estación."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(alertas, key = { it.reporte.id }) { item ->
                    TarjetaAlerta(
                        item = item,
                        onVotarSi = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onVotar(item.reporte.id, true)
                        },
                        onVotarYaCambio = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onVotar(item.reporte.id, false)
                        }
                        onVotarSi = { onVotar(item.reporte.id, true) },
                        onVotarYaCambio = { onVotar(item.reporte.id, false) }
                    )
                }
            }
        }
    }
}

@Composable
private fun TarjetaAlerta(
    item: AlertaUiItem,
    onVotarSi: () -> Unit,
    onVotarYaCambio: () -> Unit
) {
    val reporte = item.reporte
    val fotoModelo = reporte.fotoRemotaUrl?.takeIf { it.isNotBlank() }
        ?: reporte.fotoLocalUri?.takeIf { it.isNotBlank() }
    val minutosRestantes = max(
        1L,
        (reporte.expiraEn - System.currentTimeMillis() + 59_999L) / 60_000L
    )

    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                BadgeFuenteReporte(fuente = reporte.fuente)

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Schedule,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "$minutosRestantes min",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.estacionNombre,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = item.estacionLinea,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                BadgeOcupacion(nivel = reporte.nivel)
            }

            if (reporte.incidentes.isNotBlank()) {
                Text(
                    text = "Incidentes: ${reporte.incidentes}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            if (fotoModelo != null) {
                AsyncImage(
                    model = fotoModelo,
                    contentDescription = "Foto del reporte en ${item.estacionNombre}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(172.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
            }

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (item.votoUsuarioSi == null) {
                        "¿Sigue igual?"
                    } else {
                        "Validación registrada"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalButton(
                        onClick = onVotarSi,
                        enabled = item.votoUsuarioSi == null
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ThumbUp,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Sí (${reporte.confirmacionesSi})")
                    }

                    OutlinedButton(
                        onClick = onVotarYaCambio,
                        enabled = item.votoUsuarioSi == null
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ThumbDown,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Ya cambió (${reporte.votosYaCambio})")
                    }
                }
            }
        }
    }
}

@Composable
private fun BadgeFuenteReporte(fuente: FuenteReporte) {
    val estilo = when (fuente) {
    val (etiqueta, icono, containerColor, contentColor) = when (fuente) {
        FuenteReporte.OFICIAL -> FuenteEstilo(
            etiqueta = "Oficial",
            icono = Icons.Outlined.Verified,
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
        FuenteReporte.COMUNIDAD_VERIFICADA -> FuenteEstilo(
            etiqueta = "Comunidad verificada",
            icono = Icons.Outlined.Groups,
            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
            contentColor = MaterialTheme.colorScheme.onTertiaryContainer
        )
        FuenteReporte.SIN_VERIFICAR -> FuenteEstilo(
            etiqueta = "Sin verificar",
            icono = Icons.Outlined.Info,
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    Surface(
        shape = RoundedCornerShape(50),
        color = estilo.containerColor,
        contentColor = estilo.contentColor
        color = containerColor,
        contentColor = contentColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = estilo.icono,
                imageVector = icono,
                contentDescription = null,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = estilo.etiqueta,
                text = etiqueta,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

private data class FuenteEstilo(
    val etiqueta: String,
    val icono: ImageVector,
    val containerColor: Color,
    val contentColor: Color
    val icono: androidx.compose.ui.graphics.vector.ImageVector,
    val containerColor: androidx.compose.ui.graphics.Color,
    val contentColor: androidx.compose.ui.graphics.Color
)
