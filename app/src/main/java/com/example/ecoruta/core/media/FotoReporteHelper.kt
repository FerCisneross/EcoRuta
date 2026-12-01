package com.example.ecoruta.core.media

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max

class FotoReporteHelper(context: Context) {

    private val appContext = context.applicationContext

    fun crearUriTemporalCamara(): Uri {
        val directorio = obtenerDirectorioFotos()
        val archivo = File(directorio, "captura_${System.currentTimeMillis()}.jpg")
        return FileProvider.getUriForFile(
            appContext,
            "${appContext.packageName}.fileprovider",
            archivo
        )
    }

    suspend fun comprimirImagenEnCache(
        origenUri: Uri,
        reporteId: String
    ): Result<Uri> = withContext(Dispatchers.IO) {
        runCatching {
            val boundsOptions = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
            appContext.contentResolver.openInputStream(origenUri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOptions)
            } ?: error("No se pudo abrir la imagen seleccionada.")

            val anchoOriginal = boundsOptions.outWidth
            val altoOriginal = boundsOptions.outHeight
            if (anchoOriginal <= 0 || altoOriginal <= 0) {
                error("La imagen seleccionada no es válida.")
            }

            val sampleSize = calcularInSampleSize(
                ancho = anchoOriginal,
                alto = altoOriginal,
                ladoMaximo = LADO_MAXIMO_PX
            )
            val decodeOptions = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
            }
            val bitmapDecodificado = appContext.contentResolver.openInputStream(origenUri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOptions)
            } ?: error("No se pudo decodificar la imagen.")

            val rotacionGrados = leerRotacionExif(origenUri)
            val bitmapFinal = transformarBitmap(bitmapDecodificado, rotacionGrados)
            if (bitmapFinal !== bitmapDecodificado) {
                bitmapDecodificado.recycle()
            }

            val archivoDestino = File(
                obtenerDirectorioFotos(),
                "reporte_${reporteId}_${System.currentTimeMillis()}.jpg"
            )
            FileOutputStream(archivoDestino).use { salida ->
                val guardado = bitmapFinal.compress(
                    Bitmap.CompressFormat.JPEG,
                    CALIDAD_JPEG,
                    salida
                )
                if (!guardado) {
                    error("No se pudo guardar la imagen comprimida.")
                }
            }
            bitmapFinal.recycle()

            Uri.fromFile(archivoDestino)
        }
    }

    private fun obtenerDirectorioFotos(): File =
        File(appContext.cacheDir, DIRECTORIO_CACHE_FOTOS).apply { mkdirs() }

    private fun calcularInSampleSize(ancho: Int, alto: Int, ladoMaximo: Int): Int {
        var sample = 1
        var ladoMayor = max(ancho, alto)
        while (ladoMayor / 2 >= ladoMaximo) {
            sample *= 2
            ladoMayor /= 2
        }
        return sample
    }

    private fun leerRotacionExif(uri: Uri): Float {
        return runCatching {
            appContext.contentResolver.openInputStream(uri)?.use { stream ->
                val exif = ExifInterface(stream)
                when (
                    exif.getAttributeInt(
                        ExifInterface.TAG_ORIENTATION,
                        ExifInterface.ORIENTATION_NORMAL
                    )
                ) {
                    ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                    ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                    ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                    else -> 0f
                }
            } ?: 0f
        }.getOrDefault(0f)
    }

    private fun transformarBitmap(origen: Bitmap, rotacionGrados: Float): Bitmap {
        val ladoMayor = max(origen.width, origen.height)
        val factorEscala = if (ladoMayor > LADO_MAXIMO_PX) {
            LADO_MAXIMO_PX.toFloat() / ladoMayor.toFloat()
        } else {
            1f
        }

        if (rotacionGrados == 0f && factorEscala >= 1f) {
            return origen
        }

        val matrix = Matrix().apply {
            if (factorEscala < 1f) {
                postScale(factorEscala, factorEscala)
            }
            if (rotacionGrados != 0f) {
                postRotate(rotacionGrados)
            }
        }
        return Bitmap.createBitmap(
            origen,
            0,
            0,
            origen.width,
            origen.height,
            matrix,
            true
        )
    }

    companion object {
        private const val DIRECTORIO_CACHE_FOTOS = "reportes_fotos"
        private const val LADO_MAXIMO_PX = 1080
        private const val CALIDAD_JPEG = 75
    }
}
