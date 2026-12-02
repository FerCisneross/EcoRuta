package com.example.ecoruta.feature.routes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ecoruta.core.ai.RecomendacionSalidaIa
import com.example.ecoruta.core.ai.ResumenRutaAiHelper
import com.example.ecoruta.core.data.EstacionRepository
import com.example.ecoruta.core.data.ReporteRepository
import com.example.ecoruta.core.data.EstacionRepository
import com.example.ecoruta.core.data.RutaRepository
import com.example.ecoruta.core.database.EstacionEntity
import com.example.ecoruta.core.database.RutaHabitualEntity
import com.example.ecoruta.core.di.AppContainer
import com.example.ecoruta.core.network.NetworkMonitor
import com.example.ecoruta.feature.auth.SessionState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import com.example.ecoruta.feature.auth.SessionState
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class RutaConEstaciones(
    val ruta: RutaHabitualEntity,
    val origen: EstacionEntity?,
    val destino: EstacionEntity?
)

class RutasViewModel(
    private val rutaRepo: RutaRepository,
    private val estacionRepo: EstacionRepository,
    private val reporteRepo: ReporteRepository,
    private val resumenAiHelper: ResumenRutaAiHelper,
    private val networkMonitor: NetworkMonitor
    private val estacionRepo: EstacionRepository
) : ViewModel() {

    val estaciones: StateFlow<List<EstacionEntity>> = estacionRepo.estacionesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val rutasConEstado: StateFlow<List<RutaConEstaciones>> = combine(
        rutaRepo.rutasFlow,
        estacionRepo.estacionesFlow
    ) { rutas, listaEstaciones ->
        val estacionesPorId = listaEstaciones.associateBy { it.id }
        rutas.map { ruta ->
            RutaConEstaciones(
                ruta = ruta,
                origen = estacionesPorId[ruta.origenId],
                destino = estacionesPorId[ruta.destinoId]
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _recomendacionIa = MutableStateFlow<RecomendacionSalidaIa?>(null)
    val recomendacionIa: StateFlow<RecomendacionSalidaIa?> = _recomendacionIa.asStateFlow()

    private val _cargandoRecomendacion = MutableStateFlow(false)
    val cargandoRecomendacion: StateFlow<Boolean> = _cargandoRecomendacion.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                rutaRepo.rutasFlow,
                estacionRepo.estacionesFlow,
                reporteRepo.observarTodosReportesVigentes()
            ) { rutas, listaEstaciones, reportes ->
                Triple(rutas, listaEstaciones, reportes)
            }.collectLatest { (rutas, listaEstaciones, reportes) ->
                if (listaEstaciones.isEmpty()) return@collectLatest
                _cargandoRecomendacion.value = true
                _recomendacionIa.value = resumenAiHelper.generarRecomendacion(
                    rutas = rutas,
                    estaciones = listaEstaciones,
                    reportesVigentes = reportes,
                    estaConectado = networkMonitor.estaConectado.value
                )
                _cargandoRecomendacion.value = false
            }
        }
    }

    fun actualizarRecomendacion() {
        viewModelScope.launch {
            _cargandoRecomendacion.value = true
            val rutas = rutaRepo.rutasFlow.first()
            val listaEstaciones = estacionRepo.estacionesFlow.first()
            val reportes = reporteRepo.observarTodosReportesVigentes().first()
            _recomendacionIa.value = resumenAiHelper.generarRecomendacion(
                rutas = rutas,
                estaciones = listaEstaciones,
                reportesVigentes = reportes,
                estaConectado = networkMonitor.estaConectado.value
            )
            _cargandoRecomendacion.value = false
        }
    }

    fun guardarRuta(
        nombre: String,
        origenId: String,
        destinoId: String,
        mediosTransporte: List<String>,
        diasSemana: List<String>,
        horaSalida: String,
        alertasActivas: Boolean,
        session: SessionState,
        onGuardada: () -> Unit
    ) {
        viewModelScope.launch {
            val uid = (session as? SessionState.Autenticado)?.usuario?.uid
            val nuevaRuta = RutaHabitualEntity(
                nombre = nombre.trim(),
                origenId = origenId,
                destinoId = destinoId,
                mediosTransporte = mediosTransporte.joinToString(", "),
                diasSemana = diasSemana.joinToString(", "),
                horaSalida = horaSalida,
                alertasActivas = alertasActivas
            )
            rutaRepo.guardarRuta(nuevaRuta, uid)
            onGuardada()
        }
    }

    fun eliminarRuta(ruta: RutaHabitualEntity, session: SessionState) {
        viewModelScope.launch {
            val uid = (session as? SessionState.Autenticado)?.usuario?.uid
            rutaRepo.eliminarRuta(ruta, uid)
        }
    }

    companion object {
        fun provideFactory(appContainer: AppContainer): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return RutasViewModel(
                        rutaRepo = appContainer.rutaRepository,
                        estacionRepo = appContainer.estacionRepository,
                        reporteRepo = appContainer.reporteRepository,
                        resumenAiHelper = appContainer.resumenRutaAiHelper,
                        networkMonitor = appContainer.networkMonitor
                        estacionRepo = appContainer.estacionRepository
                    ) as T
                }
            }
    }
}
