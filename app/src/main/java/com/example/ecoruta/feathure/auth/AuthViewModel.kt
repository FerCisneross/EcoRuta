package com.example.ecoruta.feature.auth

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ecoruta.core.datastore.AjustesUsuario
import com.example.ecoruta.core.datastore.UserPreferencesRepository
import com.example.ecoruta.core.model.TemaApp
import com.google.firebase.auth.FirebaseAuth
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

    fun iniciarSesionConGoogle(activityContext: Context) {
        viewModelScope.launch {
            _errorMensaje.value = null
            val helper = GoogleAuthHelper(activityContext)
            helper.obtenerIdTokenGoogle()
                .onSuccess { token ->
                    authRepo.iniciarConGoogleIdToken(token)
                        .onFailure { _errorMensaje.value = "Error al autenticar con Firebase." }
                }
                .onFailure {
                    _errorMensaje.value = "No se pudo completar el inicio con Google."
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

    companion object {
        fun provideFactory(context: Context): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val prefs = UserPreferencesRepository(context.applicationContext)
                    val repo = AuthRepository(FirebaseAuth.getInstance(), prefs)
                    return AuthViewModel(repo, prefs) as T
                }
            }
    }
}