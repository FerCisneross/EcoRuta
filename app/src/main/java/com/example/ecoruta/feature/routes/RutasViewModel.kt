package com.example.ecoruta.feature.routes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ecoruta.core.data.EstacionRepository
import com.example.ecoruta.core.data.RutaRepository
import com.example.ecoruta.core.database.EstacionEntity
import com.example.ecoruta.core.database.RutaHabitualEntity
import com.example.ecoruta.core.di.AppContainer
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
                        estacionRepo = appContainer.estacionRepository
                    ) as T
                }
            }
    }
}
