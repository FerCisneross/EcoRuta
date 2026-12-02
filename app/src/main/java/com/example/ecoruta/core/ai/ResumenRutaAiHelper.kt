package com.example.ecoruta.core.ai

import android.content.Context
import android.content.pm.PackageManager
import com.example.ecoruta.core.database.EstacionEntity
import com.example.ecoruta.core.database.ReporteEntity
import com.example.ecoruta.core.database.RutaHabitualEntity
import com.example.ecoruta.core.model.NivelOcupacion
import com.google.ai.client.generativeai.GenerativeModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONObject

data class RecomendacionSalidaIa(
    val lineaPrincipal: String,
    val lineaDetalle: String,
    val usadaIaRemota: Boolean
)

class ResumenRutaAiHelper(context: Context) {

    private val appContext = context.applicationContext

    suspend fun generarRecomendacion(
        rutas: List<RutaHabitualEntity>,
        estaciones: List<EstacionEntity>,
        reportesVigentes: List<ReporteEntity>,
        estaConectado: Boolean
    ): RecomendacionSalidaIa = withContext(Dispatchers.IO) {
        val apiKey = obtenerApiKeyGemini()
        if (estaConectado && apiKey.isNotBlank()) {
            val respuestaGemini = consultarGemini(
                apiKey = apiKey,
                rutas = rutas,
                estaciones = estaciones,
                reportesVigentes = reportesVigentes
            )
            if (respuestaGemini != null) {
                return@withContext respuestaGemini
            }
        }

        generarRecomendacionLocal(
            rutas = rutas,
            estaciones = estaciones,
            reportesVigentes = reportesVigentes
        )
    }

    private suspend fun consultarGemini(
        apiKey: String,
        rutas: List<RutaHabitualEntity>,
        estaciones: List<EstacionEntity>,
        reportesVigentes: List<ReporteEntity>
    ): RecomendacionSalidaIa? {
        val prompt = construirPrompt(rutas, estaciones, reportesVigentes)
        val textoCrudo = withTimeoutOrNull(TIMEOUT_GEMINI_MS) {
            runCatching {
                val model = GenerativeModel(
                    modelName = MODELO_GEMINI,
                    apiKey = apiKey
                )
                model.generateContent(prompt).text?.trim()
            }.getOrNull()
        } ?: return null

        val lineas = textoCrudo
            .lines()
            .map { it.trim().removePrefix("-").removePrefix("*").trim() }
            .filter { it.isNotBlank() }

        if (lineas.isEmpty()) return null
        val primera = lineas.first()
        val segunda = lineas.getOrNull(1)
            ?: "Consulta el mapa antes de abordar para confirmar cambios recientes."

        return RecomendacionSalidaIa(
            lineaPrincipal = primera,
            lineaDetalle = segunda,
            usadaIaRemota = true
        )
    }

    private fun construirPrompt(
        rutas: List<RutaHabitualEntity>,
        estaciones: List<EstacionEntity>,
        reportesVigentes: List<ReporteEntity>
    ): String {
        val porId = estaciones.associateBy { it.id }
        val resumenRutas = if (rutas.isEmpty()) {
            "Sin rutas guardadas."
        } else {
            rutas.joinToString("; ") { ruta ->
                val origen = porId[ruta.origenId]
                val destino = porId[ruta.destinoId]
                "${ruta.nombre} (${ruta.horaSalida}, ${ruta.diasSemana}): " +
                    "${origen?.nombre ?: ruta.origenId} [${origen?.ocupacionActual?.etiquetaMapa ?: "Normal"}] -> " +
                    "${destino?.nombre ?: ruta.destinoId} [${destino?.ocupacionActual?.etiquetaMapa ?: "Normal"}]"
            }
        }
        val resumenReportes = if (reportesVigentes.isEmpty()) {
            "Sin reportes vigentes."
        } else {
            reportesVigentes.take(6).joinToString("; ") { rep ->
                val nombre = porId[rep.estacionId]?.nombre ?: rep.estacionId
                val inc = if (rep.incidentes.isNotBlank()) " (${rep.incidentes})" else ""
                "$nombre: ${rep.nivel.etiquetaMapa}$inc"
            }
        }

        return """
            Eres un asistente de movilidad en transporte público de la CDMX para la app EcoRuta.
            Responde en español, sin emojis, en exactamente 2 líneas breves (máximo 18 palabras por línea) indicando el mejor momento para salir hoy.
            Rutas del usuario: $resumenRutas
            Reportes vigentes: $resumenReportes
        """.trimIndent()
    }

    private fun generarRecomendacionLocal(
        rutas: List<RutaHabitualEntity>,
        estaciones: List<EstacionEntity>,
        reportesVigentes: List<ReporteEntity>
    ): RecomendacionSalidaIa {
        val estacionesPorId = estaciones.associateBy { it.id }

        if (rutas.isEmpty()) {
            val saturadas = reportesVigentes
                .filter { it.nivel == NivelOcupacion.MUY_LLENO || it.nivel == NivelOcupacion.LLENO }
                .mapNotNull { estacionesPorId[it.estacionId]?.nombre }
                .distinct()
            val despejada = estaciones.firstOrNull {
                it.ocupacionActual == NivelOcupacion.VACIO || it.ocupacionActual == NivelOcupacion.NORMAL
            }

            val linea1 = if (saturadas.isNotEmpty()) {
                "Evita horas pico en ${saturadas.take(2).joinToString(" y ")}; presentan alta saturación ahora."
            } else {
                "La red muestra flujo moderado en la mayoría de las estaciones monitoreadas."
            }
            val linea2 = if (despejada != null) {
                "Agrega una ruta habitual para personalizar tu horario; ${despejada.nombre} opera ${despejada.ocupacionActual.etiquetaMapa.lowercase()}."
            } else {
                "Agrega una ruta habitual para calcular tu mejor horario de salida."
            }
            return RecomendacionSalidaIa(
                lineaPrincipal = linea1,
                lineaDetalle = linea2,
                usadaIaRemota = false
            )
        }

        val rutaObjetivo = rutas.first()
        val origen = estacionesPorId[rutaObjetivo.origenId]
        val destino = estacionesPorId[rutaObjetivo.destinoId]
        val idsRuta = setOf(rutaObjetivo.origenId, rutaObjetivo.destinoId)
        val reportesRuta = reportesVigentes.filter { it.estacionId in idsRuta }

        val reporteCritico = reportesRuta.firstOrNull {
            it.nivel == NivelOcupacion.MUY_LLENO || it.incidentes.isNotBlank()
        } ?: reportesRuta.firstOrNull { it.nivel == NivelOcupacion.LLENO }

        val estacionSaturada = listOfNotNull(origen, destino).maxByOrNull { it.ocupacionActual.valor }
        val mejorFranja = buscarMejorFranjaHistorica(origen?.promedioHistoricoJson)

        val (linea1, linea2) = when {
            reporteCritico != null -> {
                val nombreEst = estacionesPorId[reporteCritico.estacionId]?.nombre ?: reporteCritico.estacionId
                val detalleInc = if (reporteCritico.incidentes.isNotBlank()) {
                    " por ${reporteCritico.incidentes.lowercase()}"
                } else {
                    ""
                }
                val primera = "Adelanta 15 min tu salida (${rutaObjetivo.horaSalida}) en ${rutaObjetivo.nombre}: $nombreEst está ${reporteCritico.nivel.etiquetaMapa.lowercase()}$detalleInc."
                val segunda = if (mejorFranja != null) {
                    "Según el historial, la franja $mejorFranja suele tener menor saturación en tu origen."
                } else {
                    "Revisa Comparar salidas para evaluar una estación alternativa con menos fila."
                }
                primera to segunda
            }

            estacionSaturada != null &&
                (estacionSaturada.ocupacionActual == NivelOcupacion.LLENO ||
                    estacionSaturada.ocupacionActual == NivelOcupacion.MUY_LLENO) -> {
                val primera = "Sal 10 a 15 min antes de las ${rutaObjetivo.horaSalida} en ${rutaObjetivo.nombre}; ${estacionSaturada.nombre} registra nivel ${estacionSaturada.ocupacionActual.etiquetaMapa.lowercase()}."
                val segunda = if (mejorFranja != null) {
                    "La franja $mejorFranja ofrece históricamente el abordaje más fluido en esta ruta."
                } else {
                    "Considera salir fuera del pico habitual para reducir tiempos de espera."
                }
                primera to segunda
            }

            else -> {
                val nombreOrigen = origen?.nombre ?: rutaObjetivo.origenId
                val nombreDestino = destino?.nombre ?: rutaObjetivo.destinoId
                val primera = "Buen momento para salir a tu hora (${rutaObjetivo.horaSalida}) en ${rutaObjetivo.nombre}: $nombreOrigen y $nombreDestino operan sin saturación."
                val segunda = if (mejorFranja != null) {
                    "Sin incidentes críticos en tu trayecto; la franja $mejorFranja se mantiene favorable."
                } else {
                    "Sin incidentes críticos reportados en las estaciones de tu trayecto."
                }
                primera to segunda
            }
        }

        return RecomendacionSalidaIa(
            lineaPrincipal = linea1,
            lineaDetalle = linea2,
            usadaIaRemota = false
        )
    }

    private fun buscarMejorFranjaHistorica(json: String?): String? {
        if (json.isNullOrBlank() || json == "{}") return null
        return runCatching {
            val obj = JSONObject(json)
            var mejorHorario: String? = null
            var mejorValor = Int.MAX_VALUE
            val keys = obj.keys()
            while (keys.hasNext()) {
                val horario = keys.next()
                val nivel = runCatching { NivelOcupacion.valueOf(obj.optString(horario)) }.getOrNull()
                    ?: continue
                if (nivel.valor < mejorValor) {
                    mejorValor = nivel.valor
                    mejorHorario = horario
                }
            }
            mejorHorario
        }.getOrNull()
    }

    private fun obtenerApiKeyGemini(): String {
        return runCatching {
            val appInfo = appContext.packageManager.getApplicationInfo(
                appContext.packageName,
                PackageManager.GET_META_DATA
            )
            appInfo.metaData?.getString(META_DATA_GEMINI_KEY)?.trim().orEmpty()
        }.getOrDefault("")
    }

    companion object {
        private const val META_DATA_GEMINI_KEY = "com.example.ecoruta.GEMINI_API_KEY"
        private const val MODELO_GEMINI = "gemini-2.0-flash"
        private const val TIMEOUT_GEMINI_MS = 8_000L
    }
}
