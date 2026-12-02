package com.example.ecoruta.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ecoruta.ui.theme.MetroL12Color
import com.example.ecoruta.ui.theme.MetroL1Color
import com.example.ecoruta.ui.theme.MetroL2Color
import com.example.ecoruta.ui.theme.MetroL3Color
import com.example.ecoruta.ui.theme.MetroL4Color
import com.example.ecoruta.ui.theme.MetroL5Color
import com.example.ecoruta.ui.theme.MetroL6Color
import com.example.ecoruta.ui.theme.MetroL7Color
import com.example.ecoruta.ui.theme.MetroL8Color
import com.example.ecoruta.ui.theme.MetroL9Color
import com.example.ecoruta.ui.theme.MetroLAColor
import com.example.ecoruta.ui.theme.MetroLBColor
import com.example.ecoruta.ui.theme.MetrobusColor
import com.example.ecoruta.ui.theme.SuburbanoColor
import com.example.ecoruta.ui.theme.TintaOscuraCdmx
import com.example.ecoruta.ui.theme.TrolebusColor

private enum class SistemaTransporteCdmx {
    METRO,
    METROBUS,
    SUBURBANO,
    TROLEBUS
}

data class LineaCdmxChip(
    val etiqueta: String,
    val colorFondo: Color,
    val colorTexto: Color
)

@Composable
fun BadgeLineaCdmx(
    lineaTexto: String,
    modifier: Modifier = Modifier
) {
    val chips = remember(lineaTexto) { parsearLineasCdmx(lineaTexto) }
    val fallbackFondo = MaterialTheme.colorScheme.surfaceVariant
    val fallbackTexto = MaterialTheme.colorScheme.onSurfaceVariant

    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (chips.isEmpty()) {
            CapsulaLineaCdmx(
                etiqueta = lineaTexto.ifBlank { "RED" }.uppercase(),
                colorFondo = fallbackFondo,
                colorTexto = fallbackTexto
            )
        } else {
            chips.forEach { chip ->
                CapsulaLineaCdmx(
                    etiqueta = chip.etiqueta,
                    colorFondo = chip.colorFondo,
                    colorTexto = chip.colorTexto
                )
            }
        }
    }
}

@Composable
private fun CapsulaLineaCdmx(
    etiqueta: String,
    colorFondo: Color,
    colorTexto: Color
) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = colorFondo,
        contentColor = colorTexto
    ) {
        Text(
            text = etiqueta,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
        )
    }
}

fun colorPrincipalDeLineaCdmx(lineaTexto: String, fallback: Color): Color {
    return parsearLineasCdmx(lineaTexto).firstOrNull()?.colorFondo ?: fallback
}

fun parsearLineasCdmx(lineaTexto: String): List<LineaCdmxChip> {
    if (lineaTexto.isBlank()) return emptyList()

    val segmentos = lineaTexto.split("/", "+", ",", "|")
        .map { it.trim() }
        .filter { it.isNotEmpty() }

    val resultado = mutableListOf<LineaCdmxChip>()
    var sistemaActual = SistemaTransporteCdmx.METRO

    segmentos.forEach { segmento ->
        val normalizado = segmento.uppercase()

        sistemaActual = when {
            "METROBÚS" in normalizado || "METROBUS" in normalizado || normalizado.startsWith("MB") ->
                SistemaTransporteCdmx.METROBUS
            "SUBURBANO" in normalizado -> SistemaTransporteCdmx.SUBURBANO
            "TROLEBÚS" in normalizado || "TROLEBUS" in normalizado -> SistemaTransporteCdmx.TROLEBUS
            "METRO" in normalizado -> SistemaTransporteCdmx.METRO
            else -> sistemaActual
        }

        when (sistemaActual) {
            SistemaTransporteCdmx.SUBURBANO -> {
                resultado.add(
                    LineaCdmxChip(
                        etiqueta = "SUBURBANO",
                        colorFondo = SuburbanoColor,
                        colorTexto = Color.White
                    )
                )
            }

            SistemaTransporteCdmx.TROLEBUS -> {
                val codigo = extraerCodigoLinea(normalizado)
                val etiqueta = if (codigo != null) "TROLE L$codigo" else "TROLEBÚS"
                resultado.add(
                    LineaCdmxChip(
                        etiqueta = etiqueta,
                        colorFondo = TrolebusColor,
                        colorTexto = Color.White
                    )
                )
            }

            SistemaTransporteCdmx.METROBUS -> {
                val codigo = extraerCodigoLinea(normalizado)
                val etiqueta = if (codigo != null) "MB L$codigo" else "MB"
                resultado.add(
                    LineaCdmxChip(
                        etiqueta = etiqueta,
                        colorFondo = MetrobusColor,
                        colorTexto = Color.White
                    )
                )
            }

            SistemaTransporteCdmx.METRO -> {
                val codigo = extraerCodigoLinea(normalizado)
                if (codigo != null) {
                    resultado.add(chipParaMetro(codigo))
                }
            }
        }
    }

    return resultado.distinctBy { it.etiqueta }
}

private fun extraerCodigoLinea(textoMayusculas: String): String? {
    val patronLinea = Regex("""(?:L[IÍ]NEA\s*|L|MB\s*)(12|[1-9]|A|B)\b""")
    patronLinea.find(textoMayusculas)?.groupValues?.getOrNull(1)?.let { return it }

    val patronSuelto = Regex("""\b(12|[1-9]|A|B)\b""")
    return patronSuelto.find(textoMayusculas)?.groupValues?.getOrNull(1)
}

private fun chipParaMetro(codigo: String): LineaCdmxChip {
    return when (codigo) {
        "1" -> LineaCdmxChip("M L1", MetroL1Color, Color.White)
        "2" -> LineaCdmxChip("M L2", MetroL2Color, Color.White)
        "3" -> LineaCdmxChip("M L3", MetroL3Color, TintaOscuraCdmx)
        "4" -> LineaCdmxChip("M L4", MetroL4Color, TintaOscuraCdmx)
        "5" -> LineaCdmxChip("M L5", MetroL5Color, TintaOscuraCdmx)
        "6" -> LineaCdmxChip("M L6", MetroL6Color, Color.White)
        "7" -> LineaCdmxChip("M L7", MetroL7Color, Color.White)
        "8" -> LineaCdmxChip("M L8", MetroL8Color, Color.White)
        "9" -> LineaCdmxChip("M L9", MetroL9Color, Color.White)
        "A" -> LineaCdmxChip("M LA", MetroLAColor, Color.White)
        "B" -> LineaCdmxChip("M LB", MetroLBColor, Color.White)
        "12" -> LineaCdmxChip("M L12", MetroL12Color, TintaOscuraCdmx)
        else -> LineaCdmxChip("M L$codigo", MetroL2Color, Color.White)
    }
}

@Composable
fun TarjetaSenaletica(
    colorBarraLateral: Color,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = MaterialTheme.colorScheme.outline,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val forma = RoundedCornerShape(14.dp)
    val borde = BorderStroke(1.5.dp, borderColor)

    val cuerpo: @Composable () -> Unit = {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .fillMaxHeight()
                    .background(colorBarraLateral)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(contentPadding),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                content = content
            )
        }
    }

    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = modifier.fillMaxWidth(),
            shape = forma,
            color = containerColor,
            contentColor = MaterialTheme.colorScheme.onSurface,
            border = borde
        ) {
            cuerpo()
        }
    } else {
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = forma,
            color = containerColor,
            contentColor = MaterialTheme.colorScheme.onSurface,
            border = borde
        ) {
            cuerpo()
        }
    }
}
