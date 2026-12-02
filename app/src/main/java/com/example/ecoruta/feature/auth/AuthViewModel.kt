package com.example.ecoruta.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ecoruta.core.data.EstacionRepository
import com.example.ecoruta.core.data.ReporteRepository
import com.example.ecoruta.core.data.RutaRepository
import com.example.ecoruta.core.datastore.AjustesUsuario
import com.example.ecoruta.core.datastore.UserPreferencesRepository
import com.example.ecoruta.core.di.AppContainer
import com.example.ecoruta.core.model.TemaApp
import com.example.ecoruta.core.notifications.EcoRutaNotificationHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AuthViewModel(
    private val authRepo: AuthRepository,
    private val prefsRepo: UserPreferencesRepository,
    private val notificationHelper: EcoRutaNotificationHelper,
    private val rutaRepo: RutaRepository,
    private val estacionRepo: EstacionRepository,
    private val reporteRepo: ReporteRepository,
    private val onActualizarProgramacionAlertas: (AjustesUsuario) -> Unit
    private val prefsRepo: UserPreferencesRepository
) : ViewModel() {

    val sessionState: StateFlow<SessionState> = authRepo.sessionState
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SessionState.Cargando)

    val ajustes: StateFlow<AjustesUsuario> = prefsRepo.ajustesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AjustesUsuario())

    private val _errorMensaje = MutableStateFlow<String?>(null)
    val errorMensaje: StateFlow<String?> = _errorMensaje.asStateFlow()

    private val _mensajeNotificacion = MutableStateFlow<String?>(null)
    val mensajeNotificacion: StateFlow<String?> = _mensajeNotificacion.asStateFlow()

    fun tienePermisoNotificaciones(): Boolean = notificationHelper.tienePermisoNotificaciones()

    fun iniciarSesionConCredenciales(correo: String, contrasena: String) {
        viewModelScope.launch {
            _errorMensaje.value = null
            authRepo.iniciarSesionFija(correo, contrasena)
                .onFailure { error ->
                    _errorMensaje.value = error.message ?: "Correo o contraseña incorrectos."
                }
        }
    }

    fun entrarSinCuenta() {
        viewModelScope.launch {
            _errorMensaje.value = null
            authRepo.entrarComoInvitado()
        }
    }

    fun cambiarTema(tema: TemaApp) {
        viewModelScope.launch { prefsRepo.actualizarTema(tema) }
    }

    fun cambiarAlertas(
        incidentes: Boolean? = null,
        saturacion: Boolean? = null,
        resumen: Boolean? = null
    ) {
        viewModelScope.launch {
            prefsRepo.actualizarAlertas(incidentes, saturacion, resumen)
            val actualizados = prefsRepo.ajustesFlow.first()
            onActualizarProgramacionAlertas(actualizados)
        }
    }

    fun probarAlertaAhora() {
        viewModelScope.launch {
            if (!notificationHelper.tienePermisoNotificaciones()) {
                _mensajeNotificacion.value =
                    "Activa el permiso de notificaciones del sistema para recibir alertas."
                return@launch
            }

            val rutas = rutaRepo.rutasFlow.first()
            val estaciones = estacionRepo.estacionesFlow.first()
            val reportesVigentes = reporteRepo.observarTodosReportesVigentes().first()

            val enviada = notificationHelper.dispararAlertaPruebaDesdeRoom(
                rutas = rutas,
                estaciones = estaciones,
                reportesVigentes = reportesVigentes
            )
            _mensajeNotificacion.value = if (enviada) {
                "Notificación de prueba enviada con los datos actuales de Room."
            } else {
                "No se pudo mostrar la notificación. Revisa los permisos del sistema."
            }
        }
    }

    fun registrarPermisoNotificacionesDenegado() {
        _mensajeNotificacion.value =
            "Permiso de notificaciones denegado. Puedes habilitarlo desde los ajustes del dispositivo."
    }

        }
    }

    fun cerrarSesion() {
        viewModelScope.launch { authRepo.cerrarSesion() }
    }

    fun limpiarError() {
        _errorMensaje.value = null
    }

    companion object {
        fun provideFactory(appContainer: AppContainer): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return AuthViewModel(
                        authRepo = appContainer.authRepository,
                        prefsRepo = appContainer.userPreferencesRepository,
                        notificationHelper = appContainer.notificationHelper,
                        rutaRepo = appContainer.rutaRepository,
                        estacionRepo = appContainer.estacionRepository,
                        reporteRepo = appContainer.reporteRepository,
                        onActualizarProgramacionAlertas = appContainer::actualizarProgramacionAlertas
                        prefsRepo = appContainer.userPreferencesRepository
                    ) as T
                }
            }
    }
}
