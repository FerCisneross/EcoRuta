package com.example.ecoruta.core.data

import com.example.ecoruta.core.database.ReporteDao
import com.example.ecoruta.core.database.ReporteEntity
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.flow.Flow

class ReporteRepository(
    private val reporteDao: ReporteDao,
    private val firestore: FirebaseFirestore,
    private val storage: FirebaseStorage
) {
    fun observarReportesVigentes(estacionId: String): Flow<List<ReporteEntity>> =
        reporteDao.observarReportesVigentes(estacionId)

    suspend fun obtenerReportesPendientes(): List<ReporteEntity> =
        reporteDao.obtenerReportesPendientes()

    suspend fun insertarReporte(reporte: ReporteEntity) {
        reporteDao.insertarReporte(reporte)
    }

    suspend fun marcarSincronizado(id: String) {
        reporteDao.marcarSincronizado(id)
    }
}
