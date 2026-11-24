package com.example.ecoruta.core.navigation

object RutasApp {
    // Módulo 1: Acceso y configuración
    const val INICIO = "inicio"
    const val AJUSTES = "ajustes"

    // Módulo 2: Exploración
    const val EXPLORAR = "explorar"
    const val ARG_ESTACION_ID = "estacionId"
    const val DETALLE_ESTACION = "detalle_estacion/{$ARG_ESTACION_ID}"
    const val COMPARAR_SALIDAS = "comparar_salidas"

    fun detalleEstacion(estacionId: String): String = "detalle_estacion/$estacionId"

    // Módulo 3: Mis rutas habituales
    const val MIS_RUTAS = "mis_rutas"
    const val NUEVA_RUTA = "nueva_ruta"

    // Rutas reservadas para siguientes entregas (Módulos 4 y 5)
    const val REPORTAR = "reportar"
    const val ALERTAS = "alertas"
}
