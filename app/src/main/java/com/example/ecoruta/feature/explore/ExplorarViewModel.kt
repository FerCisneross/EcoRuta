package com.example.ecoruta.feature.explore

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ecoruta.core.data.EstacionRepository
import com.example.ecoruta.core.database.EstacionEntity
import com.example.ecoruta.core.di.AppContainer
import com.example.ecoruta.core.location.LocationHelper
import com.example.ecoruta.core.location.UbicacionUsuario
import com.example.ecoruta.core.model.NivelOcupacion
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AlternativaSalida(
    val id: String,
    val titulo: String,
    val origen: String,
    val destino: String,
    val lineaPrincipal: String,
    val tiempoEstimadoMin: Int,
    val transbordos: Int,
    val ocupacionActual: NivelOcupacion,
    val detalleTramo: String,
    val esRecomendada: Boolean
)

class ExplorarViewModel(
    private val estacionRepo: EstacionRepository,
    private val locationHelper: LocationHelper
    private val estacionRepo: EstacionRepository
) : ViewModel() {

    private val _busqueda = MutableStateFlow("")
    val busqueda: StateFlow<String> = _busqueda.asStateFlow()

    private val _ubicacionUsuario = MutableStateFlow<UbicacionUsuario?>(null)
    val ubicacionUsuario: StateFlow<UbicacionUsuario?> = _ubicacionUsuario.asStateFlow()

    private val _cargandoUbicacion = MutableStateFlow(false)
    val cargandoUbicacion: StateFlow<Boolean> = _cargandoUbicacion.asStateFlow()

    val estaciones: StateFlow<List<EstacionEntity>> = estacionRepo.estacionesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val estacionesFiltradas: StateFlow<List<EstacionEntity>> = combine(
        estaciones,
        _busqueda
    ) { lista, query ->
        val termino = query.trim()
        if (termino.isEmpty()) {
            lista
        } else {
            lista.filter { estacion ->
                estacion.nombre.contains(termino, ignoreCase = true) ||
                    estacion.linea.contains(termino, ignoreCase = true)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val estacionesFavoritas: StateFlow<List<EstacionEntity>> = estacionesFiltradas
        .map { lista -> lista.filter { it.esFavorita } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val alternativasSalida: StateFlow<List<AlternativaSalida>> = estaciones
        .map { lista -> construirAlternativasHaciaUpiicsa(lista) }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            construirAlternativasHaciaUpiicsa(emptyList())
        )

    fun tienePermisoUbicacion(): Boolean = locationHelper.tienePermisoUbicacion()

    fun actualizarUbicacionUsuario() {
        if (!locationHelper.tienePermisoUbicacion()) return
        viewModelScope.launch {
            _cargandoUbicacion.value = true
            val ubicacion = locationHelper.obtenerUbicacionActual()
            if (ubicacion != null) {
                _ubicacionUsuario.value = ubicacion
            }
            _cargandoUbicacion.value = false
        }
    }

    fun actualizarBusqueda(texto: String) {
        _busqueda.value = texto
    }

    fun observarEstacion(estacionId: String): Flow<EstacionEntity?> =
        estacionRepo.observarEstacionPorId(estacionId)

    fun alternarFavorita(estacion: EstacionEntity) {
        viewModelScope.launch {
            estacionRepo.actualizarFavorita(estacion.id, !estacion.esFavorita)
        }
    }

    private fun construirAlternativasHaciaUpiicsa(
        estacionesActuales: List<EstacionEntity>
    ): List<AlternativaSalida> {
        val porId = estacionesActuales.associateBy { it.id }

        val ocupacionPantitlan =
            porId[EstacionRepository.ID_PANTITLAN]?.ocupacionActual ?: NivelOcupacion.MUY_LLENO
        val ocupacionConstitucion =
            porId[EstacionRepository.ID_CONSTITUCION_1917]?.ocupacionActual ?: NivelOcupacion.NORMAL
        val ocupacionInsurgentes =
            porId[EstacionRepository.ID_INSURGENTES]?.ocupacionActual ?: NivelOcupacion.VACIO

        val candidatas = listOf(
            AlternativaSalida(
                id = "alt_pantitlan_upiicsa",
                titulo = "Desde Pantitlán hacia UPIICSA",
                origen = "Pantitlán",
                destino = "UPIICSA",
                lineaPrincipal = "Metro Línea 9 + Metrobús Línea 2",
                tiempoEstimadoMin = 28,
                transbordos = 1,
                ocupacionActual = ocupacionPantitlan,
                detalleTramo = "Aborda Línea 9 rumbo a Velódromo y conecta con Metrobús Línea 2 hasta UPIICSA.",
                esRecomendada = false
            ),
            AlternativaSalida(
                id = "alt_constitucion_upiicsa",
                titulo = "Desde Constitución de 1917 hacia UPIICSA",
                origen = "Constitución de 1917",
                destino = "UPIICSA",
                lineaPrincipal = "Metro Línea 8 + Metrobús Línea 2",
                tiempoEstimadoMin = 32,
                transbordos = 1,
                ocupacionActual = ocupacionConstitucion,
                detalleTramo = "Toma Línea 8 hacia Coyuya y transborda a Metrobús Línea 2 dirección Tepalcates.",
                esRecomendada = false
            ),
            AlternativaSalida(
                id = "alt_insurgentes_upiicsa",
                titulo = "Desde Insurgentes hacia UPIICSA",
                origen = "Insurgentes",
                destino = "UPIICSA",
                lineaPrincipal = "Metrobús Línea 1 + Metrobús Línea 2",
                tiempoEstimadoMin = 38,
                transbordos = 1,
                ocupacionActual = ocupacionInsurgentes,
                detalleTramo = "Viaja por Metrobús Línea 1 hasta Nuevo León y conecta con Línea 2 hacia UPIICSA.",
                esRecomendada = false
            )
        )

        val mejorId = candidatas.minByOrNull { alt ->
            alt.tiempoEstimadoMin + (alt.ocupacionActual.valor * 6) + (alt.transbordos * 4)
        }?.id

        return candidatas
            .map { alt -> alt.copy(esRecomendada = alt.id == mejorId) }
            .sortedByDescending { it.esRecomendada }
    }

    companion object {
        fun provideFactory(appContainer: AppContainer): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ExplorarViewModel(
                        estacionRepo = appContainer.estacionRepository,
                        locationHelper = appContainer.locationHelper
                    ) as T
                    return ExplorarViewModel(appContainer.estacionRepository) as T
                }
            }
    }
}
