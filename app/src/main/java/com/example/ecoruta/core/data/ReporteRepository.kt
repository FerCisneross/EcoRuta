package com.example.ecoruta.core.data

import android.net.Uri
import com.example.ecoruta.core.database.EstacionDao
import com.example.ecoruta.core.database.ReporteDao
import com.example.ecoruta.core.database.ReporteEntity
import com.example.ecoruta.core.datastore.UserPreferencesRepository
import com.example.ecoruta.core.model.EstadoSync
import com.example.ecoruta.core.model.FuenteReporte
import com.example.ecoruta.core.model.NivelOcupacion
import com.example.ecoruta.core.model.TipoIncidente
import com.example.ecoruta.core.network.NetworkMonitor
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import java.security.MessageDigest
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

data class ResultadoEnriquecimiento(
    val reporteActualizado: ReporteEntity?,
    val fotoRemotaUrl: String?,
    val subidaRemotaExitosa: Boolean,
    val mensajeEstado: String
)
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
    private val storage: FirebaseStorage,
    private val networkMonitor: NetworkMonitor,
    private val onProgramarSyncPendientes: () -> Unit
) {
    val conteoPendientesFlow: Flow<Int> = reporteDao.observarConteoPendientes()

    private var escuchaTiempoReal: ListenerRegistration? = null

    private val storage: FirebaseStorage
) {
    fun observarTodosReportesVigentes(): Flow<List<ReporteEntity>> =
        reporteDao.observarTodosReportesVigentes()

    fun observarReportesVigentes(estacionId: String): Flow<List<ReporteEntity>> =
        reporteDao.observarReportesVigentes(estacionId)

    suspend fun obtenerReportesPendientes(): List<ReporteEntity> =
        reporteDao.obtenerReportesPendientes()

    fun iniciarEscuchaTiempoReal(scope: CoroutineScope) {
        if (escuchaTiempoReal != null) return

        escuchaTiempoReal = firestore.collection(COLECCION_REPORTES)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .limit(LIMITE_ESCUCHA_REPORTES)
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) return@addSnapshotListener

                val reportesRemotos = snapshot.documents.mapNotNull { doc ->
                    val estacionId = doc.getString("estacionId") ?: return@mapNotNull null
                    val nivelNombre = doc.getString("nivel") ?: return@mapNotNull null
                    val nivel = runCatching { NivelOcupacion.valueOf(nivelNombre) }.getOrNull()
                        ?: return@mapNotNull null
                    val fuenteNombre = doc.getString("fuente") ?: FuenteReporte.SIN_VERIFICAR.name
                    val fuente = runCatching { FuenteReporte.valueOf(fuenteNombre) }
                        .getOrDefault(FuenteReporte.SIN_VERIFICAR)
                    val timestamp = doc.getLong("timestamp") ?: System.currentTimeMillis()
                    val expiraEn = doc.getLong("expiraEn") ?: (timestamp + DURACION_REPORTE_MS)

                    ReporteEntity(
                        id = doc.getString("id") ?: doc.id,
                        estacionId = estacionId,
                        nivel = nivel,
                        incidentes = doc.getString("incidentes").orEmpty(),
                        fotoLocalUri = null,
                        fotoRemotaUrl = doc.getString("fotoRemotaUrl"),
                        fuente = fuente,
                        confirmacionesSi = (doc.getLong("confirmacionesSi") ?: 1L).toInt(),
                        votosYaCambio = (doc.getLong("votosYaCambio") ?: 0L).toInt(),
                        timestamp = timestamp,
                        expiraEn = expiraEn,
                        estadoSync = EstadoSync.SINCRONIZADO,
                        autorUidHash = doc.getString("autorUidHash") ?: AUTOR_INVITADO_LOCAL
                    )
                }

                if (reportesRemotos.isEmpty()) return@addSnapshotListener
                scope.launch(Dispatchers.IO) {
                    reportesRemotos.forEach { remoto ->
                        val local = reporteDao.obtenerReportePorId(remoto.id)
                        if (local != null && local.estadoSync == EstadoSync.PENDIENTE) {
                            return@forEach
                        }
                        val reporteAGuardar = if (local?.fotoLocalUri != null) {
                            remoto.copy(fotoLocalUri = local.fotoLocalUri)
                        } else {
                            remoto
                        }
                        reporteDao.insertarReporte(reporteAGuardar)
                    }
                }
            }
    }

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
        autorUid: String? = null,
        verificadoPorGps: Boolean = false
    ): ReporteEntity {
        val ahora = System.currentTimeMillis()
        val fuenteInicial = if (verificadoPorGps) {
            FuenteReporte.COMUNIDAD_VERIFICADA
        } else {
            FuenteReporte.SIN_VERIFICAR
        }
        val autorHash = if (autorUid.isNullOrBlank()) {
            AUTOR_INVITADO_LOCAL
        } else {
            generarHashUid(autorUid)
        }

        autorUid: String
    ): ReporteEntity {
        val ahora = System.currentTimeMillis()
        val reporte = ReporteEntity(
            estacionId = estacionId,
            nivel = nivel,
            incidentes = "",
            fuente = fuenteInicial,
            fuente = FuenteReporte.SIN_VERIFICAR,
            confirmacionesSi = 1,
            votosYaCambio = 0,
            timestamp = ahora,
            expiraEn = ahora + DURACION_REPORTE_MS,
            estadoSync = EstadoSync.PENDIENTE,
            autorUidHash = autorHash
        )

        reporteDao.insertarReporte(reporte)
        estacionDao.actualizarOcupacion(
            id = estacionId,
            nivel = nivel,
            confirmaciones = 1,
            timestamp = ahora
        )
        incrementarContadorConfirmados(autorUid)

        // Programa WorkManager único con restricción de red al guardar en PENDIENTE
        onProgramarSyncPendientes()

        if (networkMonitor.verificarConexionActual()) {
            val sincronizado = subirReporteAFirestore(reporte)
            if (sincronizado) {
                reporteDao.marcarSincronizado(reporte.id, EstadoSync.SINCRONIZADO)
                return reporte.copy(estadoSync = EstadoSync.SINCRONIZADO)
            }
        }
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
        enriquecerReporte(
            reporteId = reporteId,
            incidentes = incidentes,
            fotoComprimidaUri = null
        )
    }

    suspend fun enriquecerReporte(
        reporteId: String,
        incidentes: List<TipoIncidente>,
        fotoComprimidaUri: Uri? = null,
        onProgresoSubida: (Float) -> Unit = {}
    ): ResultadoEnriquecimiento {
        val textoIncidentes = incidentes.joinToString(", ") { it.etiqueta }
        val fotoLocalStr = fotoComprimidaUri?.toString()

        reporteDao.actualizarEnriquecimiento(
            id = reporteId,
            incidentes = textoIncidentes,
            fotoLocalUri = fotoLocalStr,
            fotoRemotaUrl = null
        )

        var fotoRemotaUrl: String? = null
        var subidaRemotaExitosa = true
        var mensajeEstado = "Detalles guardados en tu reporte activo."

        if (fotoComprimidaUri != null) {
            if (networkMonitor.verificarConexionActual()) {
                val resultadoSubida = runCatching {
                    subirFotoAFirebaseStorage(
                        reporteId = reporteId,
                        fotoUri = fotoComprimidaUri,
                        onProgreso = onProgresoSubida
                    )
                }

                resultadoSubida.onSuccess { url ->
                    fotoRemotaUrl = url
                    subidaRemotaExitosa = true
                    mensajeEstado = "Foto subida y guardada en tu reporte."
                    reporteDao.actualizarEnriquecimiento(
                        id = reporteId,
                        incidentes = textoIncidentes,
                        fotoLocalUri = fotoLocalStr,
                        fotoRemotaUrl = url
                    )
                }.onFailure {
                    subidaRemotaExitosa = false
                    mensajeEstado = "Foto guardada localmente; se sincronizará al volver la conexión."
                    reporteDao.marcarSincronizado(reporteId, EstadoSync.PENDIENTE)
                    onProgramarSyncPendientes()
                }
            } else {
                subidaRemotaExitosa = false
                mensajeEstado = "Sin conexión: foto en cola para sincronizar automáticamente."
                reporteDao.marcarSincronizado(reporteId, EstadoSync.PENDIENTE)
                onProgramarSyncPendientes()
            }
        }

        if (networkMonitor.verificarConexionActual()) {
            val camposFirestore = mutableMapOf<String, Any>(
                "incidentes" to textoIncidentes
            )
            if (fotoRemotaUrl != null) {
                camposFirestore["fotoRemotaUrl"] = fotoRemotaUrl
            }

            val actualizadoRemoto = runCatching {
                escribirDocumentoFirestore(
                    coleccion = COLECCION_REPORTES,
                    documentoId = reporteId,
                    datos = camposFirestore,
                    merge = true
                )
            }.isSuccess

            if (!actualizadoRemoto) {
                reporteDao.marcarSincronizado(reporteId, EstadoSync.PENDIENTE)
                onProgramarSyncPendientes()
            }
        } else {
            reporteDao.marcarSincronizado(reporteId, EstadoSync.PENDIENTE)
            onProgramarSyncPendientes()
        }

        val reporteActualizado = reporteDao.obtenerReportePorId(reporteId)
        return ResultadoEnriquecimiento(
            reporteActualizado = reporteActualizado,
            fotoRemotaUrl = fotoRemotaUrl,
            subidaRemotaExitosa = subidaRemotaExitosa,
            mensajeEstado = mensajeEstado
        )
    }

    suspend fun sincronizarPendientes(): Boolean {
        val pendientes = reporteDao.obtenerReportesPendientes(EstadoSync.PENDIENTE)
        if (pendientes.isEmpty()) return true

        var todosExitosos = true
        for (reporte in pendientes) {
            var reporteActual = reporte

            if (!reporteActual.fotoLocalUri.isNullOrBlank() && reporteActual.fotoRemotaUrl.isNullOrBlank()) {
                val urlSubida = runCatching {
                    subirFotoAFirebaseStorage(
                        reporteId = reporteActual.id,
                        fotoUri = Uri.parse(reporteActual.fotoLocalUri),
                        onProgreso = {}
                    )
                }.getOrNull()

                if (urlSubida != null) {
                    reporteDao.actualizarEnriquecimiento(
                        id = reporteActual.id,
                        incidentes = reporteActual.incidentes,
                        fotoLocalUri = reporteActual.fotoLocalUri,
                        fotoRemotaUrl = urlSubida
                    )
                    reporteActual = reporteActual.copy(fotoRemotaUrl = urlSubida)
                }
            }

            val subido = subirReporteAFirestore(reporteActual)
            if (subido) {
                reporteDao.marcarSincronizado(reporteActual.id, EstadoSync.SINCRONIZADO)
            } else {
                todosExitosos = false
            }
        }

        return todosExitosos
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
        votanteUid: String? = null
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
            estacionDao.actualizarOcupacion(
            estacionDao.actualizarEstadoOcupacion(
                id = actual.estacionId,
                nivel = actual.nivel,
                confirmaciones = nuevasConfirmaciones,
                timestamp = ahora
            )
            incrementarContadorConfirmados(votanteUid)
        }

        if (networkMonitor.verificarConexionActual()) {
            val ok = runCatching {
                escribirDocumentoFirestore(
                    coleccion = COLECCION_REPORTES,
                    documentoId = reporteId,
                    datos = mapOf(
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
                    merge = true
                )
                if (esConfirmacionSi) {
                    escribirDocumentoFirestore(
                        coleccion = COLECCION_ESTACIONES,
                        documentoId = actual.estacionId,
                        datos = mapOf(
                            "ocupacionActual" to actual.nivel.name,
                            "confirmacionesActuales" to nuevasConfirmaciones,
                            "ultimaSincronizacion" to ahora
                        ),
                        merge = true
                    )
                }
            }.isSuccess

            if (!ok) {
                reporteDao.marcarSincronizado(reporteId, EstadoSync.PENDIENTE)
                onProgramarSyncPendientes()
            }
        } else {
            reporteDao.marcarSincronizado(reporteId, EstadoSync.PENDIENTE)
            onProgramarSyncPendientes()
                    SetOptions.merge()
                )
        }
    }

    suspend fun marcarSincronizado(id: String) {
        reporteDao.marcarSincronizado(id)
    }

    private suspend fun incrementarContadorConfirmados(uid: String?) {
        prefsRepo.incrementarReportesConfirmados()
        if (uid.isNullOrBlank() || !networkMonitor.verificarConexionActual()) return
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

    private suspend fun subirReporteAFirestore(reporte: ReporteEntity): Boolean {
        return runCatching {
            val datos = mutableMapOf<String, Any>(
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
            if (!reporte.fotoRemotaUrl.isNullOrBlank()) {
                datos["fotoRemotaUrl"] = reporte.fotoRemotaUrl
            }

            escribirDocumentoFirestore(
                coleccion = COLECCION_REPORTES,
                documentoId = reporte.id,
                datos = datos,
                merge = true
            )

            escribirDocumentoFirestore(
                coleccion = COLECCION_ESTACIONES,
                documentoId = reporte.estacionId,
                datos = mapOf(
                    "ocupacionActual" to reporte.nivel.name,
                    "confirmacionesActuales" to reporte.confirmacionesSi,
                    "ultimaSincronizacion" to reporte.timestamp
                ),
                merge = true
            )
            true
        }.getOrDefault(false)
    }

    private suspend fun escribirDocumentoFirestore(
        coleccion: String,
        documentoId: String,
        datos: Map<String, Any>,
        merge: Boolean
    ) {
        suspendCancellableCoroutine { cont ->
            val ref = firestore.collection(coleccion).document(documentoId)
            val task = if (merge) ref.set(datos, SetOptions.merge()) else ref.set(datos)
            task.addOnSuccessListener {
                if (cont.isActive) cont.resume(Unit)
            }.addOnFailureListener { error ->
                if (cont.isActive) cont.resumeWithException(error)
            }
        }
    }

    private suspend fun subirFotoAFirebaseStorage(
        reporteId: String,
        fotoUri: Uri,
        onProgreso: (Float) -> Unit
    ): String {
        val ref = storage.reference.child("reportes/$reporteId/${System.currentTimeMillis()}.jpg")
        suspendCancellableCoroutine { cont ->
            val uploadTask = ref.putFile(fotoUri)
            uploadTask
                .addOnProgressListener { snapshot ->
                    val total = snapshot.totalByteCount
                    if (total > 0L) {
                        val porcentaje = (snapshot.bytesTransferred.toFloat() / total.toFloat())
                            .coerceIn(0f, 1f)
                        onProgreso(porcentaje)
                    }
                }
                .addOnSuccessListener {
                    onProgreso(1f)
                    if (cont.isActive) cont.resume(Unit)
                }
                .addOnFailureListener { error ->
                    if (cont.isActive) cont.resumeWithException(error)
                }

            cont.invokeOnCancellation {
                uploadTask.cancel()
            }
        }

        return suspendCancellableCoroutine { cont ->
            ref.downloadUrl
                .addOnSuccessListener { uri ->
                    if (cont.isActive) cont.resume(uri.toString())
                }
                .addOnFailureListener { error ->
                    if (cont.isActive) cont.resumeWithException(error)
                }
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
        private const val COLECCION_ESTACIONES = "estaciones"
        private const val COLECCION_USUARIOS = "usuarios"
        private const val AUTOR_INVITADO_LOCAL = "invitado_local"
        private const val LIMITE_ESCUCHA_REPORTES = 50L
        private const val COLECCION_USUARIOS = "usuarios"
        private const val DURACION_REPORTE_MS = 20 * 60 * 1000L
        private const val UMBRAL_VERIFICACION_COMUNIDAD = 3
        private const val UMBRAL_EXPIRACION_CAMBIO = 3
    }
}
