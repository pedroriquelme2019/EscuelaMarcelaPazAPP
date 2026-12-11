package com.example.aplic_movil_didact.device

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File

/**
 * RECURSO NATIVO 1: cámara.
 * Las fotos se guardan en la carpeta PRIVADA de la app (filesDir/fotos): ninguna otra app
 * las puede leer. A la app de cámara se le pasa una Uri temporal de FileProvider (nunca una
 * ruta file://), que es la forma segura que exige Android.
 */
object CamaraUtils {

    fun crearArchivoFoto(context: Context, prefijo: String): Pair<File, Uri> {
        val carpeta = File(context.filesDir, "fotos").apply { mkdirs() }
        val archivo = File(carpeta, "${prefijo}_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", archivo)
        return archivo to uri
    }

    /** Carga una versión chica de la foto (para no gastar memoria) y la endereza según el EXIF. */
    fun cargarMiniatura(ruta: String?, ladoMaximo: Int = 600): Bitmap? {
        if (ruta.isNullOrBlank()) return null
        val archivo = File(ruta)
        if (!archivo.exists() || archivo.length() == 0L) return null

        val medidas = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(ruta, medidas)
        var escala = 1
        while (medidas.outWidth / escala > ladoMaximo || medidas.outHeight / escala > ladoMaximo) escala *= 2

        val bitmap = BitmapFactory.decodeFile(ruta, BitmapFactory.Options().apply { inSampleSize = escala }) ?: return null
        val grados = try {
            when (ExifInterface(ruta).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
        } catch (e: Exception) {
            0f
        }
        if (grados == 0f) return bitmap
        val matriz = Matrix().apply { postRotate(grados) }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matriz, true)
    }

    fun borrar(ruta: String?) {
        if (ruta.isNullOrBlank()) return
        runCatching { File(ruta).delete() }
    }
}
