package com.example.ecoruta.ui.components

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun ImagenReporte(
    fotoData: String?,
    modifier: Modifier = Modifier,
    contentDescription: String = "Foto del reporte",
    contentScale: ContentScale = ContentScale.Crop
) {
    if (fotoData.isNullOrBlank()) return

    val esBase64 = esImagenBase64(fotoData)
    if (esBase64) {
        val imagenDecodificada by produceState<ImageBitmap?>(
            initialValue = null,
            key1 = fotoData
        ) {
            value = withContext(Dispatchers.Default) {
                decodificarBase64AImageBitmap(fotoData)
            }
        }

        val bitmap = imagenDecodificada
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = contentDescription,
                contentScale = contentScale,
                modifier = modifier
            )
        } else {
            Box(
                modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant)
            )
        }
    } else {
        AsyncImage(
            model = fotoData,
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier
        )
    }
}

private fun esImagenBase64(fotoData: String): Boolean {
    val limpia = fotoData.trim()
    if (limpia.startsWith("data:image/", ignoreCase = true) && ";base64," in limpia) {
        return true
    }
    return !limpia.contains("://") && !limpia.startsWith("/")
}

private fun decodificarBase64AImageBitmap(fotoData: String): ImageBitmap? {
    return runCatching {
        val contenidoBase64 = fotoData.trim().substringAfter(";base64,", fotoData.trim())
        val bytes = Base64.decode(contenidoBase64, Base64.DEFAULT)
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
    }.getOrNull()
}
