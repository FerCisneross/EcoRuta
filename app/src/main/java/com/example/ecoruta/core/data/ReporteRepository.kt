package com.example.ecoruta.core.data

import com.example.ecoruta.core.database.EstacionDao
import com.example.ecoruta.core.database.ReporteDao
import com.example.ecoruta.core.database.ReporteEntity
import com.example.ecoruta.core.datastore.UserPreferencesRepository
import com.example.ecoruta.core.model.EstadoSync
import com.example.ecoruta.core.model.FuenteReporte
import com.example.ecoruta.core.model.NivelOcupacion
import com.example.ecoruta.core.model.TipoIncidente
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.flow.Flow
import java.security.MessageDigest

class ReporteRepository(
    private val reporteDao: ReporteDao,
    private val estacionDao: EstacionDao,
    private val prefsRepo: UserPreferencesRepository,
    private val firestore: FirebaseFirestore,
    private val storage: FirebaseStorage
) {
    fun observarTodosReportesVigentes(): Flow<List<ReporteEntity>> =
        reporteDao.observarTodosReportesVigentes()

    fun observarReportesVigentes(estacionId: String): Flow<List<ReporteEntity>> =
        reporteDao.observarReportesVigentes(estacionId)

    suspend fun obtenerReportesPendientes(): List<ReporteEntity> =
        reporteDao.obtenerReportesPendientes()

    suspend fun inicializarAlertasInicialesSiVacio() {
        val ahora = System.currentTimeMillis()
        if (reporteDao.contarReportesVigentes(ahora) > 0) return

        val expira = ahora + DURACION_REPORTE_MS
        val iniciales = listOf(
            ReporteEntity(
                id = "alerta_oficial_pantitlan",
                estacionId = EstacionRepository.ID_PANTITLAN,
                nivel = NivelOcupacion.MUY_LLENO,
                incidentes = TipoIncidente.RETRASO.etiqueta,
                fuente = FuenteReporte.OFICIAL,
                confirmacionesSi = 12,
                votosYaCambio = 1,
                timestamp = ahora - (3 * 60 * 1000L),
                expiraEn = expira,
                estadoSync = EstadoSync.SINCRONIZADO,
                autorUidHash = "sistema_oficial"
            ),
            ReporteEntity(
                id = "alerta_comunidad_constitucion",
                estacionId = EstacionRepository.ID_CONSTITUCION_1917,
                nivel = NivelOcupacion.NORMAL,
                incidentes = TipoIncidente.SIN_AIRE.etiqueta,
                fuente = FuenteReporte.COMUNIDAD_VERIFICADA,
                confirmacionesSi = 4,
                votosYaCambio = 0,
                timestamp = ahora - (5 * 60 * 1000L),
                expiraEn = expira,
                estadoSync = EstadoSync.SINCRONIZADO,
                autorUidHash = "comunidad_verificada"
            ),
            ReporteEntity(
                id = "alerta_sin_verificar_upiicsa",
                estacionId = EstacionRepository.ID_UPIICSA,
                nivel = NivelOcupacion.LLENO,
                incidentes = TipoIncidente.VAGON_LLENO.etiqueta,
                fuente = FuenteReporte.SIN_VERIFICAR,
                confirmacionesSi = 1,
                votosYaCambio = 0,
                timestamp = ahora - (2 * 60 * 1000L),
                expiraEn = expira,
                estadoSync = EstadoSync.SINCRONIZADO,
                autorUidHash = "usuario_reciente"
            )
        )
        reporteDao.insertarReportesSiNoExisten(iniciales)
    }

    suspend fun enviarReporteRapido(
        estacionId: String,
        nivel: NivelOcupacion,
        autorUid: String
    ): ReporteEntity {
        val ahora = System.currentTimeMillis()
        val reporte = ReporteEntity(
            estacionId = estacionId,
            nivel = nivel,
            incidentes = "",
            fuente = FuenteReporte.SIN_VERIFICAR,
            confirmacionesSi = 1,
            votosYaCambio = 0,
            timestamp = ahora,
            expiraEn = ahora + DURACION_REPORTE_MS,
            estadoSync = EstadoSync.PENDIENTE,
            autorUidHash = generarHashUid(autorUid)
        )

        reporteDao.insertarReporte(reporte)
        estacionDao.actualizarEstadoOcupacion(
            id = estacionId,
            nivel = nivel,
            confirmaciones = reporte.confirmacionesSi,
            timestamp = ahora
        )
        incrementarContadorConfirmados(autorUid)
        sincronizarReporteRemoto(reporte)
        return reporte
    }

    suspend fun actualizarIncidentesReporte(
        reporteId: String,
        incidentes: List<TipoIncidente>
    ) {
        val textoIncidentes = incidentes.joinToString(", ") { it.etiqueta }
        reporteDao.actualizarIncidentes(reporteId, textoIncidentes)
        runCatching {
            firestore.collection(COLECCION_REPORTES)
                .document(reporteId)
                .set(
                    mapOf("incidentes" to textoIncidentes),
                    SetOptions.merge()
                )
        }
    }

    suspend fun votarReporte(
        reporteId: String,
        esConfirmacionSi: Boolean,
        votanteUid: String
    ) {
        val actual = reporteDao.obtenerReportePorId(reporteId) ?: return
        val ahora = System.currentTimeMillis()

        val nuevasConfirmaciones = if (esConfirmacionSi) {
            actual.confirmacionesSi + 1
        } else {
            actual.confirmacionesSi
        }
        val nuevosVotosYaCambio = if (!esConfirmacionSi) {
            actual.votosYaCambio + 1
        } else {
            actual.votosYaCambio
        }

        val nuevaFuente = if (
            actual.fuente == FuenteReporte.SIN_VERIFICAR &&
            nuevasConfirmaciones >= UMBRAL_VERIFICACION_COMUNIDAD
        ) {
            FuenteReporte.COMUNIDAD_VERIFICADA
        } else {
            actual.fuente
        }

        val nuevaExpiracion = if (
            !esConfirmacionSi &&
            nuevosVotosYaCambio >= UMBRAL_EXPIRACION_CAMBIO &&
            nuevosVotosYaCambio > nuevasConfirmaciones
        ) {
            ahora
        } else {
            actual.expiraEn
        }

        reporteDao.actualizarVotosYFuente(
            id = reporteId,
            confirmacionesSi = nuevasConfirmaciones,
            votosYaCambio = nuevosVotosYaCambio,
            fuente = nuevaFuente,
            expiraEn = nuevaExpiracion
        )

        if (esConfirmacionSi) {
            estacionDao.actualizarEstadoOcupacion(
                id = actual.estacionId,
                nivel = actual.nivel,
                confirmaciones = nuevasConfirmaciones,
                timestamp = ahora
            )
            incrementarContadorConfirmados(votanteUid)
        }

        runCatching {
            firestore.collection(COLECCION_REPORTES)
                .document(reporteId)
                .set(
                    mapOf(
                        "confirmacionesSi" to nuevasConfirmaciones,
                        "votosYaCambio" to nuevosVotosYaCambio,
                        "fuente" to nuevaFuente.name,
                        "expiraEn" to nuevaExpiracion
                    ),
                    SetOptions.merge()
                )
        }
    }

    suspend fun marcarSincronizado(id: String) {
        reporteDao.marcarSincronizado(id)
    }

    private suspend fun incrementarContadorConfirmados(uid: String) {
        prefsRepo.incrementarReportesConfirmados()
        runCatching {
            firestore.collection(COLECCION_USUARIOS)
                .document(uid)
                .set(
                    mapOf("reportesConfirmados" to FieldValue.increment(1)),
                    SetOptions.merge()
                )
        }
    }

    private fun sincronizarReporteRemoto(reporte: ReporteEntity) {
        runCatching {
            val datos = mapOf(
                "id" to reporte.id,
                "estacionId" to reporte.estacionId,
                "nivel" to reporte.nivel.name,
                "incidentes" to reporte.incidentes,
                "fuente" to reporte.fuente.name,
                "confirmacionesSi" to reporte.confirmacionesSi,
                "votosYaCambio" to reporte.votosYaCambio,
                "timestamp" to reporte.timestamp,
                "expiraEn" to reporte.expiraEn,
                "autorUidHash" to reporte.autorUidHash
            )
            firestore.collection(COLECCION_REPORTES)
                .document(reporte.id)
                .set(datos)
        }
    }

    private fun generarHashUid(uid: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(uid.toByteArray())
        return digest.take(8).joinToString("") { "%02x".format(it) }
    }

    companion object {
        private const val COLECCION_REPORTES = "reportes"
        private const val COLECCION_USUARIOS = "usuarios"
        private const val DURACION_REPORTE_MS = 20 * 60 * 1000L
        private const val UMBRAL_VERIFICACION_COMUNIDAD = 3
        private const val UMBRAL_EXPIRACION_CAMBIO = 3
    }
}
