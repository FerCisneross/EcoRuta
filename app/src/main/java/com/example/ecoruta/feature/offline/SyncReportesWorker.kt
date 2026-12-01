package com.example.ecoruta.feature.offline

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.ecoruta.EcoRutaApplication
import java.util.concurrent.TimeUnit

class SyncReportesWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as? EcoRutaApplication ?: return Result.failure()
        val container = app.container

        val pendientesSincronizados = container.reporteRepository.sincronizarPendientes()
        val estacionesSincronizadas = container.estacionRepository.sincronizarDesdeNube()

        return if (pendientesSincronizados && estacionesSincronizadas) {
            Result.success()
        } else if (runAttemptCount < MAX_REINTENTOS) {
            Result.retry()
        } else {
            Result.failure()
        }
    }

    companion object {
        private const val NOMBRE_TRABAJO_UNICO = "ecoruta_sync_reportes_pendientes"
        private const val NOMBRE_TRABAJO_PERIODICO = "ecoruta_sync_periodico_15m"
        private const val INTERVALO_PERIODICO_MIN = 15L
        private const val MAX_REINTENTOS = 3

        private fun construirRestriccionesRed(): Constraints =
            Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

        fun programarSincronizacionPendientes(context: Context) {
            val request = OneTimeWorkRequestBuilder<SyncReportesWorker>()
                .setConstraints(construirRestriccionesRed())
                .build()

            WorkManager.getInstance(context.applicationContext)
                .enqueueUniqueWork(
                    NOMBRE_TRABAJO_UNICO,
                    ExistingWorkPolicy.KEEP,
                    request
                )
        }

        fun programarSincronizacionPeriodica(context: Context) {
            val request = PeriodicWorkRequestBuilder<SyncReportesWorker>(
                INTERVALO_PERIODICO_MIN,
                TimeUnit.MINUTES
            )
                .setConstraints(construirRestriccionesRed())
                .build()

            WorkManager.getInstance(context.applicationContext)
                .enqueueUniquePeriodicWork(
                    NOMBRE_TRABAJO_PERIODICO,
                    ExistingPeriodicWorkPolicy.KEEP,
                    request
                )
        }
    }
}
