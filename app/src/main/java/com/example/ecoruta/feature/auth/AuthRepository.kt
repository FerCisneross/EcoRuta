package com.example.ecoruta.feature.auth

import com.example.ecoruta.core.datastore.UserPreferencesRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AuthRepository(
    private val firebaseAuth: FirebaseAuth,
    private val prefsRepo: UserPreferencesRepository
) {
    val sessionState: Flow<SessionState> = prefsRepo.ajustesFlow.map { ajustes ->
        if (ajustes.sesionLocalActiva) {
            SessionState.Autenticado(
                USUARIO_FIJO.copy(reportesConfirmados = ajustes.reportesConfirmados)
            )
        } else {
            SessionState.Invitado
        }
    }

    suspend fun iniciarSesionFija(correo: String, contrasena: String): Result<Unit> {
        val correoNormalizado = correo.trim()
        return if (
            correoNormalizado.equals(CORREO_FIJO, ignoreCase = true) &&
            contrasena == CONTRASENA_FIJA
        ) {
            prefsRepo.activarSesionLocal(true)
            prefsRepo.activarModoInvitado(false)
            Result.success(Unit)
        } else {
            Result.failure(IllegalArgumentException("Correo o contraseña incorrectos."))
        }
    }

    suspend fun entrarComoInvitado() {
        prefsRepo.activarSesionLocal(false)
        prefsRepo.activarModoInvitado(true)
    }

    suspend fun cerrarSesion() {
        firebaseAuth.signOut()
        prefsRepo.activarSesionLocal(false)
        prefsRepo.activarModoInvitado(false)
    }

    companion object {
        const val CORREO_FIJO = "usuario@ecoruta.com"
        const val CONTRASENA_FIJA = "ecoruta123"

        private val USUARIO_FIJO = UsuarioPerfil(
            uid = "usuario_fijo_ecoruta",
            nombre = "Usuario EcoRuta",
            correo = CORREO_FIJO,
            fotoUrl = null,
            reportesConfirmados = 0
        )
    }
}
