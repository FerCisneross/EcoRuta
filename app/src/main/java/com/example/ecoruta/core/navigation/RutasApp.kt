package com.example.ecoruta.core.navigation

object RutasApp {
    // Pestañas principales de la barra inferior
    const val EXPLORAR = "explorar"
    const val MIS_RUTAS = "mis_rutas"
    const val ALERTAS = "alertas"
    const val AJUSTES = "ajustes"

    val PESTANAS_PRINCIPALES = setOf(EXPLORAR, MIS_RUTAS, ALERTAS, AJUSTES)

    // Subpantallas de Exploración
    const val ARG_ESTACION_ID = "estacionId"
    const val DETALLE_ESTACION = "detalle_estacion/{$ARG_ESTACION_ID}"
    const val COMPARAR_SALIDAS = "comparar_salidas"

    fun detalleEstacion(estacionId: String): String = "detalle_estacion/$estacionId"

    // Subpantalla de Rutas
    const val NUEVA_RUTA = "nueva_ruta"

    // Subpantalla de Reporte
    const val REPORTAR = "reportar"
    const val REPORTAR_ROUTE = "$REPORTAR?$ARG_ESTACION_ID={$ARG_ESTACION_ID}"

    fun reportar(estacionId: String? = null): String =
        if (estacionId.isNullOrBlank()) REPORTAR else "$REPORTAR?$ARG_ESTACION_ID=$estacionId"
}
