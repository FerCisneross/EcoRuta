package com.example.ecoruta.core.data

import com.example.ecoruta.core.database.EstacionDao
import com.example.ecoruta.core.database.EstacionEntity
import com.example.ecoruta.core.model.NivelOcupacion
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow

class EstacionRepository(
    private val estacionDao: EstacionDao,
    private val firestore: FirebaseFirestore
) {
    val estacionesFlow: Flow<List<EstacionEntity>> = estacionDao.observarEstaciones()

    fun observarEstacionPorId(id: String): Flow<EstacionEntity?> =
        estacionDao.observarEstacionPorId(id)

    suspend fun actualizarFavorita(id: String, favorita: Boolean) {
        estacionDao.actualizarFavorita(id, favorita)
    }

    suspend fun inicializarCatalogoSiVacio() {
        val total = estacionDao.contarEstaciones()
        if (total == 0) {
            estacionDao.insertarEstaciones(CATALOGO_INICIAL)
        } else if (total < CATALOGO_INICIAL.size) {
            estacionDao.insertarEstacionesSiNoExisten(CATALOGO_INICIAL)
        }
    }

    companion object {
        const val ID_PANTITLAN = "est_pantitlan"
        const val ID_CONSTITUCION_1917 = "est_constitucion_1917"
        const val ID_UPIICSA = "est_upiicsa"
        const val ID_INSURGENTES = "est_insurgentes"

        private val CATALOGO_INICIAL = listOf(
            EstacionEntity(
                id = ID_PANTITLAN,
                nombre = "Pantitlán",
                linea = "Metro Línea 1 / 5 / 9 / A",
                latitud = 19.4152,
                longitud = -99.0722,
                ocupacionActual = NivelOcupacion.MUY_LLENO,
                confirmacionesActuales = 7
            ),
            EstacionEntity(
                id = ID_CONSTITUCION_1917,
                nombre = "Constitución de 1917",
                linea = "Metro Línea 8 / Trolebús Elevado",
                latitud = 19.3458,
                longitud = -99.0638,
                ocupacionActual = NivelOcupacion.NORMAL,
                confirmacionesActuales = 4
            ),
            EstacionEntity(
                id = ID_UPIICSA,
                nombre = "UPIICSA",
                linea = "Metrobús Línea 2",
                latitud = 19.3958,
                longitud = -99.0921,
                ocupacionActual = NivelOcupacion.NORMAL,
                confirmacionesActuales = 5
            ),
            EstacionEntity(
                id = "est_pino_suarez",
                nombre = "Pino Suárez",
                linea = "Metro Línea 1 / 2",
                latitud = 19.4253,
                longitud = -99.1331,
                ocupacionActual = NivelOcupacion.LLENO,
                confirmacionesActuales = 3
            ),
            EstacionEntity(
                id = "est_chapultepec",
                nombre = "Chapultepec",
                linea = "Metro Línea 1",
                latitud = 19.4208,
                longitud = -99.1763,
                ocupacionActual = NivelOcupacion.NORMAL,
                confirmacionesActuales = 2
            ),
            EstacionEntity(
                id = "est_hidalgo",
                nombre = "Hidalgo",
                linea = "Metro Línea 2 / 3",
                latitud = 19.4373,
                longitud = -99.1471,
                ocupacionActual = NivelOcupacion.LLENO,
                confirmacionesActuales = 4
            ),
            EstacionEntity(
                id = "est_bellas_artes",
                nombre = "Bellas Artes",
                linea = "Metro Línea 2 / 8",
                latitud = 19.4362,
                longitud = -99.1419,
                ocupacionActual = NivelOcupacion.NORMAL,
                confirmacionesActuales = 2
            ),
            EstacionEntity(
                id = "est_universidad",
                nombre = "Universidad",
                linea = "Metro Línea 3",
                latitud = 19.3244,
                longitud = -99.1739,
                ocupacionActual = NivelOcupacion.NORMAL,
                confirmacionesActuales = 3
            ),
            EstacionEntity(
                id = "est_indios_verdes",
                nombre = "Indios Verdes",
                linea = "Metro Línea 3 / Metrobús L1",
                latitud = 19.4954,
                longitud = -99.1194,
                ocupacionActual = NivelOcupacion.MUY_LLENO,
                confirmacionesActuales = 6
            ),
            EstacionEntity(
                id = ID_INSURGENTES,
                nombre = "Insurgentes",
                linea = "Metrobús Línea 1",
                latitud = 19.4234,
                longitud = -99.1628,
                ocupacionActual = NivelOcupacion.VACIO,
                confirmacionesActuales = 2
            )
        )
    }
}
