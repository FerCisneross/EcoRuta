package com.example.ecoruta.feature.auth

data class UsuarioPerfil(
    val uid: String,
    val nombre: String,
    val correo: String,
    val fotoUrl: String?,
    val reportesConfirmados: Int = 0
)

sealed interface SessionState {
    data object Cargando : SessionState
    data object NoAutenticado : SessionState
    data object Invitado : SessionState
    data class Autenticado(val usuario: UsuarioPerfil) : SessionState

    val puedeReportarYValidar: Boolean
        get() = this is Autenticado
}