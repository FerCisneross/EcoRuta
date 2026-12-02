package com.example.ecoruta.feature.reporting

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.GpsFixed
import androidx.compose.material.icons.outlined.GpsOff
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.ecoruta.core.database.EstacionEntity
import com.example.ecoruta.core.database.ReporteEntity
import com.example.ecoruta.core.location.LocationHelper
import com.example.ecoruta.core.model.NivelOcupacion
import com.example.ecoruta.core.model.TipoIncidente
import com.example.ecoruta.ui.components.BadgeOcupacion
import java.util.Locale
import kotlin.math.roundToInt
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ecoruta.core.database.EstacionEntity
import com.example.ecoruta.core.database.ReporteEntity
import com.example.ecoruta.core.model.NivelOcupacion
import com.example.ecoruta.core.model.TipoIncidente
import com.example.ecoruta.feature.auth.SessionState
import com.example.ecoruta.ui.components.BadgeOcupacion

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ReportarScreen(
    estaciones: List<EstacionEntity>,
    estacionSeleccionadaId: String?,
    reporteRecienEnviado: ReporteEntity?,
    incidentesSeleccionados: Set<TipoIncidente>,
    detallesGuardados: Boolean,
    fotoPreviewUri: String?,
    subiendoFoto: Boolean,
    progresoSubidaFoto: Float,
    mensajeFoto: String?,
    estadoGps: EstadoVerificacionGps,
    tienePermisoUbicacion: Boolean,
    onResultadoPermisoUbicacion: (Boolean) -> Unit,
    onActualizarUbicacion: () -> Unit,
    onSeleccionarEstacion: (String) -> Unit,
    onReportarNivel: (NivelOcupacion) -> Unit,
    onAlternarIncidente: (TipoIncidente) -> Unit,
    onCrearUriCamara: () -> Uri,
    onFotoSeleccionada: (Uri) -> Unit,
    session: SessionState,
    onSeleccionarEstacion: (String) -> Unit,
    onReportarNivel: (NivelOcupacion) -> Unit,
    onAlternarIncidente: (TipoIncidente) -> Unit,
    onGuardarDetalles: () -> Unit,
    onNuevoReporte: () -> Unit,
    onIrAAlertas: () -> Unit,
    onRegresar: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val estacionActual = estaciones.find { it.id == estacionSeleccionadaId } ?: estaciones.firstOrNull()
    val favoritas = remember(estaciones) { estaciones.filter { it.esFavorita } }
    var uriFotoCamaraPendiente by remember { mutableStateOf<Uri?>(null) }

    val permisoUbicacionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { resultados ->
        val concedido = resultados.values.any { it }
        onResultadoPermisoUbicacion(concedido)
    }

    val tomarFotoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { exito ->
        val uriCapturada = uriFotoCamaraPendiente
        uriFotoCamaraPendiente = null
        if (exito && uriCapturada != null) {
            onFotoSeleccionada(uriCapturada)
        }
    }

    val elegirGaleriaLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uriSeleccionada ->
        if (uriSeleccionada != null) {
            onFotoSeleccionada(uriSeleccionada)
        }
    }

    LaunchedEffect(Unit) {
        if (tienePermisoUbicacion) {
            onActualizarUbicacion()
        } else {
            permisoUbicacionLauncher.launch(LocationHelper.PERMISOS_UBICACION)
        }
    }
    val estacionActual = estaciones.find { it.id == estacionSeleccionadaId } ?: estaciones.firstOrNull()
    val favoritas = remember(estaciones) { estaciones.filter { it.esFavorita } }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Reportar ocupación") },
                navigationIcon = {
                    IconButton(onClick = onRegresar) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Regresar"
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onIrAAlertas) {
                        Icon(
                            imageVector = Icons.Outlined.Notifications,
                            contentDescription = "Ver alertas vigentes"
                        )
                    }
                }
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
            if (!session.puedeReportarYValidar) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Lock,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            text = "Necesitas iniciar sesión para enviar un reporte.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            if (reporteRecienEnviado != null) {
                val nombreEstacion = estaciones
                    .find { it.id == reporteRecienEnviado.estacionId }
                    ?.nombre ?: reporteRecienEnviado.estacionId

                TarjetaConfirmacionReporte(
                    nombreEstacion = nombreEstacion,
                    reporte = reporteRecienEnviado,
                    incidentesSeleccionados = incidentesSeleccionados,
                    detallesGuardados = detallesGuardados,
                    fotoPreviewUri = fotoPreviewUri
                        ?: reporteRecienEnviado.fotoRemotaUrl
                        ?: reporteRecienEnviado.fotoLocalUri,
                    subiendoFoto = subiendoFoto,
                    progresoSubidaFoto = progresoSubidaFoto,
                    mensajeFoto = mensajeFoto,
                    onAlternarIncidente = { incidente ->
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onAlternarIncidente(incidente)
                    },
                    onTomarFoto = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        val nuevaUri = onCrearUriCamara()
                        uriFotoCamaraPendiente = nuevaUri
                        tomarFotoLauncher.launch(nuevaUri)
                    },
                    onElegirGaleria = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        elegirGaleriaLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    onGuardarDetalles = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onGuardarDetalles()
                    },
                    onAlternarIncidente = onAlternarIncidente,
                    onGuardarDetalles = onGuardarDetalles,
                    onOmitirYVerAlertas = {
                        onNuevoReporte()
                        onIrAAlertas()
                    },
                    onNuevoReporte = onNuevoReporte
                )
            } else {
                Text(
                    text = "1. Selecciona la estación",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )

                SelectorEstacionReporte(
                    seleccionada = estacionActual,
                    estaciones = estaciones,
                    onSeleccionar = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSeleccionarEstacion(it.id)
                    }
                    onSeleccionar = { onSeleccionarEstacion(it.id) }
                )

                if (favoritas.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        favoritas.forEach { fav ->
                            FilterChip(
                                selected = fav.id == estacionActual?.id,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSeleccionarEstacion(fav.id)
                                },
                                onClick = { onSeleccionarEstacion(fav.id) },
                                label = { Text(fav.nombre) }
                            )
                        }
                    }
                }

                TarjetaEstadoGps(
                    estadoGps = estadoGps,
                    onSolicitarPermiso = {
                        permisoUbicacionLauncher.launch(LocationHelper.PERMISOS_UBICACION)
                    },
                    onReintentar = onActualizarUbicacion
                )

                HorizontalDivider()

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "2. Toca el nivel de ocupación actual",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Tu reporte se publica al instante con vigencia de 20 minutos.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                val niveles = NivelOcupacion.entries
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        TarjetaNivelOcupacion(
                            nivel = niveles[0],
                            descripcion = "Asientos disponibles",
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onReportarNivel(niveles[0])
                            },
                            onClick = { onReportarNivel(niveles[0]) },
                            modifier = Modifier.weight(1f)
                        )
                        TarjetaNivelOcupacion(
                            nivel = niveles[1],
                            descripcion = "Flujo fluido",
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onReportarNivel(niveles[1])
                            },
                            onClick = { onReportarNivel(niveles[1]) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        TarjetaNivelOcupacion(
                            nivel = niveles[2],
                            descripcion = "Andén con espera",
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onReportarNivel(niveles[2])
                            },
                            onClick = { onReportarNivel(niveles[2]) },
                            modifier = Modifier.weight(1f)
                        )
                        TarjetaNivelOcupacion(
                            nivel = niveles[3],
                            descripcion = "Saturación extrema",
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onReportarNivel(niveles[3])
                            },
                            onClick = { onReportarNivel(niveles[3]) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TarjetaEstadoGps(
    estadoGps: EstadoVerificacionGps,
    onSolicitarPermiso: () -> Unit,
    onReintentar: () -> Unit
) {
    when (estadoGps) {
        EstadoVerificacionGps.Cargando -> {
            OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Verificando ubicación GPS...",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Puedes enviar tu reporte sin esperar.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        EstadoVerificacionGps.SinPermiso -> {
            OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.GpsOff,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Reporte remoto (sin verificar)",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Activa el permiso de ubicación solo al usar la app para verificar presencia en la estación.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    TextButton(onClick = onSolicitarPermiso) {
                        Text("Activar")
                    }
                }
            }
        }

        EstadoVerificacionGps.UbicacionNoDisponible -> {
            OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.LocationOn,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Reporte remoto (sin verificar)",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "No se pudo obtener señal GPS en este momento. Puedes reportar igualmente.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onReintentar) {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = "Reintentar ubicación"
                        )
                    }
                }
            }
        }

        is EstadoVerificacionGps.Calculado -> {
            val textoDistancia = formatearDistancia(estadoGps.distanciaMetros)
            if (estadoGps.verificadoEnEstacion) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFDFF5E3),
                        contentColor = Color(0xFF14532D)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.GpsFixed,
                            contentDescription = null,
                            tint = Color(0xFF16A34A)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "En estación (verificado por GPS)",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "A $textoDistancia de la estación seleccionada.",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        IconButton(onClick = onReintentar) {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = "Actualizar distancia"
                            )
                        }
                    }
                }
            } else {
                OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.LocationOn,
                            contentDescription = null,
                            tint = Color(0xFFD97706)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Reporte remoto (sin verificar)",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "A $textoDistancia de la estación (se verifica a <= 150 m). Puedes enviar el reporte igualmente.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = onReintentar) {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = "Actualizar distancia"
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun formatearDistancia(metros: Float): String {
    return if (metros < 1000f) {
        "${metros.roundToInt()} m"
    } else {
        String.format(Locale.getDefault(), "%.1f km", metros / 1000f)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TarjetaConfirmacionReporte(
    nombreEstacion: String,
    reporte: ReporteEntity,
    incidentesSeleccionados: Set<TipoIncidente>,
    detallesGuardados: Boolean,
    fotoPreviewUri: String?,
    subiendoFoto: Boolean,
    progresoSubidaFoto: Float,
    mensajeFoto: String?,
    onAlternarIncidente: (TipoIncidente) -> Unit,
    onTomarFoto: () -> Unit,
    onElegirGaleria: () -> Unit,
    onAlternarIncidente: (TipoIncidente) -> Unit,
    onGuardarDetalles: () -> Unit,
    onOmitirYVerAlertas: () -> Unit,
    onNuevoReporte: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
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
                    imageVector = Icons.Outlined.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Reporte enviado",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Text(
                text = "Tu reporte en $nombreEstacion ya está activo para la comunidad durante los próximos 20 minutos.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            BadgeOcupacion(nivel = reporte.nivel)
        }
    }

    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Agregar detalles opcionales",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "Puedes seleccionar incidentes o adjuntar una foto del andén para enriquecer tu reporte, u omitir este paso.",
                text = "Puedes seleccionar uno o más incidentes para enriquecer tu reporte, u omitir este paso.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TipoIncidente.entries.forEach { incidente ->
                    FilterChip(
                        selected = incidente in incidentesSeleccionados,
                        onClick = { onAlternarIncidente(incidente) },
                        label = { Text(incidente.etiqueta) }
                    )
                }
            }

            HorizontalDivider()

            Text(
                text = "Evidencia fotográfica (opcional)",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledTonalButton(
                    onClick = onTomarFoto,
                    enabled = !subiendoFoto,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PhotoCamera,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Tomar foto")
                }

                OutlinedButton(
                    onClick = onElegirGaleria,
                    enabled = !subiendoFoto,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PhotoLibrary,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Elegir de galería")
                }
            }

            if (fotoPreviewUri != null || subiendoFoto || mensajeFoto != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (fotoPreviewUri != null) {
                        AsyncImage(
                            model = fotoPreviewUri,
                            contentDescription = "Vista previa de la foto del reporte",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(84.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (subiendoFoto) {
                            Text(
                                text = mensajeFoto ?: "Subiendo foto...",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            if (progresoSubidaFoto > 0f) {
                                LinearProgressIndicator(
                                    progress = { progresoSubidaFoto },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Text(
                                    text = "${(progresoSubidaFoto * 100).roundToInt()}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                            }
                        } else if (mensajeFoto != null) {
                            Text(
                                text = mensajeFoto,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            if (detallesGuardados) {
                Text(
                    text = "Detalles guardados en tu reporte activo.",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Button(
                onClick = onGuardarDetalles,
                enabled = incidentesSeleccionados.isNotEmpty() && !detallesGuardados && !subiendoFoto,
                enabled = incidentesSeleccionados.isNotEmpty() && !detallesGuardados,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Guardar detalles")
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onOmitirYVerAlertas,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Ver alertas")
                }
                TextButton(
                    onClick = onNuevoReporte,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Nuevo reporte")
                }
            }
        }
    }
}

@Composable
private fun TarjetaNivelOcupacion(
    nivel: NivelOcupacion,
    descripcion: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorIndicador = when (nivel) {
        NivelOcupacion.VACIO -> Color(0xFF16A34A)
        NivelOcupacion.NORMAL -> Color(0xFFEAB308)
        NivelOcupacion.NORMAL -> Color(0xFFD97706)
        NivelOcupacion.LLENO -> Color(0xFFEA580C)
        NivelOcupacion.MUY_LLENO -> Color(0xFFDC2626)
    }

    OutlinedCard(
        onClick = onClick,
        modifier = modifier,
        border = BorderStroke(1.dp, colorIndicador.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(colorIndicador)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = nivel.etiquetaReporte,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = descripcion,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SelectorEstacionReporte(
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
            label = { Text("Estación") },
            placeholder = { Text("Elige una estación") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandido) },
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
                        Column {
                            Text(
                                text = estacion.nombre,
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Text(
                                text = estacion.linea,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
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
