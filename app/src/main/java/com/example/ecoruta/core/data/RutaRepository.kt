package com.example.ecoruta.core.data

import com.example.ecoruta.core.database.RutaDao
import com.example.ecoruta.core.database.RutaHabitualEntity
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow

class RutaRepository(
    private val rutaDao: RutaDao,
    private val firestore: FirebaseFirestore
) {
    val rutasFlow: Flow<List<RutaHabitualEntity>> = rutaDao.observarRutas()

    suspend fun guardarRuta(ruta: RutaHabitualEntity, uidAutenticado: String? = null) {
        rutaDao.guardarRuta(ruta)
        if (!uidAutenticado.isNullOrBlank()) {
            sincronizarRutaRemota(uidAutenticado, ruta)
        }
    }

    suspend fun eliminarRuta(ruta: RutaHabitualEntity, uidAutenticado: String? = null) {
        rutaDao.eliminarRuta(ruta)
        if (!uidAutenticado.isNullOrBlank()) {
            eliminarRutaRemota(uidAutenticado, ruta.id)
        }
    }

    private fun sincronizarRutaRemota(uid: String, ruta: RutaHabitualEntity) {
        runCatching {
            val datos = mapOf(
                "id" to ruta.id,
                "nombre" to ruta.nombre,
                "origenId" to ruta.origenId,
                "destinoId" to ruta.destinoId,
                "mediosTransporte" to ruta.mediosTransporte,
                "diasSemana" to ruta.diasSemana,
                "horaSalida" to ruta.horaSalida,
                "alertasActivas" to ruta.alertasActivas,
                "actualizadoEn" to System.currentTimeMillis()
            )
            firestore.collection("usuarios")
                .document(uid)
                .collection("rutas_habituales")
                .document(ruta.id)
                .set(datos)
        }
    }

    private fun eliminarRutaRemota(uid: String, rutaId: String) {
        runCatching {
            firestore.collection("usuarios")
                .document(uid)
                .collection("rutas_habituales")
                .document(rutaId)
                .delete()
        }
    }
}
