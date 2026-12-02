package com.example.ecoruta.feature.explore

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.CompareArrows
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.outlined.Train
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.ecoruta.core.database.EstacionEntity
import com.example.ecoruta.core.location.LocationHelper
import com.example.ecoruta.core.location.UbicacionUsuario
import com.example.ecoruta.core.model.NivelOcupacion
import com.example.ecoruta.ui.components.BadgeLineaCdmx
import com.example.ecoruta.ui.components.BadgeOcupacion
import com.example.ecoruta.ui.theme.CdmxClaroSecondary
import com.example.ecoruta.ui.theme.EcoRutaThemeTokens
import com.example.ecoruta.ui.theme.TintaOscuraCdmx
import org.osmdroid.tileprovider.tilesource.OnlineTileSourceBase
import org.osmdroid.util.GeoPoint
import org.osmdroid.util.MapTileIndex
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.TilesOverlay

private val CENTRO_CDMX = GeoPoint(19.3958, -99.0919)
private const val ZOOM_INICIAL_CDMX = 12.2
private const val ZOOM_ENFOQUE_ESTACION = 14.8

private val ArcGisWorldStreetMapTileSource = object : OnlineTileSourceBase(
    "ArcGISWorldStreetMap",
    0,
    19,
    256,
    "",
    arrayOf(
        "https://server.arcgisonline.com/ArcGIS/rest/services/World_Street_Map/MapServer/tile/"
    ),
    "Tiles © Esri"
) {
    override fun getTileURLString(pMapTileIndex: Long): String {
        val zoom = MapTileIndex.getZoom(pMapTileIndex)
        val y = MapTileIndex.getY(pMapTileIndex)
        val x = MapTileIndex.getX(pMapTileIndex)
        return "$baseUrl$zoom/$y/$x"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExplorarScreen(
    busqueda: String,
    estacionesFavoritas: List<EstacionEntity>,
    estaciones: List<EstacionEntity>,
    ubicacionUsuario: UbicacionUsuario?,
    cargandoUbicacion: Boolean,
    tienePermisoUbicacion: Boolean,
    esModoOscuro: Boolean,
    onBusquedaChange: (String) -> Unit,
    onSolicitarUbicacion: () -> Unit,
    onSeleccionarEstacionDetalle: (String) -> Unit,
    onReportarEstacion: (String) -> Unit,
    onAlternarFavorita: (EstacionEntity) -> Unit,
    onIrACompararSalidas: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var estacionSeleccionadaId by remember { mutableStateOf<String?>(null) }
    var puntoDestinoMapa by remember { mutableStateOf<GeoPoint?>(null) }
    var centrarEnUsuarioAlRecibir by remember { mutableStateOf(false) }

    val estacionEnSheet = remember(estaciones, estacionSeleccionadaId) {
        estaciones.find { it.id == estacionSeleccionadaId }
    }

    val mapView = remember {
        MapView(context).apply {
            setTileSource(ArcGisWorldStreetMapTileSource)
            setMultiTouchControls(true)
            zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
            controller.setZoom(ZOOM_INICIAL_CDMX)
            controller.setCenter(CENTRO_CDMX)
            overlayManager.tilesOverlay.setColorFilter(
                if (esModoOscuro) TilesOverlay.INVERT_COLORS else null
            )
        }
    }

    LaunchedEffect(esModoOscuro) {
        mapView.overlayManager.tilesOverlay.setColorFilter(
            if (esModoOscuro) TilesOverlay.INVERT_COLORS else null
        )
        mapView.invalidate()
    }

    val iconosPorNivel = remember(context) {
        NivelOcupacion.entries.associateWith { nivel ->
            crearIconoMarcadorEstacion(context, nivel, favorita = false)
        }
    }
    val iconosFavoritaPorNivel = remember(context) {
        NivelOcupacion.entries.associateWith { nivel ->
            crearIconoMarcadorEstacion(context, nivel, favorita = true)
        }
    }
    val iconoUsuario = remember(context) {
        crearIconoUbicacionUsuario(context)
    }

    val permisoUbicacionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { resultados ->
        val concedido = resultados.values.any { it }
        if (concedido) {
            centrarEnUsuarioAlRecibir = true
            onSolicitarUbicacion()
        }
    }

    LaunchedEffect(tienePermisoUbicacion) {
        if (tienePermisoUbicacion && ubicacionUsuario == null) {
            onSolicitarUbicacion()
        }
    }

    LaunchedEffect(ubicacionUsuario, centrarEnUsuarioAlRecibir) {
        if (centrarEnUsuarioAlRecibir && ubicacionUsuario != null) {
            mapView.controller.animateTo(
                GeoPoint(ubicacionUsuario.latitud, ubicacionUsuario.longitud),
                ZOOM_ENFOQUE_ESTACION,
                400L
            )
            centrarEnUsuarioAlRecibir = false
        }
    }

    LaunchedEffect(puntoDestinoMapa) {
        puntoDestinoMapa?.let { destino ->
            mapView.controller.animateTo(destino, ZOOM_ENFOQUE_ESTACION, 350L)
            puntoDestinoMapa = null
        }
    }

    DisposableEffect(lifecycleOwner, mapView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        mapView.onResume()
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapView.onPause()
            mapView.onDetach()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AndroidView(
            factory = { mapView },
            update = { view ->
                view.overlays.clear()

                estaciones.forEach { estacion ->
                    val marker = Marker(view).apply {
                        position = GeoPoint(estacion.latitud, estacion.longitud)
                        title = estacion.nombre
                        snippet = "${estacion.linea} - ${estacion.ocupacionActual.etiquetaMapa}"
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                        icon = if (estacion.esFavorita) {
                            iconosFavoritaPorNivel[estacion.ocupacionActual]
                        } else {
                            iconosPorNivel[estacion.ocupacionActual]
                        }
                        setOnMarkerClickListener { _, _ ->
                            estacionSeleccionadaId = estacion.id
                            puntoDestinoMapa = GeoPoint(estacion.latitud, estacion.longitud)
                            true
                        }
                    }
                    view.overlays.add(marker)
                }

                if (ubicacionUsuario != null) {
                    val userMarker = Marker(view).apply {
                        position = GeoPoint(ubicacionUsuario.latitud, ubicacionUsuario.longitud)
                        title = "Tu ubicación"
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                        icon = iconoUsuario
                        setInfoWindow(null)
                    }
                    view.overlays.add(userMarker)
                }

                view.invalidate()
            },
            modifier = Modifier.fillMaxSize()
        )

        // Barra superior flotante: buscador estilo letrero + accesos rápidos
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                shadowElevation = 4.dp,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)
            ) {
                OutlinedTextField(
                    value = busqueda,
                    onValueChange = onBusquedaChange,
                    placeholder = {
                        Text(
                            text = "Buscar estación o línea...",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = "Buscar estación",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                    trailingIcon = {
                        if (busqueda.isNotEmpty()) {
                            IconButton(onClick = { onBusquedaChange("") }) {
                                Icon(
                                    imageVector = Icons.Outlined.Clear,
                                    contentDescription = "Limpiar búsqueda"
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Pastilla de alto contraste para "Comparar salidas"
                val fondoComparar = if (esModoOscuro) {
                    MaterialTheme.colorScheme.primary
                } else {
                    TintaOscuraCdmx
                }
                Surface(
                    onClick = onIrACompararSalidas,
                    shape = RoundedCornerShape(10.dp),
                    color = fondoComparar,
                    contentColor = Color.White,
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
                    shadowElevation = 3.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.CompareArrows,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "COMPARAR SALIDAS",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                val chipsEstaciones = if (busqueda.isNotBlank()) {
                    estaciones.take(5)
                } else {
                    estacionesFavoritas
                }

                chipsEstaciones.forEach { estacion ->
                    Surface(
                        onClick = {
                            estacionSeleccionadaId = estacion.id
                            puntoDestinoMapa = GeoPoint(estacion.latitud, estacion.longitud)
                        },
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
                        shadowElevation = 2.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            if (estacion.esFavorita) {
                                Icon(
                                    imageVector = Icons.Filled.Star,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                            Text(
                                text = estacion.nombre,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Pastilla de leyenda con borde definido por encima del FAB de Reportar
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(start = 16.dp, end = 16.dp, bottom = 86.dp)
        ) {
            LeyendaOcupacionMapa()
        }

        // Botón "Mi ubicación" en esquina inferior izquierda, estilo letrero
        Surface(
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
            shadowElevation = 3.dp,
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 16.dp, bottom = 22.dp)
        ) {
            SmallFloatingActionButton(
                onClick = {
                    if (tienePermisoUbicacion) {
                        centrarEnUsuarioAlRecibir = true
                        onSolicitarUbicacion()
                    } else {
                        permisoUbicacionLauncher.launch(LocationHelper.PERMISOS_UBICACION)
                    }
                },
                shape = RoundedCornerShape(12.dp),
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary,
                elevation = FloatingActionButtonDefaults.elevation(
                    defaultElevation = 0.dp,
                    pressedElevation = 0.dp,
                    focusedElevation = 0.dp,
                    hoveredElevation = 0.dp
                )
            ) {
                if (cargandoUbicacion) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(
                        imageVector = Icons.Outlined.MyLocation,
                        contentDescription = "Mi ubicación"
                    )
                }
            }
        }
    }

    if (estacionEnSheet != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { estacionSeleccionadaId = null },
            sheetState = sheetState
        ) {
            ResumenEstacionBottomSheet(
                estacion = estacionEnSheet,
                onAlternarFavorita = { onAlternarFavorita(estacionEnSheet) },
                onVerDetalle = {
                    val id = estacionEnSheet.id
                    estacionSeleccionadaId = null
                    onSeleccionarEstacionDetalle(id)
                },
                onReportarAqui = {
                    val id = estacionEnSheet.id
                    estacionSeleccionadaId = null
                    onReportarEstacion(id)
                }
            )
        }
    }
}

@Composable
private fun ResumenEstacionBottomSheet(
    estacion: EstacionEntity,
    onAlternarFavorita: () -> Unit,
    onVerDetalle: () -> Unit,
    onReportarAqui: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Outlined.Train,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 4.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = estacion.nombre,
                    style = MaterialTheme.typography.titleLarge
                )
                BadgeLineaCdmx(lineaTexto = estacion.linea)
            }
            IconButton(onClick = onAlternarFavorita) {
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

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            BadgeOcupacion(nivel = estacion.ocupacionActual)

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.People,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${estacion.confirmacionesActuales} confirmaciones",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onVerDetalle,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.weight(1f)
            ) {
                Text("VER DETALLE", fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = onReportarAqui,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CdmxClaroSecondary,
                    contentColor = Color.White
                ),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Campaign,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("REPORTAR", fontWeight = FontWeight.ExtraBold)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun LeyendaOcupacionMapa() {
    val tokens = EcoRutaThemeTokens.colors
    Surface(
        shape = RoundedCornerShape(10.dp),
        shadowElevation = 4.dp,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PuntoLeyenda("Vacío", tokens.ocupacionVacio)
            PuntoLeyenda("Normal", tokens.ocupacionNormal)
            PuntoLeyenda("Lleno", tokens.ocupacionLleno)
            PuntoLeyenda("Muy lleno", tokens.ocupacionMuyLleno)
        }
    }
}

@Composable
private fun PuntoLeyenda(texto: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(9.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = texto.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

private fun crearIconoMarcadorEstacion(
    context: Context,
    nivel: NivelOcupacion,
    favorita: Boolean
): Drawable {
    val density = context.resources.displayMetrics.density
    val widthPx = (34 * density).toInt()
    val heightPx = (44 * density).toInt()
    val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    val colorPrincipal = when (nivel) {
        NivelOcupacion.VACIO -> AndroidColor.parseColor("#00A859")
        NivelOcupacion.NORMAL -> AndroidColor.parseColor("#EAB308")
        NivelOcupacion.LLENO -> AndroidColor.parseColor("#F25C19")
        NivelOcupacion.MUY_LLENO -> AndroidColor.parseColor("#D90429")
    }

    val cx = widthPx / 2f
    val cy = 16 * density
    val radius = 13 * density

    // Punta inferior del pin
    val path = android.graphics.Path().apply {
        moveTo(cx - radius * 0.72f, cy + radius * 0.55f)
        lineTo(cx, heightPx - 2 * density)
        lineTo(cx + radius * 0.72f, cy + radius * 0.55f)
        close()
    }

    val bordePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = if (favorita) AndroidColor.parseColor("#E4007C") else AndroidColor.parseColor("#141519")
        style = Paint.Style.FILL
    }
    val rellenoPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = colorPrincipal
        style = Paint.Style.FILL
    }
    val centroPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.WHITE
        style = Paint.Style.FILL
    }

    canvas.drawPath(path, bordePaint)
    canvas.drawCircle(cx, cy, radius + 2 * density, bordePaint)
    canvas.drawPath(path, rellenoPaint)
    canvas.drawCircle(cx, cy, radius, rellenoPaint)
    canvas.drawCircle(cx, cy, 4.5f * density, centroPaint)

    return BitmapDrawable(context.resources, bitmap)
}

private fun crearIconoUbicacionUsuario(context: Context): Drawable {
    val density = context.resources.displayMetrics.density
    val sizePx = (28 * density).toInt()
    val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    val center = sizePx / 2f
    val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.argb(65, 37, 99, 235)
        style = Paint.Style.FILL
    }
    val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.WHITE
        style = Paint.Style.FILL
    }
    val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.parseColor("#2563EB")
        style = Paint.Style.FILL
    }

    canvas.drawCircle(center, center, 12 * density, haloPaint)
    canvas.drawCircle(center, center, 7.5f * density, borderPaint)
    canvas.drawCircle(center, center, 5.5f * density, dotPaint)

    return BitmapDrawable(context.resources, bitmap)
}
