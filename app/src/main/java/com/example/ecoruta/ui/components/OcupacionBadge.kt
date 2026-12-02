package com.example.ecoruta.ui.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ecoruta.core.model.NivelOcupacion
import com.example.ecoruta.ui.theme.EcoRutaThemeTokens

@Composable
fun BadgeOcupacion(
    nivel: NivelOcupacion,
    modifier: Modifier = Modifier
) {
    val tokens = EcoRutaThemeTokens.colors
    val colorNivel = tokens.colorOcupacion(nivel)
    val fondo = if (tokens.esModoOscuro) {
        colorNivel.copy(alpha = 0.20f)
    } else {
        colorNivel.copy(alpha = 0.14f)
    }
    val textoColor = if (tokens.esModoOscuro) {
        colorNivel
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(6.dp),
        color = fondo,
        contentColor = textoColor,
        border = BorderStroke(1.25.dp, colorNivel)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(colorNivel)
            )
            Text(
                text = nivel.etiquetaMapa.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}
