package com.example.ecoruta.core.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

data class UbicacionUsuario(
    val latitud: Double,
    val longitud: Double,
    val precisionMetros: Float? = null
)

class LocationHelper(context: Context) {

    private val appContext = context.applicationContext
    private val fusedLocationClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(appContext)

    fun tienePermisoUbicacion(): Boolean {
        val fineGranted = ContextCompat.checkSelfPermission(
            appContext,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarseGranted = ContextCompat.checkSelfPermission(
            appContext,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return fineGranted || coarseGranted
    }

    @SuppressLint("MissingPermission")
    suspend fun obtenerUbicacionActual(): UbicacionUsuario? {
        if (!tienePermisoUbicacion()) return null

        val actual = obtenerUbicacionFresca()
        if (actual != null) return actual

        return obtenerUltimaUbicacionConocida()
    }

    @SuppressLint("MissingPermission")
    private suspend fun obtenerUbicacionFresca(): UbicacionUsuario? =
        suspendCancellableCoroutine { cont ->
            val tokenSource = CancellationTokenSource()
            cont.invokeOnCancellation { tokenSource.cancel() }

            fusedLocationClient
                .getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, tokenSource.token)
                .addOnSuccessListener { location ->
                    if (cont.isActive) {
                        cont.resume(location?.toUbicacionUsuario())
                    }
                }
                .addOnFailureListener {
                    if (cont.isActive) {
                        cont.resume(null)
                    }
                }
                .addOnCanceledListener {
                    if (cont.isActive) {
                        cont.resume(null)
                    }
                }
        }

    @SuppressLint("MissingPermission")
    private suspend fun obtenerUltimaUbicacionConocida(): UbicacionUsuario? =
        suspendCancellableCoroutine { cont ->
            fusedLocationClient.lastLocation
                .addOnSuccessListener { location ->
                    if (cont.isActive) {
                        cont.resume(location?.toUbicacionUsuario())
                    }
                }
                .addOnFailureListener {
                    if (cont.isActive) {
                        cont.resume(null)
                    }
                }
        }

    private fun Location.toUbicacionUsuario(): UbicacionUsuario = UbicacionUsuario(
        latitud = latitude,
        longitud = longitude,
        precisionMetros = if (hasAccuracy()) accuracy else null
    )

    companion object {
        const val RADIO_VERIFICACION_METROS = 150f

        val PERMISOS_UBICACION = arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )

        fun calcularDistanciaMetros(
            latOrigen: Double,
            lonOrigen: Double,
            latDestino: Double,
            lonDestino: Double
        ): Float {
            val resultado = FloatArray(1)
            Location.distanceBetween(latOrigen, lonOrigen, latDestino, lonDestino, resultado)
            return resultado[0]
        }
    }
}
