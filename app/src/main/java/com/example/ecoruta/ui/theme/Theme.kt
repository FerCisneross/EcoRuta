package com.example.ecoruta.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.example.ecoruta.core.model.NivelOcupacion

@Immutable
data class EcoRutaExtendedColors(
    val esModoOscuro: Boolean,
    val ocupacionVacio: Color,
    val ocupacionNormal: Color,
    val ocupacionLleno: Color,
    val ocupacionMuyLleno: Color,
    val cenefaFondo: Color,
    val cenefaBorde: Color,
    val cenefaAcento: Color
) {
    fun colorOcupacion(nivel: NivelOcupacion): Color = when (nivel) {
        NivelOcupacion.VACIO -> ocupacionVacio
        NivelOcupacion.NORMAL -> ocupacionNormal
        NivelOcupacion.LLENO -> ocupacionLleno
        NivelOcupacion.MUY_LLENO -> ocupacionMuyLleno
    }

    fun textoSobreOcupacion(nivel: NivelOcupacion): Color = when (nivel) {
        NivelOcupacion.VACIO -> if (esModoOscuro) TintaOscuraCdmx else Color.White
        NivelOcupacion.NORMAL -> TintaOscuraCdmx
        NivelOcupacion.LLENO -> if (esModoOscuro) TintaOscuraCdmx else Color.White
        NivelOcupacion.MUY_LLENO -> Color.White
    }
}

private val LightExtendedColors = EcoRutaExtendedColors(
    esModoOscuro = false,
    ocupacionVacio = OcupacionVacioClaro,
    ocupacionNormal = OcupacionNormalClaro,
    ocupacionLleno = OcupacionLlenoClaro,
    ocupacionMuyLleno = OcupacionMuyLlenoClaro,
    cenefaFondo = CenefaClaroFondo,
    cenefaBorde = CdmxClaroOutline,
    cenefaAcento = CenefaClaroAcento
)

private val DarkExtendedColors = EcoRutaExtendedColors(
    esModoOscuro = true,
    ocupacionVacio = OcupacionVacioOscuro,
    ocupacionNormal = OcupacionNormalOscuro,
    ocupacionLleno = OcupacionLlenoOscuro,
    ocupacionMuyLleno = OcupacionMuyLlenoOscuro,
    cenefaFondo = CenefaOscuroFondo,
    cenefaBorde = CenefaOscuroBorde,
    cenefaAcento = CenefaOscuroAcento
)

val LocalEcoRutaColors = staticCompositionLocalOf { LightExtendedColors }

private val DarkColorScheme = darkColorScheme(
    primary = CdmxOscuroPrimary,
    onPrimary = Color.White,
    primaryContainer = CdmxOscuroPrimaryContainer,
    onPrimaryContainer = CdmxOscuroOnPrimaryContainer,
    secondary = CdmxOscuroSecondary,
    onSecondary = Color.White,
    secondaryContainer = CdmxOscuroSecondaryContainer,
    onSecondaryContainer = CdmxOscuroOnSecondaryContainer,
    tertiary = CdmxOscuroTertiary,
    onTertiary = TintaOscuraCdmx,
    tertiaryContainer = CdmxOscuroTertiaryContainer,
    onTertiaryContainer = CdmxOscuroOnTertiaryContainer,
    background = CdmxOscuroBackground,
    onBackground = CdmxOscuroOnBackground,
    surface = CdmxOscuroSurface,
    onSurface = CdmxOscuroOnBackground,
    surfaceVariant = CdmxOscuroSurfaceVariant,
    onSurfaceVariant = CdmxOscuroOnSurfaceVariant,
    surfaceContainerLowest = CdmxOscuroBackground,
    surfaceContainerLow = CdmxOscuroSurfaceLow,
    surfaceContainer = CdmxOscuroSurface,
    surfaceContainerHigh = CdmxOscuroSurfaceVariant,
    surfaceContainerHighest = CdmxOscuroSurfaceHigh,
    outline = CdmxOscuroOutline,
    outlineVariant = CdmxOscuroOutlineVariant,
    error = CdmxOscuroError,
    onError = Color.White,
    errorContainer = CdmxOscuroErrorContainer,
    onErrorContainer = CdmxOscuroOnErrorContainer
)

private val LightColorScheme = lightColorScheme(
    primary = CdmxClaroPrimary,
    onPrimary = Color.White,
    primaryContainer = CdmxClaroPrimaryContainer,
    onPrimaryContainer = CdmxClaroOnPrimaryContainer,
    secondary = CdmxClaroSecondary,
    onSecondary = Color.White,
    secondaryContainer = CdmxClaroSecondaryContainer,
    onSecondaryContainer = CdmxClaroOnSecondaryContainer,
    tertiary = CdmxClaroTertiary,
    onTertiary = Color.White,
    tertiaryContainer = CdmxClaroTertiaryContainer,
    onTertiaryContainer = CdmxClaroOnTertiaryContainer,
    background = CdmxClaroBackground,
    onBackground = CdmxClaroOnBackground,
    surface = CdmxClaroSurface,
    onSurface = CdmxClaroOnBackground,
    surfaceVariant = CdmxClaroSurfaceVariant,
    onSurfaceVariant = CdmxClaroOnSurfaceVariant,
    surfaceContainerLowest = CdmxClaroSurface,
    surfaceContainerLow = CdmxClaroSurfaceLow,
    surfaceContainer = CdmxClaroSurface,
    surfaceContainerHigh = CdmxClaroSurfaceVariant,
    surfaceContainerHighest = CdmxClaroSurfaceHigh,
    outline = CdmxClaroOutline,
    outlineVariant = CdmxClaroOutlineVariant,
    error = CdmxClaroError,
    onError = Color.White,
    errorContainer = CdmxClaroErrorContainer,
    onErrorContainer = CdmxClaroOnErrorContainer
)

object EcoRutaThemeTokens {
    val colors: EcoRutaExtendedColors
        @Composable get() = LocalEcoRutaColors.current
}

@Composable
fun EcoRutaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalEcoRutaColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
