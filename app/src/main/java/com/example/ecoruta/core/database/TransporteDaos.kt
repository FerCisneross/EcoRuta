package com.example.ecoruta.core.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.ecoruta.core.model.EstadoSync
import com.example.ecoruta.core.model.FuenteReporte
import com.example.ecoruta.core.model.NivelOcupacion
import kotlinx.coroutines.flow.Flow

@Dao
interface EstacionDao {
    @Query("SELECT * FROM estaciones ORDER BY esFavorita DESC, nombre ASC")
    fun observarEstaciones(): Flow<List<EstacionEntity>>

    @Query("SELECT * FROM estaciones WHERE id = :id")
    fun observarEstacionPorId(id: String): Flow<EstacionEntity?>

    @Query("SELECT COUNT(*) FROM estaciones")
    suspend fun contarEstaciones(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarEstaciones(estaciones: List<EstacionEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertarEstacionesSiNoExisten(estaciones: List<EstacionEntity>)

    @Query("UPDATE estaciones SET esFavorita = :favorita WHERE id = :id")
    suspend fun actualizarFavorita(id: String, favorita: Boolean)

    @Query(
        """
        UPDATE estaciones
        SET promedioHistoricoJson = :promedioHistoricoJson
        WHERE id = :id AND (promedioHistoricoJson = '' OR promedioHistoricoJson = '{}')
        """
    )
    suspend fun actualizarPromedioHistoricoSiVacio(id: String, promedioHistoricoJson: String)

    @Query(
        """
        UPDATE estaciones
        SET ocupacionActual = :nivel,
            confirmacionesActuales = :confirmaciones,
            ultimaSincronizacion = :timestamp
        WHERE id = :id
        """
    )
    suspend fun actualizarOcupacion(
    suspend fun actualizarEstadoOcupacion(
        id: String,
        nivel: NivelOcupacion,
        confirmaciones: Int,
        timestamp: Long = System.currentTimeMillis()
    )
}

@Dao
interface RutaDao {
    @Query("SELECT * FROM rutas_habituales ORDER BY horaSalida ASC")
    fun observarRutas(): Flow<List<RutaHabitualEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarRuta(ruta: RutaHabitualEntity)

    @Delete
    suspend fun eliminarRuta(ruta: RutaHabitualEntity)
}

@Dao
interface ReporteDao {
    @Query("SELECT * FROM reportes WHERE estacionId = :estacionId AND expiraEn > :ahora ORDER BY timestamp DESC")
    fun observarReportesVigentes(
        estacionId: String,
        ahora: Long = System.currentTimeMillis()
    ): Flow<List<ReporteEntity>>

    @Query("SELECT * FROM reportes WHERE expiraEn > :ahora ORDER BY timestamp DESC")
    fun observarTodosReportesVigentes(
        ahora: Long = System.currentTimeMillis()
    ): Flow<List<ReporteEntity>>

    @Query("SELECT * FROM reportes WHERE id = :id LIMIT 1")
    suspend fun obtenerReportePorId(id: String): ReporteEntity?

    @Query("SELECT COUNT(*) FROM reportes WHERE expiraEn > :ahora")
    suspend fun contarReportesVigentes(ahora: Long = System.currentTimeMillis()): Int

    @Query("SELECT * FROM reportes WHERE estadoSync = :estado")
    suspend fun obtenerReportesPendientes(estado: EstadoSync = EstadoSync.PENDIENTE): List<ReporteEntity>

    @Query("SELECT COUNT(*) FROM reportes WHERE estadoSync = :estado")
    fun observarConteoPendientes(estado: EstadoSync = EstadoSync.PENDIENTE): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarReporte(reporte: ReporteEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertarReportesSiNoExisten(reportes: List<ReporteEntity>)

    @Query("UPDATE reportes SET incidentes = :incidentes WHERE id = :id")
    suspend fun actualizarIncidentes(id: String, incidentes: String)

    @Query(
        """
        UPDATE reportes
        SET incidentes = :incidentes,
            fotoLocalUri = COALESCE(:fotoLocalUri, fotoLocalUri),
            fotoRemotaUrl = COALESCE(:fotoRemotaUrl, fotoRemotaUrl)
        WHERE id = :id
        """
    )
    suspend fun actualizarEnriquecimiento(
        id: String,
        incidentes: String,
        fotoLocalUri: String?,
        fotoRemotaUrl: String?
    )

    @Query(
        """
        UPDATE reportes
        SET confirmacionesSi = :confirmacionesSi,
            votosYaCambio = :votosYaCambio,
            fuente = :fuente,
            expiraEn = :expiraEn
        WHERE id = :id
        """
    )
    suspend fun actualizarVotosYFuente(
        id: String,
        confirmacionesSi: Int,
        votosYaCambio: Int,
        fuente: FuenteReporte,
        expiraEn: Long
    )

    @Query("UPDATE reportes SET estadoSync = :nuevoEstado WHERE id = :id")
    suspend fun marcarSincronizado(id: String, nuevoEstado: EstadoSync = EstadoSync.SINCRONIZADO)
}
