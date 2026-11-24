package com.example.ecoruta.feature.reporting

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ecoruta.core.data.EstacionRepository
import com.example.ecoruta.core.data.ReporteRepository
import com.example.ecoruta.core.data.RutaRepository
import com.example.ecoruta.core.database.EstacionEntity
import com.example.ecoruta.core.database.ReporteEntity
import com.example.ecoruta.core.di.AppContainer
import com.example.ecoruta.core.model.NivelOcupacion
import com.example.ecoruta.core.model.TipoIncidente
import com.example.ecoruta.feature.auth.SessionState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class FiltroAlertas {
    EN_MI_RUTA,
    TODO_EL_SISTEMA
}

data class AlertaUiItem(
    val reporte: ReporteEntity,
    val estacionNombre: String,
    val estacionLinea: String,
    val enMiRuta: Boolean,
    val votoUsuarioSi: Boolean?
)

class ReporteViewModel(
    private val reporteRepo: ReporteRepository,
    private val estacionRepo: EstacionRepository,
    private val rutaRepo: RutaRepository
) : ViewModel() {

    val estaciones: StateFlow<List<EstacionEntity>> = estacionRepo.estacionesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _estacionSeleccionadaId = MutableStateFlow<String?>(null)
    val estacionSeleccionadaId: StateFlow<String?> = _estacionSeleccionadaId.asStateFlow()

    private val _reporteRecienEnviado = MutableStateFlow<ReporteEntity?>(null)
    val reporteRecienEnviado: StateFlow<ReporteEntity?> = _reporteRecienEnviado.asStateFlow()

    private val _incidentesSeleccionados = MutableStateFlow<Set<TipoIncidente>>(emptySet())
    val incidentesSeleccionados: StateFlow<Set<TipoIncidente>> =
        _incidentesSeleccionados.asStateFlow()

    private val _detallesGuardados = MutableStateFlow(false)
    val detallesGuardados: StateFlow<Boolean> = _detallesGuardados.asStateFlow()

    private val _filtroAlertas = MutableStateFlow(FiltroAlertas.TODO_EL_SISTEMA)
    val filtroAlertas: StateFlow<FiltroAlertas> = _filtroAlertas.asStateFlow()

    private val _votosEmitidos = MutableStateFlow<Map<String, Boolean>>(emptyMap())

    val tieneRutasGuardadas: StateFlow<Boolean> = rutaRepo.rutasFlow
        .map { it.isNotEmpty() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val alertasFiltradas: StateFlow<List<AlertaUiItem>> = combine(
        reporteRepo.observarTodosReportesVigentes(),
        estacionRepo.estacionesFlow,
        rutaRepo.rutasFlow,
        _filtroAlertas,
        _votosEmitidos
    ) { reportes, listaEstaciones, rutas, filtro, votos ->
        val estacionesPorId = listaEstaciones.associateBy { it.id }
        val estacionesEnMiRuta = rutas
            .flatMap { listOf(it.origenId, it.destinoId) }
            .toSet()

        val items = reportes.map { reporte ->
            val estacion = estacionesPorId[reporte.estacionId]
            AlertaUiItem(
                reporte = reporte,
                estacionNombre = estacion?.nombre ?: reporte.estacionId,
                estacionLinea = estacion?.linea ?: "Red de transporte",
                enMiRuta = reporte.estacionId in estacionesEnMiRuta,
                votoUsuarioSi = votos[reporte.id]
            )
        }

        when (filtro) {
            FiltroAlertas.EN_MI_RUTA -> items.filter { it.enMiRuta }
            FiltroAlertas.TODO_EL_SISTEMA -> items
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun prepararEstacionInicial(estacionId: String?) {
        if (!estacionId.isNullOrBlank()) {
            _estacionSeleccionadaId.value = estacionId
        } else if (_estacionSeleccionadaId.value == null) {
            _estacionSeleccionadaId.value = estaciones.value.firstOrNull()?.id
        }
        _reporteRecienEnviado.value = null
        _incidentesSeleccionados.value = emptySet()
        _detallesGuardados.value = false
    }

    fun seleccionarEstacion(estacionId: String) {
        _estacionSeleccionadaId.value = estacionId
    }

    fun enviarReporteRapido(
        nivel: NivelOcupacion,
        session: SessionState,
        onRequiereLogin: () -> Unit
    ) {
        if (session !is SessionState.Autenticado) {
            onRequiereLogin()
            return
        }

        val estacionId = _estacionSeleccionadaId.value ?: estaciones.value.firstOrNull()?.id ?: return

        viewModelScope.launch {
            val reporte = reporteRepo.enviarReporteRapido(
                estacionId = estacionId,
                nivel = nivel,
                autorUid = session.usuario.uid
            )
            _reporteRecienEnviado.value = reporte
            _incidentesSeleccionados.value = emptySet()
            _detallesGuardados.value = false
        }
    }

    fun alternarIncidente(incidente: TipoIncidente) {
        val actual = _incidentesSeleccionados.value
        _incidentesSeleccionados.value = if (incidente in actual) {
            actual - incidente
        } else {
            actual + incidente
        }
        _detallesGuardados.value = false
    }

    fun guardarIncidentesOpcionales() {
        val reporte = _reporteRecienEnviado.value ?: return
        val incidentes = _incidentesSeleccionados.value.toList()
        viewModelScope.launch {
            reporteRepo.actualizarIncidentesReporte(reporte.id, incidentes)
            _reporteRecienEnviado.value = reporte.copy(
                incidentes = incidentes.joinToString(", ") { it.etiqueta }
            )
            _detallesGuardados.value = true
        }
    }

    fun limpiarReporteRecienEnviado() {
        _reporteRecienEnviado.value = null
        _incidentesSeleccionados.value = emptySet()
        _detallesGuardados.value = false
    }

    fun cambiarFiltroAlertas(filtro: FiltroAlertas) {
        _filtroAlertas.value = filtro
    }

    fun votarAlerta(
        reporteId: String,
        esConfirmacionSi: Boolean,
        session: SessionState,
        onRequiereLogin: () -> Unit
    ) {
        if (session !is SessionState.Autenticado) {
            onRequiereLogin()
            return
        }
        if (reporteId in _votosEmitidos.value) return

        viewModelScope.launch {
            reporteRepo.votarReporte(
                reporteId = reporteId,
                esConfirmacionSi = esConfirmacionSi,
                votanteUid = session.usuario.uid
            )
            _votosEmitidos.value = _votosEmitidos.value + (reporteId to esConfirmacionSi)
        }
    }

    companion object {
        fun provideFactory(appContainer: AppContainer): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ReporteViewModel(
                        reporteRepo = appContainer.reporteRepository,
                        estacionRepo = appContainer.estacionRepository,
                        rutaRepo = appContainer.rutaRepository
                    ) as T
                }
            }
    }
}
