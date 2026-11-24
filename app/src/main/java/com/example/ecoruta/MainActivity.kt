package com.example.ecoruta

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.*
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
import com.example.ecoruta.feature.auth.LoginRequeridoDialog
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
    val appContainer = remember(context) {
        (context.applicationContext as EcoRutaApplication).container
    }
    val authViewModel: AuthViewModel = viewModel(
        factory = AuthViewModel.provideFactory(appContainer)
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

        NavHost(
            navController = navController,
            startDestination = RutasApp.INICIO
        ) {
            composable(RutasApp.INICIO) {
                InicioModularScreen(
                    session = sessionState,
                    onIrAAjustes = {
                        navController.navigate(RutasApp.AJUSTES)
                    },
                    onSolicitarLoginParaReportar = {
                        authViewModel.limpiarError()
                        mostrarDialogoLogin = true
                    }
                )
            }

            composable(RutasApp.AJUSTES) {
                AjustesScreen(
                    session = sessionState,
                    ajustes = ajustes,
                    onCambiarTema = authViewModel::cambiarTema,
                    onCambiarAlertas = authViewModel::cambiarAlertas,
                    onSolicitarInicioSesion = {
                        authViewModel.limpiarError()
                        mostrarDialogoLogin = true
                    },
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