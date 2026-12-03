package com.example.ecoruta.core.media

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import android.util.Base64
import androidx.core.content.FileProvider
import androidx.core.graphics.scale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.InputStream
import kotlin.math.max
import kotlin.math.roundToInt

data class FotoProcesada(
    val uriLocal: Uri,
    val dataUriBase64: String,
    val tamanoBytes: Int
)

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

    suspend fun comprimirYCodificarBase64(
        origenUri: Uri,
        reporteId: String
    ): Result<FotoProcesada> = withContext(Dispatchers.IO) {
        runCatching {
            val bitmapPreparado = decodificarYEscalarBitmap(origenUri)

            val bytesComprimidos = try {
                comprimirBajoLimiteBytes(bitmapPreparado)
            } finally {
                if (!bitmapPreparado.isRecycled) {
                    bitmapPreparado.recycle()
                }
            }

            if (bytesComprimidos.size >= MAX_BYTES_FOTO) {
                error("La imagen comprimida supera el límite de 120 KB.")
            }

            val archivoDestino = File(
                obtenerDirectorioFotos(),
                "reporte_${reporteId}_${System.currentTimeMillis()}.jpg"
            )
            archivoDestino.writeBytes(bytesComprimidos)

            val base64 = Base64.encodeToString(bytesComprimidos, Base64.NO_WRAP)
            val dataUri = "$PREFIJO_DATA_URI_JPEG$base64"

            FotoProcesada(
                uriLocal = Uri.fromFile(archivoDestino),
                dataUriBase64 = dataUri,
                tamanoBytes = bytesComprimidos.size
            )
        }
    }

    private fun decodificarYEscalarBitmap(origenUri: Uri): Bitmap {
        val boundsOptions = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }
        val boundsStream = abrirStream(origenUri)
            ?: error("No se pudo abrir la imagen seleccionada.")
        boundsStream.use { stream ->
            BitmapFactory.decodeStream(stream, null, boundsOptions)
        }

        val anchoOriginal = boundsOptions.outWidth
        val altoOriginal = boundsOptions.outHeight

        if (anchoOriginal > 0 && altoOriginal > 0) {
            val sampleSize = calcularInSampleSize(
                ancho = anchoOriginal,
                alto = altoOriginal,
                ladoMaximo = LADO_MAXIMO_PX
            )
            val decodeOptions = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
            }
            val bitmapDecodificado = abrirStream(origenUri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOptions)
            }
            if (bitmapDecodificado != null) {
                val rotacionGrados = leerRotacionExif(origenUri)
                val bitmapFinal = transformarBitmap(bitmapDecodificado, rotacionGrados)
                if (bitmapFinal !== bitmapDecodificado) {
                    bitmapDecodificado.recycle()
                }
                return bitmapFinal
            }
        }

        // Respaldo con ImageDecoder (API 28+) para formatos como HEIF/HEIC o URIs especiales
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(appContext.contentResolver, origenUri)
            val bitmapDecodificado = ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                val ancho = info.size.width
                val alto = info.size.height
                val ladoMayor = max(ancho, alto)
                if (ladoMayor > LADO_MAXIMO_PX) {
                    val escala = LADO_MAXIMO_PX.toFloat() / ladoMayor.toFloat()
                    decoder.setTargetSize(
                        (ancho * escala).roundToInt().coerceAtLeast(1),
                        (alto * escala).roundToInt().coerceAtLeast(1)
                    )
                }
            }
            return bitmapDecodificado
        }

        error("La imagen seleccionada no es válida o no se pudo decodificar.")
    }

    private fun abrirStream(uri: Uri): InputStream? {
        return runCatching {
            appContext.contentResolver.openInputStream(uri)
        }.getOrNull() ?: if (uri.scheme == "file" && !uri.path.isNullOrBlank()) {
            runCatching { File(uri.path!!).inputStream() }.getOrNull()
        } else {
            null
        }
    }

    private fun comprimirBajoLimiteBytes(bitmapInicial: Bitmap): ByteArray {
        var bitmapTrabajo = bitmapInicial
        var calidad = CALIDAD_JPEG_INICIAL
        var bytes = comprimirBitmapAJpeg(bitmapTrabajo, calidad)

        while (bytes.size >= MAX_BYTES_FOTO && calidad > CALIDAD_JPEG_MINIMA) {
            calidad = (calidad - 10).coerceAtLeast(CALIDAD_JPEG_MINIMA)
            bytes = comprimirBitmapAJpeg(bitmapTrabajo, calidad)
        }

        while (bytes.size >= MAX_BYTES_FOTO && max(bitmapTrabajo.width, bitmapTrabajo.height) > LADO_MINIMO_FALLBACK_PX) {
            val nuevoAncho = (bitmapTrabajo.width * 0.8f).roundToInt().coerceAtLeast(1)
            val nuevoAlto = (bitmapTrabajo.height * 0.8f).roundToInt().coerceAtLeast(1)
            val escalado = bitmapTrabajo.scale(nuevoAncho, nuevoAlto)
            if (bitmapTrabajo !== bitmapInicial && !bitmapTrabajo.isRecycled) {
                bitmapTrabajo.recycle()
            }
            bitmapTrabajo = escalado
            bytes = comprimirBitmapAJpeg(bitmapTrabajo, CALIDAD_FALLBACK_ESCALA)
        }

        if (bitmapTrabajo !== bitmapInicial && !bitmapTrabajo.isRecycled) {
            bitmapTrabajo.recycle()
        }

        return bytes
    }

    private fun comprimirBitmapAJpeg(bitmap: Bitmap, calidad: Int): ByteArray {
        val salida = ByteArrayOutputStream()
        val ok = bitmap.compress(Bitmap.CompressFormat.JPEG, calidad, salida)
        if (!ok) {
            error("No se pudo comprimir la imagen en formato JPEG.")
        }
        return salida.toByteArray()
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
            abrirStream(uri)?.use { stream ->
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
        const val PREFIJO_DATA_URI_JPEG = "data:image/jpeg;base64,"
        private const val DIRECTORIO_CACHE_FOTOS = "reportes_fotos"
        private const val LADO_MAXIMO_PX = 640
        private const val LADO_MINIMO_FALLBACK_PX = 256
        private const val CALIDAD_JPEG_INICIAL = 55
        private const val CALIDAD_JPEG_MINIMA = 25
        private const val CALIDAD_FALLBACK_ESCALA = 40
        private const val MAX_BYTES_FOTO = 120 * 1024
    }
}
