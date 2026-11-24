package com.example.ecoruta.core.model

enum class NivelOcupacion(val valor: Int, val etiquetaMapa: String, val etiquetaReporte: String) {
    VACIO(1, "Vacío", "Vacío"),
    NORMAL(2, "Normal", "Normal"),
    LLENO(3, "Lleno", "Lleno"),
    MUY_LLENO(4, "Muy lleno", "Imposible subir")
}

enum class TipoIncidente(val etiqueta: String) {
    RETRASO("Retraso"),
    SIN_AIRE("Sin aire"),
    TREN_DETENIDO("Tren detenido"),
    POLICIA("Policía"),
    ACCIDENTE("Accidente"),
    VAGON_LLENO("Vagón lleno")
}

enum class FuenteReporte {
    OFICIAL,
    COMUNIDAD_VERIFICADA,
    SIN_VERIFICAR
}

enum class EstadoSync {
    PENDIENTE,
    SINCRONIZADO
}

enum class TemaApp {
    CLARO, OSCURO, SISTEMA
}