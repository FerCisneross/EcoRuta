package com.example.ecoruta.feature.reporting

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.ThumbDown
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import com.example.ecoruta.core.model.FuenteReporte
import com.example.ecoruta.ui.components.BadgeLineaCdmx
import com.example.ecoruta.ui.components.BadgeOcupacion
import com.example.ecoruta.ui.components.ImagenReporte
import com.example.ecoruta.ui.components.TarjetaSenaletica
import com.example.ecoruta.ui.theme.EcoRutaThemeTokens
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TopAppBar(
            title = {
                Text(
                    text = "Alertas vigentes",
                    style = MaterialTheme.typography.titleLarge
                )
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.background
            )
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = 96.dp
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
                        label = { Text("En mi ruta", fontWeight = FontWeight.Bold) },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = filtroActual == FiltroAlertas.TODO_EL_SISTEMA,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onCambiarFiltro(FiltroAlertas.TODO_EL_SISTEMA)
                        },
                        label = { Text("Todo el sistema", fontWeight = FontWeight.Bold) },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (alertas.isEmpty()) {
                item {
                    TarjetaSenaletica(
                        colorBarraLateral = MaterialTheme.colorScheme.outline,
                        contentPadding = PaddingValues(20.dp)
                    ) {
                        Text(
                            text = "Sin alertas vigentes",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = when {
                                filtroActual == FiltroAlertas.EN_MI_RUTA && !tieneRutasGuardadas ->
                                    "Aún no tienes rutas habituales guardadas. Registra una ruta en Rutas o cambia el filtro a Todo el sistema."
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
    val tokens = EcoRutaThemeTokens.colors
    val colorBarra = tokens.colorOcupacion(reporte.nivel)
    val fotoModelo = reporte.fotoRemotaUrl?.takeIf { it.isNotBlank() }
        ?: reporte.fotoLocalUri?.takeIf { it.isNotBlank() }
    val minutosRestantes = max(
        1L,
        (reporte.expiraEn - System.currentTimeMillis() + 59_999L) / 60_000L
    )

    TarjetaSenaletica(colorBarraLateral = colorBarra) {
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
                    modifier = Modifier.size(15.dp),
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
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = item.estacionNombre,
                    style = MaterialTheme.typography.titleMedium
                )
                BadgeLineaCdmx(lineaTexto = item.estacionLinea)
            }
            Spacer(modifier = Modifier.width(8.dp))
            BadgeOcupacion(nivel = reporte.nivel)
        }

        if (reporte.incidentes.isNotBlank()) {
            Text(
                text = "Incidentes: ${reporte.incidentes}",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        if (fotoModelo != null) {
            ImagenReporte(
                fotoData = fotoModelo,
                contentDescription = "Foto del reporte en ${item.estacionNombre}",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(172.dp)
                    .clip(RoundedCornerShape(10.dp))
            )
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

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
                    enabled = item.votoUsuarioSi == null,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ThumbUp,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Sí (${reporte.confirmacionesSi})", fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onVotarYaCambio,
                    enabled = item.votoUsuarioSi == null,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.25.dp, MaterialTheme.colorScheme.outline),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ThumbDown,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Ya cambió (${reporte.votosYaCambio})", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun BadgeFuenteReporte(fuente: FuenteReporte) {
    val estilo = when (fuente) {
        FuenteReporte.OFICIAL -> FuenteEstilo(
            etiqueta = "OFICIAL",
            icono = Icons.Outlined.Verified,
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
        FuenteReporte.COMUNIDAD_VERIFICADA -> FuenteEstilo(
            etiqueta = "COMUNIDAD VERIFICADA",
            icono = Icons.Outlined.Groups,
            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
            contentColor = MaterialTheme.colorScheme.onTertiaryContainer
        )
        FuenteReporte.SIN_VERIFICAR -> FuenteEstilo(
            etiqueta = "SIN VERIFICAR",
            icono = Icons.Outlined.Info,
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    Surface(
        shape = RoundedCornerShape(6.dp),
        color = estilo.containerColor,
        contentColor = estilo.contentColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = estilo.icono,
                contentDescription = null,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = estilo.etiqueta,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

private data class FuenteEstilo(
    val etiqueta: String,
    val icono: ImageVector,
    val containerColor: Color,
    val contentColor: Color
)
