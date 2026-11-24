package com.example.ecoruta

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.ecoruta.feature.reporting.AlertasScreen
import com.example.ecoruta.feature.reporting.ReportarScreen
import com.example.ecoruta.feature.reporting.ReporteViewModel
import com.example.ecoruta.feature.routes.MisRutasScreen
import com.example.ecoruta.feature.routes.NuevaRutaScreen
import com.example.ecoruta.feature.routes.RutasViewModel
import com.example.ecoruta.feature.settings.AjustesScreen
import com.example.ecoruta.ui.theme.EcoRutaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EcoRutaApp()
        }
    }
}

@Composable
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
