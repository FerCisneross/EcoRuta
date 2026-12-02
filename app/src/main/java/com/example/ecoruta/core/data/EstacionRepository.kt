package com.example.ecoruta.core.data

import android.content.Context
import com.example.ecoruta.core.database.EstacionDao
import com.example.ecoruta.core.database.EstacionEntity
import com.example.ecoruta.core.model.NivelOcupacion
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import org.json.JSONArray
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class EstacionRepository(
    private val context: Context,
    private val estacionDao: EstacionDao,
    private val firestore: FirebaseFirestore
) {
    val estacionesFlow: Flow<List<EstacionEntity>> = estacionDao.observarEstaciones()

    private var escuchaTiempoReal: ListenerRegistration? = null

    fun observarEstacionPorId(id: String): Flow<EstacionEntity?> =
        estacionDao.observarEstacionPorId(id)

    suspend fun actualizarFavorita(id: String, favorita: Boolean) {
        estacionDao.actualizarFavorita(id, favorita)
    }

    suspend fun inicializarCatalogoSiVacio() {
        val catalogo = cargarCatalogoDesdeAssets()
        if (catalogo.isEmpty()) return

        // OnConflictStrategy.IGNORE inserta estaciones nuevas sin sobrescribir
        // estados ya sincronizados ni marcadores de favoritas.
        estacionDao.insertarEstacionesSiNoExisten(catalogo)
        catalogo.forEach { estacion ->
            estacionDao.actualizarPromedioHistoricoSiVacio(
                id = estacion.id,
                promedioHistoricoJson = estacion.promedioHistoricoJson
            )
        }
    }

    private suspend fun cargarCatalogoDesdeAssets(): List<EstacionEntity> =
        withContext(Dispatchers.IO) {
            runCatching {
                val contenidoJson = context.assets
                    .open(ARCHIVO_CATALOGO_ESTACIONES)
                    .bufferedReader(Charsets.UTF_8)
                    .use { it.readText() }

                val arreglo = JSONArray(contenidoJson)
                buildList(arreglo.length()) {
                    for (i in 0 until arreglo.length()) {
                        val obj = arreglo.optJSONObject(i) ?: continue
                        val id = obj.optString("id").trim()
                        val nombre = obj.optString("nombre").trim()
                        val linea = obj.optString("linea").trim()
                        if (id.isEmpty() || nombre.isEmpty()) continue

                        val ocupacion = runCatching {
                            NivelOcupacion.valueOf(obj.optString("ocupacionActual", "NORMAL"))
                        }.getOrDefault(NivelOcupacion.NORMAL)

                        val promedioHistoricoJson =
                            obj.optJSONObject("promedioHistoricoJson")?.toString()
                                ?: obj.optString("promedioHistoricoJson", "{}")
                                    .ifBlank { "{}" }

                        add(
                            EstacionEntity(
                                id = id,
                                nombre = nombre,
                                linea = linea,
                                latitud = obj.optDouble("latitud", 19.3958),
                                longitud = obj.optDouble("longitud", -99.0919),
                                esFavorita = obj.optBoolean("esFavorita", false),
                                ocupacionActual = ocupacion,
                                confirmacionesActuales = obj.optInt("confirmacionesActuales", 0),
                                promedioHistoricoJson = promedioHistoricoJson
                            )
                        )
                    }
                }
            }.getOrDefault(emptyList())
        }

    fun iniciarEscuchaTiempoReal(scope: CoroutineScope) {
        if (escuchaTiempoReal != null) return

        escuchaTiempoReal = firestore.collection(COLECCION_ESTACIONES)
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) return@addSnapshotListener

                val ahora = System.currentTimeMillis()
                val actualizaciones = snapshot.documents.mapNotNull { doc ->
                    val nivelNombre = doc.getString("ocupacionActual") ?: return@mapNotNull null
                    val nivel = runCatching { NivelOcupacion.valueOf(nivelNombre) }.getOrNull()
                        ?: return@mapNotNull null
                    val confirmaciones = (doc.getLong("confirmacionesActuales") ?: 1L).toInt()
                    val ultimaSync = doc.getLong("ultimaSincronizacion") ?: ahora
                    ActualizacionEstacionRemota(
                        id = doc.id,
                        nivel = nivel,
                        confirmaciones = confirmaciones,
                        ultimaSincronizacion = ultimaSync
                    )
                }

                if (actualizaciones.isEmpty()) return@addSnapshotListener
                scope.launch(Dispatchers.IO) {
                    actualizaciones.forEach { item ->
                        estacionDao.actualizarOcupacion(
                            id = item.id,
                            nivel = item.nivel,
                            confirmaciones = item.confirmaciones,
                            timestamp = item.ultimaSincronizacion
                        )
                    }
                }
            }
    }

    suspend fun sincronizarDesdeNube(): Boolean {
        return runCatching {
            val snapshot = suspendCancellableCoroutine { cont ->
                firestore.collection(COLECCION_ESTACIONES)
                    .get()
                    .addOnSuccessListener { result ->
                        if (cont.isActive) cont.resume(result)
                    }
                    .addOnFailureListener { error ->
                        if (cont.isActive) cont.resumeWithException(error)
                    }
            }

            val ahora = System.currentTimeMillis()
            snapshot.documents.forEach { doc ->
                val nivelNombre = doc.getString("ocupacionActual") ?: return@forEach
                val nivel = runCatching { NivelOcupacion.valueOf(nivelNombre) }.getOrNull()
                    ?: return@forEach
                val confirmaciones = (doc.getLong("confirmacionesActuales") ?: 0L).toInt()
                val ultimaSync = doc.getLong("ultimaSincronizacion") ?: ahora

                estacionDao.actualizarOcupacion(
                    id = doc.id,
                    nivel = nivel,
                    confirmaciones = confirmaciones,
                    timestamp = ultimaSync
                )
            }
            true
        }.getOrDefault(false)
    }

    private data class ActualizacionEstacionRemota(
        val id: String,
        val nivel: NivelOcupacion,
        val confirmaciones: Int,
        val ultimaSincronizacion: Long
    )

    companion object {
        private const val COLECCION_ESTACIONES = "estaciones"
        private const val ARCHIVO_CATALOGO_ESTACIONES = "estaciones_cdmx.json"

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
