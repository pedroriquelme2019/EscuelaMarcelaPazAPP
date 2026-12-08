package com.example.aplic_movil_didact.ui.components

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.example.aplic_movil_didact.device.CamaraUtils

/**
 * Prepara todo para sacar una foto y devuelve la función que hay que llamar desde un botón.
 * Flujo seguro:
 * 1) Si falta el permiso CAMERA se pide (si lo niegan se avisa con onPermiso(false)).
 * 2) Se crea un archivo en la carpeta privada de la app y se abre la cámara con su Uri de FileProvider.
 * 3) Si la foto salió bien se entrega la ruta; si se canceló se borra el archivo vacío.
 */
@Composable
fun rememberTomarFoto(
    prefijo: String,
    onFoto: (String) -> Unit,
    onPermiso: (Boolean) -> Unit
): () -> Unit {
    val context = LocalContext.current
    val onFotoActual by rememberUpdatedState(onFoto)
    val onPermisoActual by rememberUpdatedState(onPermiso)
    var rutaPendiente by rememberSaveable { mutableStateOf<String?>(null) }

    val camara = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { exito ->
        val ruta = rutaPendiente
        if (exito && ruta != null) onFotoActual(ruta) else CamaraUtils.borrar(ruta)
        rutaPendiente = null
    }

    val abrirCamara: () -> Unit = {
        val (archivo, uri) = CamaraUtils.crearArchivoFoto(context, prefijo)
        rutaPendiente = archivo.absolutePath
        try {
            camara.launch(uri)
        } catch (e: ActivityNotFoundException) {
            CamaraUtils.borrar(archivo.absolutePath)
            rutaPendiente = null
        }
    }

    val permiso = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
        onPermisoActual(concedido)
        if (concedido) abrirCamara()
    }

    return {
        val yaTiene = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED
        if (yaTiene) {
            onPermisoActual(true)
            abrirCamara()
        } else {
            permiso.launch(Manifest.permission.CAMERA)
        }
    }
}
