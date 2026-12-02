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
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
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
import com.example.ecoruta.ui.components.BadgeOcupacion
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.automirrored.outlined.CompareArrows
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ecoruta.core.database.EstacionEntity
import com.example.ecoruta.ui.components.BadgeOcupacion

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

        // Barra superior flotante: búsqueda + accesos rápidos
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(28.dp),
                shadowElevation = 4.dp,
                color = MaterialTheme.colorScheme.surface
            ) {
    onBusquedaChange: (String) -> Unit,
    onSeleccionarEstacion: (String) -> Unit,
    onAlternarFavorita: (EstacionEntity) -> Unit,
    onIrACompararSalidas: () -> Unit,
    onRegresar: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Explorar estaciones") },
                navigationIcon = {
                    IconButton(onClick = onRegresar) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Regresar"
                        )
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                OutlinedTextField(
                    value = busqueda,
                    onValueChange = onBusquedaChange,
                    placeholder = { Text("¿A dónde vas?") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = "Buscar estación"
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
                    shape = RoundedCornerShape(28.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AssistChip(
                    onClick = onIrACompararSalidas,
                    label = { Text("Comparar salidas") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.CompareArrows,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )

                val chipsEstaciones = if (busqueda.isNotBlank()) {
                    estaciones.take(5)
                } else {
                    estacionesFavoritas
                }

                chipsEstaciones.forEach { estacion ->
                    AssistChip(
                        onClick = {
                            estacionSeleccionadaId = estacion.id
                            puntoDestinoMapa = GeoPoint(estacion.latitud, estacion.longitud)
                        },
                        label = { Text(estacion.nombre) },
                        leadingIcon = if (estacion.esFavorita) {
                            {
                                Icon(
                                    imageVector = Icons.Filled.Star,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        } else {
                            null
                        },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        )
                    )
                }
            }
        }

        // Pastilla de leyenda ubicada por encima del FAB de Reportar para evitar solapamientos
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(start = 16.dp, end = 16.dp, bottom = 84.dp)
        ) {
            LeyendaOcupacionMapa()
        }

        // Botón "Mi ubicación" en la esquina inferior izquierda, alineado con el FAB de Reportar
        SmallFloatingActionButton(
            onClick = {
                if (tienePermisoUbicacion) {
                    centrarEnUsuarioAlRecibir = true
                    onSolicitarUbicacion()
                } else {
                    permisoUbicacionLauncher.launch(LocationHelper.PERMISOS_UBICACION)
                }
            },
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 16.dp, bottom = 24.dp)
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
            item {
                FilledTonalButton(
                    onClick = onIrACompararSalidas,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.CompareArrows,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Comparar salidas hacia destino")
                }
            }

            item {
                Text(
                    text = "Estaciones favoritas",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            if (estacionesFavoritas.isEmpty()) {
                item {
                    OutlinedCard(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.outlinedCardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                        )
                    ) {
                        Text(
                            text = if (busqueda.isBlank()) {
                                "Aún no tienes estaciones favoritas. Toca la estrella en cualquier estación para fijarla aquí."
                            } else {
                                "No hay estaciones favoritas que coincidan con tu búsqueda."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            } else {
                items(estacionesFavoritas, key = { "fav_${it.id}" }) { estacion ->
                    TarjetaEstacion(
                        estacion = estacion,
                        onClick = { onSeleccionarEstacion(estacion.id) },
                        onAlternarFavorita = { onAlternarFavorita(estacion) }
                    )
                }
            }

            item {
                Text(
                    text = if (busqueda.isBlank()) "Todas las estaciones" else "Resultados",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            if (estaciones.isEmpty()) {
                item {
                    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "No se encontraron estaciones para \"$busqueda\".",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(estaciones, key = { it.id }) { estacion ->
                    TarjetaEstacion(
                        estacion = estacion,
                        onClick = { onSeleccionarEstacion(estacion.id) },
                        onAlternarFavorita = { onAlternarFavorita(estacion) }
                    )
                }
            }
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
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.Train,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = estacion.nombre,
                    style = MaterialTheme.typography.titleLarge,
private fun TarjetaEstacion(
    estacion: EstacionEntity,
    onClick: () -> Unit,
    onAlternarFavorita: () -> Unit
) {
    OutlinedCard(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = estacion.nombre,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = estacion.linea,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                BadgeOcupacion(
                    nivel = estacion.ocupacionActual,
                    modifier = Modifier.padding(top = 2.dp)
                )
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

        HorizontalDivider()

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
                modifier = Modifier.weight(1f)
            ) {
                Text("Ver detalle")
            }
            Button(
                onClick = onReportarAqui,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Campaign,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Reportar")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun LeyendaOcupacionMapa() {
    Surface(
        shape = RoundedCornerShape(12.dp),
        shadowElevation = 3.dp,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
    ) {
        Row(
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PuntoLeyenda("Vacío", Color(0xFF16A34A))
            PuntoLeyenda("Normal", Color(0xFFEAB308))
            PuntoLeyenda("Lleno", Color(0xFFEA580C))
            PuntoLeyenda("Muy lleno", Color(0xFFDC2626))
        }
    }
}

@Composable
private fun PuntoLeyenda(texto: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = texto,
            style = MaterialTheme.typography.labelSmall,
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
        NivelOcupacion.VACIO -> AndroidColor.parseColor("#16A34A")
        NivelOcupacion.NORMAL -> AndroidColor.parseColor("#EAB308")
        NivelOcupacion.LLENO -> AndroidColor.parseColor("#EA580C")
        NivelOcupacion.MUY_LLENO -> AndroidColor.parseColor("#DC2626")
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
        color = if (favorita) AndroidColor.parseColor("#1E3A8A") else AndroidColor.WHITE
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
    }
}
