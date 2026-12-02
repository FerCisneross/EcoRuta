package com.example.ecoruta

import android.app.Application
import com.example.ecoruta.core.di.AppContainer
import com.example.ecoruta.core.notifications.AlertasRutasWorker
import com.example.ecoruta.feature.offline.SyncReportesWorker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.osmdroid.config.Configuration
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class EcoRutaApplication : Application() {

    lateinit var container: AppContainer
        private set

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        configurarOsmdroid()
        container = AppContainer(this)
        container.notificationHelper.crearCanalSiNecesario()
        SyncReportesWorker.programarSincronizacionPeriodica(this)
        applicationScope.launch {
            container.estacionRepository.inicializarCatalogoSiVacio()
            container.reporteRepository.inicializarAlertasInicialesSiVacio()
            container.estacionRepository.iniciarEscuchaTiempoReal(applicationScope)
            container.reporteRepository.iniciarEscuchaTiempoReal(applicationScope)
            val ajustes = container.userPreferencesRepository.ajustesFlow.first()
            AlertasRutasWorker.actualizarProgramacion(this@EcoRutaApplication, ajustes)
        }
    }

    private fun configurarOsmdroid() {
        val osmdroidConfig = Configuration.getInstance()
        osmdroidConfig.load(
            applicationContext,
            getSharedPreferences("osmdroid_prefs", MODE_PRIVATE)
        )
        osmdroidConfig.userAgentValue =
            "EcoRutaCDMX/1.0 (Android; contacto: ecoruta.app@gmail.com)"
        val basePath = File(cacheDir, "osmdroid").apply { mkdirs() }
        val tileCache = File(basePath, "tiles").apply { mkdirs() }
        osmdroidConfig.osmdroidBasePath = basePath
        osmdroidConfig.osmdroidTileCache = tileCache
    }
        container = AppContainer(this)
        applicationScope.launch {
            container.estacionRepository.inicializarCatalogoSiVacio()
            container.reporteRepository.inicializarAlertasInicialesSiVacio()
        }
    }
}
