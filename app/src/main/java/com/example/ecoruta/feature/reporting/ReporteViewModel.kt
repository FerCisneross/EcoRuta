package com.example.ecoruta.feature.reporting

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ecoruta.core.data.EstacionRepository
import com.example.ecoruta.core.data.ReporteRepository
import com.example.ecoruta.core.data.RutaRepository
import com.example.ecoruta.core.database.EstacionEntity
import com.example.ecoruta.core.database.ReporteEntity
import com.example.ecoruta.core.di.AppContainer
import com.example.ecoruta.core.location.LocationHelper
import com.example.ecoruta.core.location.UbicacionUsuario
import com.example.ecoruta.core.media.FotoReporteHelper
import com.example.ecoruta.core.model.NivelOcupacion
import com.example.ecoruta.core.model.TipoIncidente
import com.example.ecoruta.feature.auth.SessionState
import kotlinx.coroutines.flow.Flow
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

sealed interface EstadoVerificacionGps {
    data object Cargando : EstadoVerificacionGps
    data object SinPermiso : EstadoVerificacionGps
    data object UbicacionNoDisponible : EstadoVerificacionGps
    data class Calculado(
        val distanciaMetros: Float,
        val verificadoEnEstacion: Boolean
    ) : EstadoVerificacionGps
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
    private val rutaRepo: RutaRepository,
    private val locationHelper: LocationHelper,
    private val fotoHelper: FotoReporteHelper
) : ViewModel() {

    val estaciones: StateFlow<List<EstacionEntity>> = estacionRepo.estacionesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _estacionSeleccionadaId = MutableStateFlow<String?>(null)
    val estacionSeleccionadaId: StateFlow<String?> = _estacionSeleccionadaId.asStateFlow()

    private val _ubicacionUsuario = MutableStateFlow<UbicacionUsuario?>(null)
    private val _buscandoUbicacion = MutableStateFlow(false)
    private val _permisoUbicacionDenegado = MutableStateFlow(false)

    val estadoGps: StateFlow<EstadoVerificacionGps> = combine(
        estaciones,
        _estacionSeleccionadaId,
        _ubicacionUsuario,
        _buscandoUbicacion,
        _permisoUbicacionDenegado
    ) { listaEstaciones, seleccionadaId, ubicacion, buscando, permisoDenegado ->
        when {
            buscando -> EstadoVerificacionGps.Cargando
            !locationHelper.tienePermisoUbicacion() || permisoDenegado ->
                EstadoVerificacionGps.SinPermiso
            ubicacion == null -> EstadoVerificacionGps.UbicacionNoDisponible
            else -> {
                val estacion = listaEstaciones.find { it.id == seleccionadaId }
                    ?: listaEstaciones.firstOrNull()
                if (estacion == null) {
                    EstadoVerificacionGps.UbicacionNoDisponible
                } else {
                    val distancia = LocationHelper.calcularDistanciaMetros(
                        latOrigen = ubicacion.latitud,
                        lonOrigen = ubicacion.longitud,
                        latDestino = estacion.latitud,
                        lonDestino = estacion.longitud
                    )
                    EstadoVerificacionGps.Calculado(
                        distanciaMetros = distancia,
                        verificadoEnEstacion = distancia <= LocationHelper.RADIO_VERIFICACION_METROS
                    )
                }
            }
        }
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        EstadoVerificacionGps.Cargando
    )

    private val _reporteRecienEnviado = MutableStateFlow<ReporteEntity?>(null)
    val reporteRecienEnviado: StateFlow<ReporteEntity?> = _reporteRecienEnviado.asStateFlow()

    private val _incidentesSeleccionados = MutableStateFlow<Set<TipoIncidente>>(emptySet())
    val incidentesSeleccionados: StateFlow<Set<TipoIncidente>> =
        _incidentesSeleccionados.asStateFlow()

    private val _detallesGuardados = MutableStateFlow(false)
    val detallesGuardados: StateFlow<Boolean> = _detallesGuardados.asStateFlow()

    private val _fotoPreviewUri = MutableStateFlow<String?>(null)
    val fotoPreviewUri: StateFlow<String?> = _fotoPreviewUri.asStateFlow()

    private val _subiendoFoto = MutableStateFlow(false)
    val subiendoFoto: StateFlow<Boolean> = _subiendoFoto.asStateFlow()

    private val _progresoSubidaFoto = MutableStateFlow(0f)
    val progresoSubidaFoto: StateFlow<Float> = _progresoSubidaFoto.asStateFlow()

    private val _mensajeFoto = MutableStateFlow<String?>(null)
    val mensajeFoto: StateFlow<String?> = _mensajeFoto.asStateFlow()

    private val _filtroAlertas = MutableStateFlow(FiltroAlertas.TODO_EL_SISTEMA)
    val filtroAlertas: StateFlow<FiltroAlertas> = _filtroAlertas.asStateFlow()

    private val _votosEmitidos = MutableStateFlow<Map<String, Boolean>>(emptyMap())

    val reportesPendientesCount: StateFlow<Int> = reporteRepo.conteoPendientesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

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

    fun observarReportesEstacion(estacionId: String): Flow<List<ReporteEntity>> =
        reporteRepo.observarReportesVigentes(estacionId)

    fun tienePermisoUbicacion(): Boolean = locationHelper.tienePermisoUbicacion()

    fun crearUriTemporalCamara(): Uri = fotoHelper.crearUriTemporalCamara()

    fun registrarResultadoPermisoUbicacion(concedido: Boolean) {
        _permisoUbicacionDenegado.value = !concedido
        if (concedido) {
            actualizarUbicacionGps()
        }
    }

    fun actualizarUbicacionGps() {
        if (!locationHelper.tienePermisoUbicacion()) {
            _permisoUbicacionDenegado.value = true
            return
        }
        viewModelScope.launch {
            _permisoUbicacionDenegado.value = false
            _buscandoUbicacion.value = true
            _ubicacionUsuario.value = locationHelper.obtenerUbicacionActual()
            _buscandoUbicacion.value = false
        }
    }

    fun prepararEstacionInicial(estacionId: String?) {
        if (!estacionId.isNullOrBlank()) {
            _estacionSeleccionadaId.value = estacionId
        } else if (_estacionSeleccionadaId.value == null) {
            _estacionSeleccionadaId.value = estaciones.value.firstOrNull()?.id
        }
        limpiarEstadoEnriquecimiento()
        _reporteRecienEnviado.value = null
        _incidentesSeleccionados.value = emptySet()
        _detallesGuardados.value = false
    }

    fun seleccionarEstacion(estacionId: String) {
        _estacionSeleccionadaId.value = estacionId
    }

    fun enviarReporteRapido(
        nivel: NivelOcupacion,
        session: SessionState
    ) {
        val estacionId = _estacionSeleccionadaId.value ?: estaciones.value.firstOrNull()?.id ?: return
        val verificadoPorGps =
            (estadoGps.value as? EstadoVerificacionGps.Calculado)?.verificadoEnEstacion == true
        val autorUid = (session as? SessionState.Autenticado)?.usuario?.uid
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
                autorUid = autorUid,
                verificadoPorGps = verificadoPorGps
                autorUid = session.usuario.uid
            )
            _reporteRecienEnviado.value = reporte
            _incidentesSeleccionados.value = emptySet()
            _detallesGuardados.value = false
            _fotoPreviewUri.value = null
            _subiendoFoto.value = false
            _progresoSubidaFoto.value = 0f
            _mensajeFoto.value = null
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

    fun adjuntarFotoReporte(origenUri: Uri) {
        val reporte = _reporteRecienEnviado.value ?: return
        val incidentes = _incidentesSeleccionados.value.toList()

        viewModelScope.launch {
            _subiendoFoto.value = true
            _progresoSubidaFoto.value = 0f
            _mensajeFoto.value = "Comprimiendo imagen..."

            val resultadoCompresion = fotoHelper.comprimirImagenEnCache(
                origenUri = origenUri,
                reporteId = reporte.id
            )

            resultadoCompresion.onFailure { error ->
                _subiendoFoto.value = false
                _mensajeFoto.value = error.message ?: "No se pudo procesar la foto seleccionada."
                return@launch
            }

            val uriComprimida = resultadoCompresion.getOrThrow()
            _fotoPreviewUri.value = uriComprimida.toString()
            _mensajeFoto.value = "Subiendo foto..."

            val resultado = reporteRepo.enriquecerReporte(
                reporteId = reporte.id,
                incidentes = incidentes,
                fotoComprimidaUri = uriComprimida,
                onProgresoSubida = { progreso ->
                    _progresoSubidaFoto.value = progreso
                }
            )

            _reporteRecienEnviado.value = resultado.reporteActualizado ?: reporte.copy(
                incidentes = incidentes.joinToString(", ") { it.etiqueta },
                fotoLocalUri = uriComprimida.toString(),
                fotoRemotaUrl = resultado.fotoRemotaUrl
            )
            _subiendoFoto.value = false
            _mensajeFoto.value = resultado.mensajeEstado
            if (incidentes.isNotEmpty()) {
                _detallesGuardados.value = true
            }
        }
    }

    fun guardarIncidentesOpcionales() {
        val reporte = _reporteRecienEnviado.value ?: return
        val incidentes = _incidentesSeleccionados.value.toList()
        viewModelScope.launch {
            val resultado = reporteRepo.enriquecerReporte(
                reporteId = reporte.id,
                incidentes = incidentes,
                fotoComprimidaUri = null
            )
            _reporteRecienEnviado.value = resultado.reporteActualizado ?: reporte.copy(
            reporteRepo.actualizarIncidentesReporte(reporte.id, incidentes)
            _reporteRecienEnviado.value = reporte.copy(
                incidentes = incidentes.joinToString(", ") { it.etiqueta }
            )
            _detallesGuardados.value = true
        }
    }

    fun limpiarReporteRecienEnviado() {
        limpiarEstadoEnriquecimiento()
    }

    private fun limpiarEstadoEnriquecimiento() {
        _reporteRecienEnviado.value = null
        _incidentesSeleccionados.value = emptySet()
        _detallesGuardados.value = false
        _fotoPreviewUri.value = null
        _subiendoFoto.value = false
        _progresoSubidaFoto.value = 0f
        _mensajeFoto.value = null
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
        session: SessionState
    ) {
        if (reporteId in _votosEmitidos.value) return
        val votanteUid = (session as? SessionState.Autenticado)?.usuario?.uid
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
                votanteUid = votanteUid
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
                        rutaRepo = appContainer.rutaRepository,
                        locationHelper = appContainer.locationHelper,
                        fotoHelper = appContainer.fotoReporteHelper
                        rutaRepo = appContainer.rutaRepository
                    ) as T
                }
            }
    }
}
