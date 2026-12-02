package com.example.ecoruta.core.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.ecoruta.EcoRutaApplication
import com.example.ecoruta.core.datastore.AjustesUsuario
import com.example.ecoruta.core.model.NivelOcupacion
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit

class AlertasRutasWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as? EcoRutaApplication ?: return Result.failure()
        val container = app.container
        val notifHelper = container.notificationHelper

        if (!notifHelper.tienePermisoNotificaciones()) {
            return Result.success()
        }

        val ajustes = container.userPreferencesRepository.ajustesFlow.first()
        if (!tieneAlgunaAlertaActiva(ajustes)) {
            return Result.success()
        }

        val rutasActivas = container.rutaRepository.rutasFlow.first()
            .filter { it.alertasActivas }
        if (rutasActivas.isEmpty()) {
            return Result.success()
        }

        val estacionesPorId = container.estacionRepository.estacionesFlow.first()
            .associateBy { it.id }
        val reportesVigentes = container.reporteRepository.observarTodosReportesVigentes().first()
        val estacionesRutaIds = rutasActivas
            .flatMap { listOf(it.origenId, it.destinoId) }
            .toSet()

        val reportesEnMiRuta = reportesVigentes.filter { it.estacionId in estacionesRutaIds }

        if (ajustes.alertaIncidentes) {
            val reporteConIncidente = reportesEnMiRuta.firstOrNull { it.incidentes.isNotBlank() }
            if (reporteConIncidente != null) {
                val estacion = estacionesPorId[reporteConIncidente.estacionId]
                val nombre = estacion?.nombre ?: reporteConIncidente.estacionId
                notifHelper.mostrarNotificacion(
                    notificacionId = EcoRutaNotificationHelper.ID_NOTIF_INCIDENTE,
                    titulo = "Incidente en tu ruta: $nombre",
                    mensaje = "${reporteConIncidente.incidentes} · Nivel ${reporteConIncidente.nivel.etiquetaMapa}."
                )
            }
        }

        if (ajustes.alertaSaturacionMiHora) {
            val reporteSaturado = reportesEnMiRuta.firstOrNull {
                it.nivel == NivelOcupacion.LLENO || it.nivel == NivelOcupacion.MUY_LLENO
            }
            if (reporteSaturado != null) {
                val estacion = estacionesPorId[reporteSaturado.estacionId]
                val nombre = estacion?.nombre ?: reporteSaturado.estacionId
                notifHelper.mostrarNotificacion(
                    notificacionId = EcoRutaNotificationHelper.ID_NOTIF_SATURACION,
                    titulo = "Saturación alta en $nombre",
                    mensaje = "Nivel ${reporteSaturado.nivel.etiquetaMapa} con ${reporteSaturado.confirmacionesSi} confirmaciones. Considera ajustar tu salida."
                )
            }
        }

        if (ajustes.alertaResumenAntesSalir) {
            val rutaPrincipal = rutasActivas.first()
            val origen = estacionesPorId[rutaPrincipal.origenId]
            val destino = estacionesPorId[rutaPrincipal.destinoId]
            val estadoOrigen = origen?.ocupacionActual?.etiquetaMapa ?: "Normal"
            val estadoDestino = destino?.ocupacionActual?.etiquetaMapa ?: "Normal"
            notifHelper.mostrarNotificacion(
                notificacionId = EcoRutaNotificationHelper.ID_NOTIF_RESUMEN,
                titulo = "Resumen antes de salir: ${rutaPrincipal.nombre}",
                mensaje = "${origen?.nombre ?: rutaPrincipal.origenId}: $estadoOrigen · ${destino?.nombre ?: rutaPrincipal.destinoId}: $estadoDestino (salida ${rutaPrincipal.horaSalida})."
            )
        }

        return Result.success()
    }

    companion object {
        private const val NOMBRE_TRABAJO_ALERTAS = "ecoruta_alertas_rutas_periodico"
        private const val INTERVALO_MINUTOS = 15L

        private fun tieneAlgunaAlertaActiva(ajustes: AjustesUsuario): Boolean =
            ajustes.alertaIncidentes ||
                ajustes.alertaSaturacionMiHora ||
                ajustes.alertaResumenAntesSalir

        fun actualizarProgramacion(context: Context, ajustes: AjustesUsuario) {
            val workManager = WorkManager.getInstance(context.applicationContext)
            if (tieneAlgunaAlertaActiva(ajustes)) {
                val request = PeriodicWorkRequestBuilder<AlertasRutasWorker>(
                    INTERVALO_MINUTOS,
                    TimeUnit.MINUTES
                ).build()
                workManager.enqueueUniquePeriodicWork(
                    NOMBRE_TRABAJO_ALERTAS,
                    ExistingPeriodicWorkPolicy.KEEP,
                    request
                )
            } else {
                workManager.cancelUniqueWork(NOMBRE_TRABAJO_ALERTAS)
            }
        }
    }
}
