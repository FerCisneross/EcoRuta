package com.example.ecoruta.core.notifications

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.ecoruta.MainActivity
import com.example.ecoruta.R
import com.example.ecoruta.core.database.EstacionEntity
import com.example.ecoruta.core.database.ReporteEntity
import com.example.ecoruta.core.database.RutaHabitualEntity
import com.example.ecoruta.core.model.NivelOcupacion

class EcoRutaNotificationHelper(context: Context) {

    private val appContext = context.applicationContext

    fun crearCanalSiNecesario() {
        val manager = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (manager.getNotificationChannel(CANAL_ALERTAS_ID) != null) return

        val canal = NotificationChannel(
            CANAL_ALERTAS_ID,
            "Alertas de EcoRuta",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Avisos de incidentes, saturación alta y resúmenes de tus rutas habituales."
        }
        manager.createNotificationChannel(canal)
    }

    fun tienePermisoNotificaciones(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                appContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            NotificationManagerCompat.from(appContext).areNotificationsEnabled()
        }
    }

    @SuppressLint("MissingPermission")
    fun mostrarNotificacion(
        notificacionId: Int,
        titulo: String,
        mensaje: String
    ): Boolean {
        crearCanalSiNecesario()
        if (!tienePermisoNotificaciones()) return false

        val intent = Intent(appContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            appContext,
            notificacionId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notificacion = NotificationCompat.Builder(appContext, CANAL_ALERTAS_ID)
            .setSmallIcon(R.drawable.ic_notificacion_ecoruta)
            .setContentTitle(titulo)
            .setContentText(mensaje)
            .setStyle(NotificationCompat.BigTextStyle().bigText(mensaje))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        return runCatching {
            NotificationManagerCompat.from(appContext).notify(notificacionId, notificacion)
            true
        }.getOrDefault(false)
    }

    fun dispararAlertaPruebaDesdeRoom(
        rutas: List<RutaHabitualEntity>,
        estaciones: List<EstacionEntity>,
        reportesVigentes: List<ReporteEntity>
    ): Boolean {
        val estacionesPorId = estaciones.associateBy { it.id }
        val idsEnRuta = rutas.flatMap { listOf(it.origenId, it.destinoId) }.toSet()

        val reportePrioritario = reportesVigentes.firstOrNull { reporte ->
            reporte.estacionId in idsEnRuta &&
                (reporte.incidentes.isNotBlank() ||
                    reporte.nivel == NivelOcupacion.LLENO ||
                    reporte.nivel == NivelOcupacion.MUY_LLENO)
        } ?: reportesVigentes.firstOrNull { reporte ->
            reporte.incidentes.isNotBlank() ||
                reporte.nivel == NivelOcupacion.LLENO ||
                reporte.nivel == NivelOcupacion.MUY_LLENO
        } ?: reportesVigentes.firstOrNull()

        if (reportePrioritario != null) {
            val estacion = estacionesPorId[reportePrioritario.estacionId]
            val nombreEstacion = estacion?.nombre ?: reportePrioritario.estacionId
            val detalleIncidentes = if (reportePrioritario.incidentes.isNotBlank()) {
                " · Incidentes: ${reportePrioritario.incidentes}"
            } else {
                ""
            }
            val titulo = if (reportePrioritario.estacionId in idsEnRuta) {
                "Alerta en tu ruta: $nombreEstacion"
            } else {
                "Alerta vigente: $nombreEstacion"
            }
            val mensaje = "Ocupación ${reportePrioritario.nivel.etiquetaMapa}$detalleIncidentes (${reportePrioritario.confirmacionesSi} confirmaciones)."
            return mostrarNotificacion(ID_NOTIF_PRUEBA, titulo, mensaje)
        }

        val primeraRuta = rutas.firstOrNull()
        if (primeraRuta != null) {
            val origen = estacionesPorId[primeraRuta.origenId]
            val destino = estacionesPorId[primeraRuta.destinoId]
            val titulo = "Resumen de ruta: ${primeraRuta.nombre}"
            val mensaje = "${origen?.nombre ?: primeraRuta.origenId} (${origen?.ocupacionActual?.etiquetaMapa ?: "Normal"}) -> " +
                "${destino?.nombre ?: primeraRuta.destinoId} (${destino?.ocupacionActual?.etiquetaMapa ?: "Normal"})."
            return mostrarNotificacion(ID_NOTIF_PRUEBA, titulo, mensaje)
        }

        val estacionDestacada = estaciones.firstOrNull {
            it.ocupacionActual == NivelOcupacion.MUY_LLENO || it.ocupacionActual == NivelOcupacion.LLENO
        } ?: estaciones.firstOrNull()

        val titulo = estacionDestacada?.let { "Estado actual: ${it.nombre}" } ?: "EcoRuta CDMX"
        val mensaje = estacionDestacada?.let {
            "${it.linea} registra nivel ${it.ocupacionActual.etiquetaMapa} (${it.confirmacionesActuales} confirmaciones)."
        } ?: "Las notificaciones de alertas están activas."

        return mostrarNotificacion(ID_NOTIF_PRUEBA, titulo, mensaje)
    }

    companion object {
        const val CANAL_ALERTAS_ID = "ecoruta_alertas"
        const val ID_NOTIF_INCIDENTE = 2001
        const val ID_NOTIF_SATURACION = 2002
        const val ID_NOTIF_RESUMEN = 2003
        const val ID_NOTIF_PRUEBA = 2099
    }
}
