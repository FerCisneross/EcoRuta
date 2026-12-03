package com.example.ecoruta.feature.reporting

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.DirectionsWalk
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.EventSeat
import androidx.compose.material.icons.outlined.GpsFixed
import androidx.compose.material.icons.outlined.GpsOff
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ecoruta.core.database.EstacionEntity
import com.example.ecoruta.core.database.ReporteEntity
import com.example.ecoruta.core.location.LocationHelper
import com.example.ecoruta.core.model.NivelOcupacion
import com.example.ecoruta.core.model.TipoIncidente
import com.example.ecoruta.ui.components.BadgeLineaCdmx
import com.example.ecoruta.ui.components.BadgeOcupacion
import com.example.ecoruta.ui.components.ImagenReporte
import com.example.ecoruta.ui.components.TarjetaSenaletica
import com.example.ecoruta.ui.theme.EcoRutaThemeTokens
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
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
    onErrorFoto: (String) -> Unit,
    onGuardarDetalles: () -> Unit,
    onNuevoReporte: () -> Unit,
    onIrAAlertas: () -> Unit,
    onRegresar: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val estacionActual = estaciones.find { it.id == estacionSeleccionadaId } ?: estaciones.firstOrNull()
    val favoritas = remember(estaciones) { estaciones.filter { it.esFavorita } }
    var uriFotoCamaraPendienteStr by rememberSaveable { mutableStateOf<String?>(null) }

    val permisoUbicacionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { resultados ->
        val concedido = resultados.values.any { it }
        onResultadoPermisoUbicacion(concedido)
    }

    val tomarFotoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { exito ->
        val uriCapturada = uriFotoCamaraPendienteStr?.let { Uri.parse(it) }
        uriFotoCamaraPendienteStr = null
        if (exito && uriCapturada != null) {
            onFotoSeleccionada(uriCapturada)
        } else if (exito) {
            onErrorFoto("No se pudo recuperar la foto capturada. Intenta de nuevo.")
        }
    }

    val elegirGaleriaFallbackLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uriSeleccionada ->
        if (uriSeleccionada != null) {
            onFotoSeleccionada(uriSeleccionada)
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

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Reportar ocupación",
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
                actions = {
                    IconButton(onClick = onIrAAlertas) {
                        Icon(
                            imageVector = Icons.Outlined.Notifications,
                            contentDescription = "Ver alertas vigentes"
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
            if (reporteRecienEnviado != null) {
                val estacionReporte = estaciones.find { it.id == reporteRecienEnviado.estacionId }
                val nombreEstacion = estacionReporte?.nombre ?: reporteRecienEnviado.estacionId

                TarjetaConfirmacionReporte(
                    nombreEstacion = nombreEstacion,
                    lineaEstacion = estacionReporte?.linea,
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
                        runCatching {
                            val nuevaUri = onCrearUriCamara()
                            uriFotoCamaraPendienteStr = nuevaUri.toString()
                            tomarFotoLauncher.launch(nuevaUri)
                        }.onFailure {
                            uriFotoCamaraPendienteStr = null
                            onErrorFoto("No se pudo abrir la cámara en este dispositivo.")
                        }
                    },
                    onElegirGaleria = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        runCatching {
                            elegirGaleriaLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }.onFailure {
                            runCatching {
                                elegirGaleriaFallbackLauncher.launch("image/*")
                            }.onFailure {
                                onErrorFoto("No se pudo abrir la galería de fotos.")
                            }
                        }
                    },
                    onGuardarDetalles = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onGuardarDetalles()
                    },
                    onOmitirYVerAlertas = {
                        onNuevoReporte()
                        onIrAAlertas()
                    },
                    onNuevoReporte = onNuevoReporte
                )
            } else {
                Text(
                    text = "1. Selecciona la estación",
                    style = MaterialTheme.typography.titleMedium
                )

                SelectorEstacionReporte(
                    seleccionada = estacionActual,
                    estaciones = estaciones,
                    onSeleccionar = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSeleccionarEstacion(it.id)
                    }
                )

                if (estacionActual != null) {
                    BadgeLineaCdmx(lineaTexto = estacionActual.linea)
                }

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
                                label = { Text(fav.nombre, fontWeight = FontWeight.Bold) },
                                shape = RoundedCornerShape(8.dp)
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

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "2. Toca el nivel de ocupación actual",
                        style = MaterialTheme.typography.titleMedium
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
                            modifier = Modifier.weight(1f)
                        )
                        TarjetaNivelOcupacion(
                            nivel = niveles[1],
                            descripcion = "Flujo fluido",
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onReportarNivel(niveles[1])
                            },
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
                            modifier = Modifier.weight(1f)
                        )
                        TarjetaNivelOcupacion(
                            nivel = niveles[3],
                            descripcion = "Saturación extrema",
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onReportarNivel(niveles[3])
                            },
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
    val tokens = EcoRutaThemeTokens.colors
    when (estadoGps) {
        EstadoVerificacionGps.Cargando -> {
            TarjetaSenaletica(
                colorBarraLateral = MaterialTheme.colorScheme.outline,
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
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
                            style = MaterialTheme.typography.labelLarge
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
            TarjetaSenaletica(
                colorBarraLateral = tokens.ocupacionNormal,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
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
                            style = MaterialTheme.typography.labelLarge
                        )
                        Text(
                            text = "Activa el permiso de ubicación solo al usar la app para verificar presencia en la estación.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    TextButton(onClick = onSolicitarPermiso) {
                        Text("ACTIVAR", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }

        EstadoVerificacionGps.UbicacionNoDisponible -> {
            TarjetaSenaletica(
                colorBarraLateral = tokens.ocupacionNormal,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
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
                            style = MaterialTheme.typography.labelLarge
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
                TarjetaSenaletica(
                    colorBarraLateral = tokens.ocupacionVacio,
                    borderColor = tokens.ocupacionVacio,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.GpsFixed,
                            contentDescription = null,
                            tint = tokens.ocupacionVacio
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "En estación (verificado por GPS)",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Text(
                                text = "A $textoDistancia de la estación seleccionada.",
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
            } else {
                TarjetaSenaletica(
                    colorBarraLateral = tokens.ocupacionLleno,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.LocationOn,
                            contentDescription = null,
                            tint = tokens.ocupacionLleno
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Reporte remoto (sin verificar)",
                                style = MaterialTheme.typography.labelLarge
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

@Composable
private fun TarjetaConfirmacionReporte(
    nombreEstacion: String,
    lineaEstacion: String?,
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
    onGuardarDetalles: () -> Unit,
    onOmitirYVerAlertas: () -> Unit,
    onNuevoReporte: () -> Unit
) {
    val tokens = EcoRutaThemeTokens.colors

    TarjetaSenaletica(
        colorBarraLateral = tokens.colorOcupacion(reporte.nivel),
        borderColor = MaterialTheme.colorScheme.primary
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
                style = MaterialTheme.typography.titleMedium
            )
        }
        Text(
            text = "Tu reporte en $nombreEstacion ya está activo para la comunidad durante los próximos 20 minutos.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (!lineaEstacion.isNullOrBlank()) {
            BadgeLineaCdmx(lineaTexto = lineaEstacion)
        }
        BadgeOcupacion(nivel = reporte.nivel)
    }

    TarjetaSenaletica(colorBarraLateral = MaterialTheme.colorScheme.secondary) {
        Text(
            text = "Agregar detalles opcionales",
            style = MaterialTheme.typography.titleSmall
        )
        Text(
            text = "Puedes seleccionar incidentes o adjuntar una foto del andén para enriquecer tu reporte, u omitir este paso.",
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
                    label = { Text(incidente.etiqueta, fontWeight = FontWeight.Bold) },
                    shape = RoundedCornerShape(8.dp)
                )
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        Text(
            text = "Evidencia fotográfica (opcional)",
            style = MaterialTheme.typography.labelLarge
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilledTonalButton(
                onClick = onTomarFoto,
                enabled = !subiendoFoto,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Outlined.PhotoCamera,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Tomar foto", fontWeight = FontWeight.Bold)
            }

            OutlinedButton(
                onClick = onElegirGaleria,
                enabled = !subiendoFoto,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.25.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Outlined.PhotoLibrary,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Galería", fontWeight = FontWeight.Bold)
            }
        }

        if (fotoPreviewUri != null || subiendoFoto || mensajeFoto != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (fotoPreviewUri != null) {
                    ImagenReporte(
                        fotoData = fotoPreviewUri,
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
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("GUARDAR DETALLES", fontWeight = FontWeight.ExtraBold)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onOmitirYVerAlertas,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.25.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.weight(1f)
            ) {
                Text("Ver alertas", fontWeight = FontWeight.Bold)
            }
            TextButton(
                onClick = onNuevoReporte,
                modifier = Modifier.weight(1f)
            ) {
                Text("Nuevo reporte", fontWeight = FontWeight.Bold)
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
    val tokens = EcoRutaThemeTokens.colors
    val colorFondo = tokens.colorOcupacion(nivel)
    val colorTexto = tokens.textoSobreOcupacion(nivel)
    val icono = when (nivel) {
        NivelOcupacion.VACIO -> Icons.Outlined.EventSeat
        NivelOcupacion.NORMAL -> Icons.AutoMirrored.Outlined.DirectionsWalk
        NivelOcupacion.LLENO -> Icons.Outlined.Groups
        NivelOcupacion.MUY_LLENO -> Icons.Outlined.WarningAmber
    }

    Surface(
        onClick = onClick,
        modifier = modifier.heightIn(min = 126.dp),
        shape = RoundedCornerShape(14.dp),
        color = colorFondo,
        contentColor = colorTexto,
        border = BorderStroke(2.dp, MaterialTheme.colorScheme.outline),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(
                imageVector = icono,
                contentDescription = null,
                tint = colorTexto,
                modifier = Modifier.size(26.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = nivel.etiquetaReporte.uppercase(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = colorTexto
                )
                Text(
                    text = descripcion,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colorTexto.copy(alpha = 0.88f)
                )
            }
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
