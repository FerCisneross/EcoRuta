package com.example.ecoruta.feature.auth

import com.example.ecoruta.core.datastore.UserPreferencesRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class AuthRepository(
    private val firebaseAuth: FirebaseAuth,
    private val prefsRepo: UserPreferencesRepository
) {
    private val firebaseUserFlow = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            trySend(auth.currentUser)
        }
        firebaseAuth.addAuthStateListener(listener)
        awaitClose { firebaseAuth.removeAuthStateListener(listener) }
    }

    val sessionState: Flow<SessionState> = combine(
        firebaseUserFlow,
        prefsRepo.ajustesFlow
    ) { user, ajustes ->
        when {
            user != null -> SessionState.Autenticado(
                UsuarioPerfil(
                    uid = user.uid,
                    nombre = user.displayName ?: "Usuario EcoRuta",
                    correo = user.email ?: "",
                    fotoUrl = user.photoUrl?.toString()
                )
            )
            ajustes.esInvitado -> SessionState.Invitado
            else -> SessionState.NoAutenticado
        }
    }

    suspend fun iniciarConGoogleIdToken(idToken: String): Result<Unit> = runCatching {
        val credencial = GoogleAuthProvider.getCredential(idToken, null)
        suspendCancellableCoroutine<Unit> { cont ->
            firebaseAuth.signInWithCredential(credencial)
                .addOnSuccessListener { cont.resume(Unit) }
                .addOnFailureListener { cont.resumeWithException(it) }
        }
        prefsRepo.activarModoInvitado(false)
    }

    suspend fun entrarComoInvitado() {
        firebaseAuth.signOut()
        prefsRepo.activarModoInvitado(true)
    }

    suspend fun cerrarSesion() {
        firebaseAuth.signOut()
        prefsRepo.activarModoInvitado(false)
    }
}