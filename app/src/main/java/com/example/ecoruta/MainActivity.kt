package com.example.ecoruta

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.AltRoute
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ecoruta.core.di.AppContainer
import com.example.ecoruta.core.model.TemaApp
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ecoruta.core.model.TemaApp
import com.example.ecoruta.core.navigation.InicioModularScreen
import com.example.ecoruta.core.navigation.RutasApp
import com.example.ecoruta.feature.auth.AuthViewModel
import com.example.ecoruta.feature.auth.LoginRequeridoDialog
import com.example.ecoruta.feature.auth.SessionState
import com.example.ecoruta.feature.explore.CompararSalidasScreen
import com.example.ecoruta.feature.explore.DetalleEstacionScreen
import com.example.ecoruta.feature.explore.ExplorarScreen
import com.example.ecoruta.feature.explore.ExplorarViewModel
import com.example.ecoruta.feature.offline.BannerSinConexion
import com.example.ecoruta.feature.reporting.AlertasScreen
import com.example.ecoruta.feature.reporting.ReportarScreen
import com.example.ecoruta.feature.reporting.ReporteViewModel
import com.example.ecoruta.feature.routes.MisRutasScreen
import com.example.ecoruta.feature.routes.NuevaRutaScreen
import com.example.ecoruta.feature.routes.RutasViewModel
import com.example.ecoruta.feature.settings.AjustesScreen
import com.example.ecoruta.ui.theme.CdmxClaroSecondary
import com.example.ecoruta.ui.theme.EcoRutaTheme
import com.example.ecoruta.ui.theme.EcoRutaThemeTokens
import com.example.ecoruta.ui.theme.TintaOscuraCdmx

private data class PestanaPrincipal(
    val ruta: String,
    val etiqueta: String,
    val iconoInactivo: ImageVector,
    val iconoActivo: ImageVector
)

private val PESTANAS_BARRA_INFERIOR = listOf(
    PestanaPrincipal(
        ruta = RutasApp.EXPLORAR,
        etiqueta = "Mapa",
        iconoInactivo = Icons.Outlined.Map,
        iconoActivo = Icons.Filled.Map
    ),
    PestanaPrincipal(
        ruta = RutasApp.MIS_RUTAS,
        etiqueta = "Rutas",
        iconoInactivo = Icons.AutoMirrored.Outlined.AltRoute,
        iconoActivo = Icons.AutoMirrored.Outlined.AltRoute
    ),
    PestanaPrincipal(
        ruta = RutasApp.ALERTAS,
        etiqueta = "Alertas",
        iconoInactivo = Icons.Outlined.Notifications,
        iconoActivo = Icons.Filled.Notifications
    ),
    PestanaPrincipal(
        ruta = RutasApp.AJUSTES,
        etiqueta = "Ajustes",
        iconoInactivo = Icons.Outlined.Settings,
        iconoActivo = Icons.Filled.Settings
    )
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val appContainer = (application as EcoRutaApplication).container
        setContent {
            EcoRutaRoot(appContainer = appContainer)
            EcoRutaApp()
        }
    }
}

@Composable
private fun EcoRutaRoot(appContainer: AppContainer) {
fun EcoRutaApp() {
    val context = LocalContext.current
    val appContainer = remember(context) {
        (context.applicationContext as EcoRutaApplication).container
    }
    val authViewModel: AuthViewModel = viewModel(
        factory = AuthViewModel.provideFactory(appContainer)
    )
    val explorarViewModel: ExplorarViewModel = viewModel(
        factory = ExplorarViewModel.provideFactory(appContainer)
    )
    val rutasViewModel: RutasViewModel = viewModel(
        factory = RutasViewModel.provideFactory(appContainer)
    )
    val reporteViewModel: ReporteViewModel = viewModel(
        factory = ReporteViewModel.provideFactory(appContainer)
    )

    val sessionState by authViewModel.sessionState.collectAsStateWithLifecycle()
    val ajustes by authViewModel.ajustes.collectAsStateWithLifecycle()
    val errorLogin by authViewModel.errorMensaje.collectAsStateWithLifecycle()
    val mensajeNotificacion by authViewModel.mensajeNotificacion.collectAsStateWithLifecycle()
    val estaConectado by appContainer.networkMonitor.estaConectado.collectAsStateWithLifecycle()
    val reportesPendientes by reporteViewModel.reportesPendientesCount.collectAsStateWithLifecycle()

    val modoOscuro = when (ajustes.tema) {
        TemaApp.CLARO -> false
        TemaApp.OSCURO -> true
        TemaApp.SISTEMA -> isSystemInDarkTheme()
    }

    EcoRutaTheme(darkTheme = modoOscuro) {
        val navController = rememberNavController()
        val backStackEntry by navController.currentBackStackEntryAsState()
        val rutaActual = backStackEntry?.destination?.route
        val mostrarBarraInferior = rutaActual in RutasApp.PESTANAS_PRINCIPALES

        var mostrarDialogoLogin by remember { mutableStateOf(false) }

        LaunchedEffect(sessionState) {
            if (sessionState is SessionState.Autenticado && mostrarDialogoLogin) {
                mostrarDialogoLogin = false
                authViewModel.limpiarError()
            }
        }

        fun abrirLogin() {
            authViewModel.limpiarError()
            mostrarDialogoLogin = true
        }

        fun navegarAReportar(estacionId: String? = null) {
            navController.navigate(RutasApp.reportar(estacionId)) {
                launchSingleTop = true
            }
        }

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                BannerSinConexion(
                    estaConectado = estaConectado,
                    reportesPendientes = reportesPendientes
                )
            },
            bottomBar = {
                if (mostrarBarraInferior) {
                    val tokens = EcoRutaThemeTokens.colors
                    Column(modifier = Modifier.fillMaxWidth()) {
                        if (tokens.esModoOscuro) {
                            HorizontalDivider(
                                thickness = 1.dp,
                                color = tokens.cenefaBorde
                            )
                        }
                        NavigationBar(
                            containerColor = tokens.cenefaFondo,
                            contentColor = Color.White,
                            tonalElevation = 0.dp
                        ) {
                            PESTANAS_BARRA_INFERIOR.forEach { pestana ->
                                val seleccionada = rutaActual == pestana.ruta
                                NavigationBarItem(
                                    selected = seleccionada,
                                    onClick = {
                                        if (!seleccionada) {
                                            navController.navigate(pestana.ruta) {
                                                popUpTo(navController.graph.findStartDestination().id) {
                                                    saveState = true
                                                }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        }
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (seleccionada) {
                                                pestana.iconoActivo
                                            } else {
                                                pestana.iconoInactivo
                                            },
                                            contentDescription = pestana.etiqueta
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = pestana.etiqueta,
                                            fontWeight = if (seleccionada) {
                                                FontWeight.ExtraBold
                                            } else {
                                                FontWeight.SemiBold
                                            }
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = Color.White,
                                        selectedTextColor = if (tokens.esModoOscuro) {
                                            tokens.cenefaAcento
                                        } else {
                                            Color.White
                                        },
                                        indicatorColor = tokens.cenefaAcento,
                                        unselectedIconColor = Color(0xFFD5D8E2),
                                        unselectedTextColor = Color(0xFFA9AEBE)
                                    )
                                )
                            }
                        }
                    }
                }
            },
            floatingActionButton = {
                if (mostrarBarraInferior) {
                    val formaFab = RoundedCornerShape(14.dp)
                    Surface(
                        shape = formaFab,
                        border = BorderStroke(
                            width = 1.5.dp,
                            color = if (modoOscuro) Color(0xFF3A3E4F) else TintaOscuraCdmx
                        ),
                        shadowElevation = 4.dp,
                        color = CdmxClaroSecondary
                    ) {
                        ExtendedFloatingActionButton(
                            onClick = { navegarAReportar() },
                            shape = formaFab,
                            containerColor = CdmxClaroSecondary,
                            contentColor = Color.White,
                            elevation = FloatingActionButtonDefaults.elevation(
                                defaultElevation = 0.dp,
                                pressedElevation = 0.dp,
                                focusedElevation = 0.dp,
                                hoveredElevation = 0.dp
                            ),
                            icon = {
                                Icon(
                                    imageVector = Icons.Outlined.Campaign,
                                    contentDescription = null
                                )
                            },
                            text = {
                                Text(
                                    text = "REPORTAR",
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        )
                    }
                }
            }
        ) { innerPadding ->
            val navHostModifier = Modifier
                .fillMaxSize()
                .padding(
                    top = innerPadding.calculateTopPadding(),
                    bottom = innerPadding.calculateBottomPadding()
                )
                .let { mod ->
                    if (!estaConectado) {
                        mod.consumeWindowInsets(WindowInsets.statusBars)
                    } else {
                        mod
                    }
                }

            NavHost(
                navController = navController,
                startDestination = RutasApp.EXPLORAR,
                modifier = navHostModifier,
                enterTransition = { EnterTransition.None },
                exitTransition = { ExitTransition.None },
                popEnterTransition = { EnterTransition.None },
                popExitTransition = { ExitTransition.None },
                sizeTransform = null
            ) {
                composable(RutasApp.EXPLORAR) {
                    val busqueda by explorarViewModel.busqueda.collectAsStateWithLifecycle()
                    val favoritas by explorarViewModel.estacionesFavoritas.collectAsStateWithLifecycle()
                    val estaciones by explorarViewModel.estacionesFiltradas.collectAsStateWithLifecycle()
                    val ubicacionUsuario by explorarViewModel.ubicacionUsuario.collectAsStateWithLifecycle()
                    val cargandoUbicacion by explorarViewModel.cargandoUbicacion.collectAsStateWithLifecycle()

                    ExplorarScreen(
                        busqueda = busqueda,
                        estacionesFavoritas = favoritas,
                        estaciones = estaciones,
                        ubicacionUsuario = ubicacionUsuario,
                        cargandoUbicacion = cargandoUbicacion,
                        tienePermisoUbicacion = explorarViewModel.tienePermisoUbicacion(),
                        esModoOscuro = modoOscuro,
                        onBusquedaChange = explorarViewModel::actualizarBusqueda,
                        onSolicitarUbicacion = explorarViewModel::actualizarUbicacionUsuario,
                        onSeleccionarEstacionDetalle = { estacionId ->
                            navController.navigate(RutasApp.detalleEstacion(estacionId))
                        },
                        onReportarEstacion = { estacionId ->
                            navegarAReportar(estacionId)
                        },
                        onAlternarFavorita = explorarViewModel::alternarFavorita,
                        onIrACompararSalidas = {
                            navController.navigate(RutasApp.COMPARAR_SALIDAS)
                        }
                    )
                }

                composable(
                    route = RutasApp.DETALLE_ESTACION,
                    arguments = listOf(
                        navArgument(RutasApp.ARG_ESTACION_ID) { type = NavType.StringType }
                    )
                ) { entry ->
                    val estacionId = entry.arguments?.getString(RutasApp.ARG_ESTACION_ID).orEmpty()
                    val estacion by remember(estacionId) {
                        explorarViewModel.observarEstacion(estacionId)
                    }.collectAsStateWithLifecycle(initialValue = null)
                    val reportesEstacion by remember(estacionId) {
                        reporteViewModel.observarReportesEstacion(estacionId)
                    }.collectAsStateWithLifecycle(initialValue = emptyList())

                    DetalleEstacionScreen(
                        estacion = estacion,
                        reportesEstacion = reportesEstacion,
                        estaConectado = estaConectado,
                        onAlternarFavorita = explorarViewModel::alternarFavorita,
                        onIrAReportarEstacion = { id -> navegarAReportar(id) },
                        onIrACompararSalidas = {
                            navController.navigate(RutasApp.COMPARAR_SALIDAS)
                        },
                        onRegresar = { navController.popBackStack() }
                    )
                }

                composable(RutasApp.COMPARAR_SALIDAS) {
                    val alternativas by explorarViewModel.alternativasSalida.collectAsStateWithLifecycle()
                    CompararSalidasScreen(
                        alternativas = alternativas,
                        onRegresar = { navController.popBackStack() }
                    )
                }

                composable(RutasApp.MIS_RUTAS) {
                    val rutas by rutasViewModel.rutasConEstado.collectAsStateWithLifecycle()
                    val recomendacionIa by rutasViewModel.recomendacionIa.collectAsStateWithLifecycle()
                    val cargandoRecomendacion by rutasViewModel.cargandoRecomendacion.collectAsStateWithLifecycle()

                    MisRutasScreen(
                        rutas = rutas,
                        recomendacionIa = recomendacionIa,
                        cargandoRecomendacion = cargandoRecomendacion,
                        session = sessionState,
                        onActualizarRecomendacion = rutasViewModel::actualizarRecomendacion,
                        onAgregarRuta = {
                            navController.navigate(RutasApp.NUEVA_RUTA)
                        },
                        onEliminarRuta = { ruta ->
                            rutasViewModel.eliminarRuta(ruta, sessionState)
                        }
                    )
                }

                composable(RutasApp.NUEVA_RUTA) {
                    val estaciones by rutasViewModel.estaciones.collectAsStateWithLifecycle()
                    NuevaRutaScreen(
                        estaciones = estaciones,
                        session = sessionState,
                        onGuardarRuta = { nombre, origenId, destinoId, medios, dias, hora, alertasActivas ->
                            rutasViewModel.guardarRuta(
                                nombre = nombre,
                                origenId = origenId,
                                destinoId = destinoId,
                                mediosTransporte = medios,
                                diasSemana = dias,
                                horaSalida = hora,
                                alertasActivas = alertasActivas,
                                session = sessionState,
                                onGuardada = { navController.popBackStack() }
                            )
                        },
                        onRegresar = { navController.popBackStack() }
                    )
                }

                composable(
                    route = RutasApp.REPORTAR_ROUTE,
                    arguments = listOf(
                        navArgument(RutasApp.ARG_ESTACION_ID) {
                            type = NavType.StringType
                            nullable = true
                            defaultValue = null
                        }
                    )
                ) { entry ->
                    val estacionInicialId = entry.arguments?.getString(RutasApp.ARG_ESTACION_ID)
                    LaunchedEffect(estacionInicialId) {
                        reporteViewModel.prepararEstacionInicial(estacionInicialId)
                    }

                    val estaciones by reporteViewModel.estaciones.collectAsStateWithLifecycle()
                    val estacionSeleccionadaId by reporteViewModel.estacionSeleccionadaId.collectAsStateWithLifecycle()
                    val reporteRecienEnviado by reporteViewModel.reporteRecienEnviado.collectAsStateWithLifecycle()
                    val incidentesSeleccionados by reporteViewModel.incidentesSeleccionados.collectAsStateWithLifecycle()
                    val detallesGuardados by reporteViewModel.detallesGuardados.collectAsStateWithLifecycle()
                    val fotoPreviewUri by reporteViewModel.fotoPreviewUri.collectAsStateWithLifecycle()
                    val subiendoFoto by reporteViewModel.subiendoFoto.collectAsStateWithLifecycle()
                    val progresoSubidaFoto by reporteViewModel.progresoSubidaFoto.collectAsStateWithLifecycle()
                    val mensajeFoto by reporteViewModel.mensajeFoto.collectAsStateWithLifecycle()
                    val estadoGps by reporteViewModel.estadoGps.collectAsStateWithLifecycle()

                    ReportarScreen(
                        estaciones = estaciones,
                        estacionSeleccionadaId = estacionSeleccionadaId,
                        reporteRecienEnviado = reporteRecienEnviado,
                        incidentesSeleccionados = incidentesSeleccionados,
                        detallesGuardados = detallesGuardados,
                        fotoPreviewUri = fotoPreviewUri,
                        subiendoFoto = subiendoFoto,
                        progresoSubidaFoto = progresoSubidaFoto,
                        mensajeFoto = mensajeFoto,
                        estadoGps = estadoGps,
                        tienePermisoUbicacion = reporteViewModel.tienePermisoUbicacion(),
                        onResultadoPermisoUbicacion = reporteViewModel::registrarResultadoPermisoUbicacion,
                        onActualizarUbicacion = reporteViewModel::actualizarUbicacionGps,
                        onSeleccionarEstacion = reporteViewModel::seleccionarEstacion,
                        onReportarNivel = { nivel ->
                            reporteViewModel.enviarReporteRapido(
                                nivel = nivel,
                                session = sessionState
                            )
                        },
                        onAlternarIncidente = reporteViewModel::alternarIncidente,
                        onCrearUriCamara = reporteViewModel::crearUriTemporalCamara,
                        onFotoSeleccionada = reporteViewModel::adjuntarFotoReporte,
                        onGuardarDetalles = reporteViewModel::guardarIncidentesOpcionales,
                        onNuevoReporte = reporteViewModel::limpiarReporteRecienEnviado,
                        onIrAAlertas = {
                            navController.navigate(RutasApp.ALERTAS) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onRegresar = { navController.popBackStack() }
                    )
                }

                composable(RutasApp.ALERTAS) {
                    val alertas by reporteViewModel.alertasFiltradas.collectAsStateWithLifecycle()
                    val filtroActual by reporteViewModel.filtroAlertas.collectAsStateWithLifecycle()
                    val tieneRutas by reporteViewModel.tieneRutasGuardadas.collectAsStateWithLifecycle()

                    AlertasScreen(
                        alertas = alertas,
                        filtroActual = filtroActual,
                        tieneRutasGuardadas = tieneRutas,
                        onCambiarFiltro = reporteViewModel::cambiarFiltroAlertas,
                        onVotar = { reporteId, esConfirmacionSi ->
                            reporteViewModel.votarAlerta(
                                reporteId = reporteId,
                                esConfirmacionSi = esConfirmacionSi,
                                session = sessionState
                            )
                        }
                    )
                }

                composable(RutasApp.AJUSTES) {
                    AjustesScreen(
                        session = sessionState,
                        ajustes = ajustes,
                        tienePermisoNotificaciones = authViewModel::tienePermisoNotificaciones,
                        mensajeNotificacion = mensajeNotificacion,
                        onCambiarTema = authViewModel::cambiarTema,
                        onCambiarAlertas = authViewModel::cambiarAlertas,
                        onProbarAlertaAhora = authViewModel::probarAlertaAhora,
                        onPermisoNotificacionesDenegado = authViewModel::registrarPermisoNotificacionesDenegado,
                        onSolicitarInicioSesion = { abrirLogin() },
                        onCerrarSesion = authViewModel::cerrarSesion
                    )
                }
            }
        }

        if (mostrarDialogoLogin) {
            LoginRequeridoDialog(
                errorMensaje = errorLogin,
                onIniciarSesion = { correo, contrasena ->
                    authViewModel.iniciarSesionConCredenciales(correo, contrasena)
                },
                onSeguirLimitado = {
                    mostrarDialogoLogin = false
                    authViewModel.limpiarError()
                }
            )
        }
    }
    val errorMensaje by authViewModel.errorMensaje.collectAsStateWithLifecycle()

    var mostrarDialogoLogin by remember { mutableStateOf(false) }

    // Si inició sesión con éxito desde el diálogo, lo cierra automáticamente
    LaunchedEffect(sessionState) {
        if (sessionState is SessionState.Autenticado) {
            mostrarDialogoLogin = false
        }
    }

    val usarTemaOscuro = when (ajustes.tema) {
        TemaApp.CLARO -> false
        TemaApp.OSCURO -> true
        TemaApp.SISTEMA -> isSystemInDarkTheme()
    }

    EcoRutaTheme(darkTheme = usarTemaOscuro) {
        if (sessionState is SessionState.Cargando) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
            return@EcoRutaTheme
        }

        val navController = rememberNavController()
        val abrirDialogoLogin: () -> Unit = {
            authViewModel.limpiarError()
            mostrarDialogoLogin = true
        }

        NavHost(
            navController = navController,
            startDestination = RutasApp.INICIO,
            enterTransition = { EnterTransition.None },
            exitTransition = { ExitTransition.None },
            popEnterTransition = { EnterTransition.None },
            popExitTransition = { ExitTransition.None },
            predictivePopEnterTransition = { EnterTransition.None },
            predictivePopExitTransition = { ExitTransition.None },
            sizeTransform = null
        ) {
            composable(RutasApp.INICIO) {
                InicioModularScreen(
                    session = sessionState,
                    onIrAExplorar = {
                        navController.navigate(RutasApp.EXPLORAR)
                    },
                    onIrAMisRutas = {
                        navController.navigate(RutasApp.MIS_RUTAS)
                    },
                    onIrAReportar = {
                        navController.navigate(RutasApp.reportar())
                    },
                    onIrAAlertas = {
                        navController.navigate(RutasApp.ALERTAS)
                    },
                    onIrAAjustes = {
                        navController.navigate(RutasApp.AJUSTES)
                    },
                    onSolicitarLoginParaReportar = abrirDialogoLogin
                )
            }

            composable(RutasApp.EXPLORAR) {
                val busqueda by explorarViewModel.busqueda.collectAsStateWithLifecycle()
                val favoritas by explorarViewModel.estacionesFavoritas.collectAsStateWithLifecycle()
                val estaciones by explorarViewModel.estacionesFiltradas.collectAsStateWithLifecycle()

                ExplorarScreen(
                    busqueda = busqueda,
                    estacionesFavoritas = favoritas,
                    estaciones = estaciones,
                    onBusquedaChange = explorarViewModel::actualizarBusqueda,
                    onSeleccionarEstacion = { estacionId ->
                        navController.navigate(RutasApp.detalleEstacion(estacionId))
                    },
                    onAlternarFavorita = explorarViewModel::alternarFavorita,
                    onIrACompararSalidas = {
                        navController.navigate(RutasApp.COMPARAR_SALIDAS)
                    },
                    onRegresar = { navController.popBackStack() }
                )
            }

            composable(
                route = RutasApp.DETALLE_ESTACION,
                arguments = listOf(
                    navArgument(RutasApp.ARG_ESTACION_ID) { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val estacionId =
                    backStackEntry.arguments?.getString(RutasApp.ARG_ESTACION_ID).orEmpty()
                val estacionFlow = remember(estacionId) {
                    explorarViewModel.observarEstacion(estacionId)
                }
                val estacion by estacionFlow.collectAsStateWithLifecycle(initialValue = null)

                DetalleEstacionScreen(
                    estacion = estacion,
                    session = sessionState,
                    onAlternarFavorita = explorarViewModel::alternarFavorita,
                    onIrAReportarEstacion = { id ->
                        navController.navigate(RutasApp.reportar(id))
                    },
                    onSolicitarLoginParaReportar = abrirDialogoLogin,
                    onIrACompararSalidas = {
                        navController.navigate(RutasApp.COMPARAR_SALIDAS)
                    },
                    onRegresar = { navController.popBackStack() }
                )
            }

            composable(RutasApp.COMPARAR_SALIDAS) {
                val alternativas by explorarViewModel.alternativasSalida.collectAsStateWithLifecycle()

                CompararSalidasScreen(
                    alternativas = alternativas,
                    onRegresar = { navController.popBackStack() }
                )
            }

            composable(RutasApp.MIS_RUTAS) {
                val rutas by rutasViewModel.rutasConEstado.collectAsStateWithLifecycle()

                MisRutasScreen(
                    rutas = rutas,
                    session = sessionState,
                    onAgregarRuta = {
                        navController.navigate(RutasApp.NUEVA_RUTA)
                    },
                    onEliminarRuta = { ruta ->
                        rutasViewModel.eliminarRuta(ruta, sessionState)
                    },
                    onRegresar = { navController.popBackStack() }
                )
            }

            composable(RutasApp.NUEVA_RUTA) {
                val estaciones by rutasViewModel.estaciones.collectAsStateWithLifecycle()

                NuevaRutaScreen(
                    estaciones = estaciones,
                    session = sessionState,
                    onGuardarRuta = { nombre, origenId, destinoId, medios, dias, hora, alertas ->
                        rutasViewModel.guardarRuta(
                            nombre = nombre,
                            origenId = origenId,
                            destinoId = destinoId,
                            mediosTransporte = medios,
                            diasSemana = dias,
                            horaSalida = hora,
                            alertasActivas = alertas,
                            session = sessionState,
                            onGuardada = { navController.popBackStack() }
                        )
                    },
                    onRegresar = { navController.popBackStack() }
                )
            }

            composable(
                route = RutasApp.REPORTAR_ROUTE,
                arguments = listOf(
                    navArgument(RutasApp.ARG_ESTACION_ID) {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) { backStackEntry ->
                val estacionInicial = backStackEntry.arguments?.getString(RutasApp.ARG_ESTACION_ID)
                LaunchedEffect(estacionInicial) {
                    reporteViewModel.prepararEstacionInicial(estacionInicial)
                }

                val estaciones by reporteViewModel.estaciones.collectAsStateWithLifecycle()
                val estacionSeleccionadaId by reporteViewModel.estacionSeleccionadaId.collectAsStateWithLifecycle()
                val reporteRecienEnviado by reporteViewModel.reporteRecienEnviado.collectAsStateWithLifecycle()
                val incidentesSeleccionados by reporteViewModel.incidentesSeleccionados.collectAsStateWithLifecycle()
                val detallesGuardados by reporteViewModel.detallesGuardados.collectAsStateWithLifecycle()

                ReportarScreen(
                    estaciones = estaciones,
                    estacionSeleccionadaId = estacionSeleccionadaId,
                    reporteRecienEnviado = reporteRecienEnviado,
                    incidentesSeleccionados = incidentesSeleccionados,
                    detallesGuardados = detallesGuardados,
                    session = sessionState,
                    onSeleccionarEstacion = reporteViewModel::seleccionarEstacion,
                    onReportarNivel = { nivel ->
                        reporteViewModel.enviarReporteRapido(
                            nivel = nivel,
                            session = sessionState,
                            onRequiereLogin = abrirDialogoLogin
                        )
                    },
                    onAlternarIncidente = reporteViewModel::alternarIncidente,
                    onGuardarDetalles = reporteViewModel::guardarIncidentesOpcionales,
                    onNuevoReporte = reporteViewModel::limpiarReporteRecienEnviado,
                    onIrAAlertas = {
                        navController.navigate(RutasApp.ALERTAS)
                    },
                    onRegresar = { navController.popBackStack() }
                )
            }

            composable(RutasApp.ALERTAS) {
                val alertas by reporteViewModel.alertasFiltradas.collectAsStateWithLifecycle()
                val filtroActual by reporteViewModel.filtroAlertas.collectAsStateWithLifecycle()
                val tieneRutas by reporteViewModel.tieneRutasGuardadas.collectAsStateWithLifecycle()

                AlertasScreen(
                    alertas = alertas,
                    filtroActual = filtroActual,
                    tieneRutasGuardadas = tieneRutas,
                    onCambiarFiltro = reporteViewModel::cambiarFiltroAlertas,
                    onVotar = { reporteId, esConfirmacionSi ->
                        reporteViewModel.votarAlerta(
                            reporteId = reporteId,
                            esConfirmacionSi = esConfirmacionSi,
                            session = sessionState,
                            onRequiereLogin = abrirDialogoLogin
                        )
                    },
                    onSolicitarReportar = {
                        if (sessionState.puedeReportarYValidar) {
                            navController.navigate(RutasApp.reportar())
                        } else {
                            abrirDialogoLogin()
                        }
                    },
                    onRegresar = { navController.popBackStack() }
                )
            }

            composable(RutasApp.AJUSTES) {
                AjustesScreen(
                    session = sessionState,
                    ajustes = ajustes,
                    onCambiarTema = authViewModel::cambiarTema,
                    onCambiarAlertas = authViewModel::cambiarAlertas,
                    onSolicitarInicioSesion = abrirDialogoLogin,
                    onCerrarSesion = authViewModel::cerrarSesion,
                    onRegresar = { navController.popBackStack() }
                )
            }
        }

        if (mostrarDialogoLogin) {
            LoginRequeridoDialog(
                errorMensaje = errorMensaje,
                onIniciarSesion = { correo, contrasena ->
                    authViewModel.iniciarSesionConCredenciales(correo, contrasena)
                },
                onSeguirLimitado = {
                    authViewModel.limpiarError()
                    mostrarDialogoLogin = false
                }
            )
        }
    }
}
