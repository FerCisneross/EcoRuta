package com.example.ecoruta.core.datastore

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ecoruta.core.model.TemaApp
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "ecoruta_prefs")

data class AjustesUsuario(
    val sesionLocalActiva: Boolean = false,
    val esInvitado: Boolean = false,
    val reportesConfirmados: Int = 0,
    val tema: TemaApp = TemaApp.SISTEMA,
    val alertaIncidentes: Boolean = true,
    val alertaSaturacionMiHora: Boolean = true,
    val alertaResumenAntesSalir: Boolean = false,
    val ubicacionSoloAlUsar: Boolean = true
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val SESION_LOCAL_ACTIVA = booleanPreferencesKey("sesion_local_activa")
        val ES_INVITADO = booleanPreferencesKey("es_invitado")
        val REPORTES_CONFIRMADOS = intPreferencesKey("reportes_confirmados")
        val TEMA = stringPreferencesKey("tema_app")
        val ALERTA_INCIDENTES = booleanPreferencesKey("alerta_incidentes")
        val ALERTA_SATURACION = booleanPreferencesKey("alerta_saturacion")
        val ALERTA_RESUMEN = booleanPreferencesKey("alerta_resumen")
    }

    val ajustesFlow: Flow<AjustesUsuario> = context.dataStore.data.map { prefs ->
        AjustesUsuario(
            sesionLocalActiva = prefs[Keys.SESION_LOCAL_ACTIVA] ?: false,
            esInvitado = prefs[Keys.ES_INVITADO] ?: false,
            reportesConfirmados = prefs[Keys.REPORTES_CONFIRMADOS] ?: 0,
            tema = runCatching { TemaApp.valueOf(prefs[Keys.TEMA] ?: TemaApp.SISTEMA.name) }
                .getOrDefault(TemaApp.SISTEMA),
            alertaIncidentes = prefs[Keys.ALERTA_INCIDENTES] ?: true,
            alertaSaturacionMiHora = prefs[Keys.ALERTA_SATURACION] ?: true,
            alertaResumenAntesSalir = prefs[Keys.ALERTA_RESUMEN] ?: false
        )
    }

    suspend fun activarSesionLocal(activa: Boolean) {
        context.dataStore.edit { it[Keys.SESION_LOCAL_ACTIVA] = activa }
    }

    suspend fun activarModoInvitado(activo: Boolean) {
        context.dataStore.edit { it[Keys.ES_INVITADO] = activo }
    }

    suspend fun incrementarReportesConfirmados() {
        context.dataStore.edit { prefs ->
            val actual = prefs[Keys.REPORTES_CONFIRMADOS] ?: 0
            prefs[Keys.REPORTES_CONFIRMADOS] = actual + 1
        }
    }

    suspend fun actualizarTema(tema: TemaApp) {
        context.dataStore.edit { it[Keys.TEMA] = tema.name }
    }

    suspend fun actualizarAlertas(
        incidentes: Boolean? = null,
        saturacion: Boolean? = null,
        resumen: Boolean? = null
    ) {
        context.dataStore.edit { prefs ->
            incidentes?.let { prefs[Keys.ALERTA_INCIDENTES] = it }
            saturacion?.let { prefs[Keys.ALERTA_SATURACION] = it }
            resumen?.let { prefs[Keys.ALERTA_RESUMEN] = it }
        }
    }
}
