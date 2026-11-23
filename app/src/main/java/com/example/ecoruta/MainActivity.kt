package com.example.ecoruta

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ecoruta.core.model.TemaApp
import com.example.ecoruta.core.navigation.InicioModularScreen
import com.example.ecoruta.core.navigation.RutasApp
import com.example.ecoruta.feature.auth.AuthViewModel
import com.example.ecoruta.feature.auth.BienvenidaScreen
import com.example.ecoruta.feature.auth.SessionState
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
    val authViewModel: AuthViewModel = viewModel(
        factory = AuthViewModel.provideFactory(context)
    )

    val sessionState by authViewModel.sessionState.collectAsStateWithLifecycle()
    val ajustes by authViewModel.ajustes.collectAsStateWithLifecycle()
    val errorMensaje by authViewModel.errorMensaje.collectAsStateWithLifecycle()

    // Tema dinámico conectado a DataStore (HU-02)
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

        // Sincroniza automáticamente la pantalla actual con los cambios de sesión
        LaunchedEffect(sessionState) {
            val rutaActual = navController.currentDestination?.route
            when (sessionState) {
                SessionState.NoAutenticado -> {
                    if (rutaActual != RutasApp.BIENVENIDA) {
                        navController.navigate(RutasApp.BIENVENIDA) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                }
                SessionState.Invitado, is SessionState.Autenticado -> {
                    if (rutaActual == RutasApp.BIENVENIDA) {
                        navController.navigate(RutasApp.INICIO) {
                            popUpTo(RutasApp.BIENVENIDA) { inclusive = true }
                        }
                    }
                }
                SessionState.Cargando -> Unit
            }
        }

        val destinoInicial = if (sessionState is SessionState.NoAutenticado) {
            RutasApp.BIENVENIDA
        } else {
            RutasApp.INICIO
        }

        NavHost(
            navController = navController,
            startDestination = destinoInicial
        ) {
            composable(RutasApp.BIENVENIDA) {
                BienvenidaScreen(
                    errorMensaje = errorMensaje,
                    onContinuarConGoogle = {
                        authViewModel.iniciarSesionConGoogle(context)
                    },
                    onEntrarSinCuenta = {
                        authViewModel.entrarSinCuenta()
                    }
                )
            }

            composable(RutasApp.INICIO) {
                InicioModularScreen(
                    session = sessionState,
                    onIrAAjustes = {
                        navController.navigate(RutasApp.AJUSTES)
                    },
                    onCerrarSesionParaEntrar = {
                        authViewModel.cerrarSesion()
                    }
                )
            }

            composable(RutasApp.AJUSTES) {
                AjustesScreen(
                    session = sessionState,
                    ajustes = ajustes,
                    onCambiarTema = authViewModel::cambiarTema,
                    onCambiarAlertas = authViewModel::cambiarAlertas,
                    onCerrarSesion = authViewModel::cerrarSesion,
                    onRegresar = { navController.popBackStack() }
                )
            }
        }
    }
}