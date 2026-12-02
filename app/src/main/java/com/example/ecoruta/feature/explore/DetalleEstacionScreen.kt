package com.example.ecoruta.feature.explore

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.CompareArrows
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.outlined.Train
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.ecoruta.core.database.EstacionEntity
import com.example.ecoruta.core.database.ReporteEntity
import com.example.ecoruta.core.model.NivelOcupacion
import com.example.ecoruta.ui.components.BadgeOcupacion
import org.json.JSONObject
import java.util.Calendar
import kotlin.math.max

private data class FranjaHistorica(
    val horario: String,
    val nivel: NivelOcupacion,
    val esActual: Boolean
)
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ecoruta.core.database.EstacionEntity
import com.example.ecoruta.feature.auth.SessionState
import com.example.ecoruta.ui.components.BadgeOcupacion

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalleEstacionScreen(
    estacion: EstacionEntity?,
    reportesEstacion: List<ReporteEntity>,
    estaConectado: Boolean,
    onAlternarFavorita: (EstacionEntity) -> Unit,
    onIrAReportarEstacion: (String) -> Unit,
    session: SessionState,
    onAlternarFavorita: (EstacionEntity) -> Unit,
    onIrAReportarEstacion: (String) -> Unit,
    onSolicitarLoginParaReportar: () -> Unit,
    onIrACompararSalidas: () -> Unit,
    onRegresar: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(estacion?.nombre ?: "Detalle de estación") },
                navigationIcon = {
                    IconButton(onClick = onRegresar) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Regresar"
                        )
                    }
                },
                actions = {
                    if (estacion != null) {
                        IconButton(onClick = { onAlternarFavorita(estacion) }) {
                            Icon(
                                imageVector = if (estacion.esFavorita) {
                                    Icons.Filled.Star
                                } else {
                                    Icons.Outlined.StarBorder
                                },
                                contentDescription = if (estacion.esFavorita) {
                                    "Quitar de favoritas"
                                } else {
                                    "Marcar como favorita"
                                },
                                tint = if (estacion.esFavorita) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    }
                }
            )
        }
    ) { padding ->
        if (estacion == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No se encontró información de la estación.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            return@Scaffold
        }

        val franjasHistoricas = remember(estacion.promedioHistoricoJson) {
            parsearPromedioHistorico(estacion.promedioHistoricoJson)
        }
        val mostrarPromedioHistorico = (!estaConectado || reportesEstacion.isEmpty()) &&
            franjasHistoricas.isNotEmpty()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Train,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Column {
                            Text(
                                text = estacion.nombre,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = estacion.linea,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    HorizontalDivider()

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (estaConectado) "Estado actual" else "Último estado guardado",
                            text = "Estado actual",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Medium
                        )
                        BadgeOcupacion(nivel = estacion.ocupacionActual)
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.People,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${estacion.confirmacionesActuales} confirmaciones recientes de la comunidad",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (mostrarPromedioHistorico) {
                TarjetaPromedioHistorico(
                    franjas = franjasHistoricas,
                    estaConectado = estaConectado
                )
            }

            if (reportesEstacion.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Reportes recientes en esta estación",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )

                    reportesEstacion.forEach { reporte ->
                        TarjetaReporteEstacion(
                            reporte = reporte,
                            nombreEstacion = estacion.nombre
                        )
                    }
                }
            }

            OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Estación favorita",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = if (estacion.esFavorita) {
                            "Esta estación aparece fijada en los accesos rápidos del mapa."
                        } else {
                            "Guarda esta estación como favorita para ubicarla más rápido en el mapa."
                            "Esta estación aparece fijada al inicio de la pantalla de exploración."
                        } else {
                            "Guarda esta estación como favorita para consultar su ocupación más rápido."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FilledTonalButton(
                        onClick = { onAlternarFavorita(estacion) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = if (estacion.esFavorita) {
                                Icons.Filled.Star
                            } else {
                                Icons.Outlined.StarBorder
                            },
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            if (estacion.esFavorita) {
                                "Quitar de favoritas"
                            } else {
                                "Marcar como favorita"
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = { onIrAReportarEstacion(estacion.id) },
                onClick = {
                    if (session.puedeReportarYValidar) {
                        onIrAReportarEstacion(estacion.id)
                    } else {
                        onSolicitarLoginParaReportar()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Outlined.Campaign,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Reportar aquí")
            }

            OutlinedButton(
                onClick = onIrACompararSalidas,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.CompareArrows,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Comparar salidas alternativas")
            }
        }
    }
}

@Composable
private fun TarjetaPromedioHistorico(
    franjas: List<FranjaHistorica>,
    estaConectado: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.History,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Column {
                    Text(
                        text = "Promedio histórico estimado",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = if (!estaConectado) {
                            "Sin conexión: estimación local por franja horaria."
                        } else {
                            "Sin reportes vigentes: ocupación habitual por franja horaria."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            HorizontalDivider()

            franjas.forEach { franja ->
                val filaModifier = Modifier.fillMaxWidth()
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (franja.esActual) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                    } else {
                        MaterialTheme.colorScheme.surface.copy(alpha = 0.6f)
                    },
                    modifier = filaModifier
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = franja.horario,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (franja.esActual) {
                                    FontWeight.SemiBold
                                } else {
                                    FontWeight.Normal
                                }
                            )
                            if (franja.esActual) {
                                Text(
                                    text = "Ahora",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        BadgeOcupacion(nivel = franja.nivel)
                    }
                }
            }
        }
    }
}

private fun parsearPromedioHistorico(json: String): List<FranjaHistorica> {
    if (json.isBlank() || json == "{}") return emptyList()
    val horaActual = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return runCatching {
        val obj = JSONObject(json)
        val resultado = mutableListOf<FranjaHistorica>()
        val keys = obj.keys()
        while (keys.hasNext()) {
            val horario = keys.next()
            val valorNivel = obj.optString(horario)
            val nivel = runCatching { NivelOcupacion.valueOf(valorNivel) }.getOrNull() ?: continue
            resultado.add(
                FranjaHistorica(
                    horario = horario,
                    nivel = nivel,
                    esActual = coincideConHoraActual(horario, horaActual)
                )
            )
        }
        resultado
    }.getOrDefault(emptyList())
}

private fun coincideConHoraActual(horario: String, horaActual: Int): Boolean {
    val partes = horario.split("-")
    if (partes.size != 2) return false
    val inicio = partes[0].trim().substringBefore(":").toIntOrNull() ?: return false
    val finCrudo = partes[1].trim().substringBefore(":").toIntOrNull() ?: return false
    val fin = if (finCrudo == 0) 24 else finCrudo
    return horaActual in inicio until fin
}

@Composable
private fun TarjetaReporteEstacion(
    reporte: ReporteEntity,
    nombreEstacion: String
) {
    val fotoModelo = reporte.fotoRemotaUrl?.takeIf { it.isNotBlank() }
        ?: reporte.fotoLocalUri?.takeIf { it.isNotBlank() }
    val minutosRestantes = max(
        1L,
        (reporte.expiraEn - System.currentTimeMillis() + 59_999L) / 60_000L
    )

    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                BadgeOcupacion(nivel = reporte.nivel)

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Schedule,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "$minutosRestantes min · ${reporte.confirmacionesSi} conf.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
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
                    contentDescription = "Foto del reporte en $nombreEstacion",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(172.dp)
                        .clip(RoundedCornerShape(10.dp))
                )
            }
        }
    }
}
