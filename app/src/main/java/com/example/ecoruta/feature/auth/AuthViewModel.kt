package com.example.ecoruta.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ecoruta.core.datastore.AjustesUsuario
import com.example.ecoruta.core.datastore.UserPreferencesRepository
import com.example.ecoruta.core.di.AppContainer
import com.example.ecoruta.core.model.TemaApp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AuthViewModel(
    private val authRepo: AuthRepository,
    private val prefsRepo: UserPreferencesRepository
) : ViewModel() {

    val sessionState: StateFlow<SessionState> = authRepo.sessionState
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SessionState.Cargando)

    val ajustes: StateFlow<AjustesUsuario> = prefsRepo.ajustesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AjustesUsuario())

    private val _errorMensaje = MutableStateFlow<String?>(null)
    val errorMensaje: StateFlow<String?> = _errorMensaje.asStateFlow()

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
                        prefsRepo = appContainer.userPreferencesRepository
                    ) as T
                }
            }
    }
}
