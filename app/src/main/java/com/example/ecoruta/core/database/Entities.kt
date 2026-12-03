package com.example.ecoruta.core.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.ecoruta.core.model.EstadoSync
import com.example.ecoruta.core.model.FuenteReporte
import com.example.ecoruta.core.model.NivelOcupacion
import java.util.UUID

@Entity(tableName = "estaciones")
data class EstacionEntity(
    @PrimaryKey val id: String,
    val nombre: String,
    val linea: String,
    val latitud: Double,
    val longitud: Double,
    val esFavorita: Boolean = false,
    val ocupacionActual: NivelOcupacion = NivelOcupacion.NORMAL,
    val confirmacionesActuales: Int = 0,
    val promedioHistoricoJson: String = "{}",
    val ultimaSincronizacion: Long = System.currentTimeMillis()
)

@Entity(tableName = "rutas_habituales")
data class RutaHabitualEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val nombre: String,
    val origenId: String,
    val destinoId: String,
    val mediosTransporte: String,
    val diasSemana: String,
    val horaSalida: String,
    val alertasActivas: Boolean = true
)

@Entity(tableName = "reportes")
data class ReporteEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val estacionId: String,
    val nivel: NivelOcupacion,
    val incidentes: String = "",
    val fotoLocalUri: String? = null,
    // Almacena la imagen comprimida como Data URI ("data:image/jpeg;base64,...") sincronizada en Firestore
    val fotoRemotaUrl: String? = null,
    val fuente: FuenteReporte = FuenteReporte.SIN_VERIFICAR,
    val confirmacionesSi: Int = 1,
    val votosYaCambio: Int = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val expiraEn: Long = System.currentTimeMillis() + (20 * 60 * 1000L),
    val estadoSync: EstadoSync = EstadoSync.PENDIENTE,
    val autorUidHash: String
)