package com.example.ecoruta.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ecoruta.core.model.NivelOcupacion

private data class OcupacionColores(
    val contenedor: Color,
    val contenido: Color,
    val indicador: Color
)

private fun coloresParaOcupacion(nivel: NivelOcupacion): OcupacionColores = when (nivel) {
    NivelOcupacion.VACIO -> OcupacionColores(
        contenedor = Color(0xFFDFF5E3),
        contenido = Color(0xFF14532D),
        indicador = Color(0xFF16A34A)
    )
    NivelOcupacion.NORMAL -> OcupacionColores(
        contenedor = Color(0xFFFEF3C7),
        contenido = Color(0xFF78350F),
        indicador = Color(0xFFEAB308)
        indicador = Color(0xFFD97706)
    )
    NivelOcupacion.LLENO -> OcupacionColores(
        contenedor = Color(0xFFFFEDD5),
        contenido = Color(0xFF9A3412),
        indicador = Color(0xFFEA580C)
    )
    NivelOcupacion.MUY_LLENO -> OcupacionColores(
        contenedor = Color(0xFFFEE2E2),
        contenido = Color(0xFF991B1B),
        indicador = Color(0xFFDC2626)
    )
}

@Composable
fun BadgeOcupacion(
    nivel: NivelOcupacion,
    modifier: Modifier = Modifier
) {
    val colores = coloresParaOcupacion(nivel)
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = colores.contenedor,
        contentColor = colores.contenido
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(colores.indicador)
            )
            Text(
                text = nivel.etiquetaMapa,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
