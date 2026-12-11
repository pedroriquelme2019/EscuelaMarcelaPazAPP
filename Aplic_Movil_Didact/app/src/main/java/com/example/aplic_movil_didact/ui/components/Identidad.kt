package com.example.aplic_movil_didact.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.aplic_movil_didact.R
import com.example.aplic_movil_didact.device.CamaraUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Logo propio del equipo (vector en res/drawable/logo_mpaz.xml). */
@Composable
fun LogoMpaz(modifier: Modifier = Modifier, tamano: Dp = 96.dp) {
    Image(
        painter = painterResource(R.drawable.logo_mpaz),
        contentDescription = "Logo MPAZ PRO",
        modifier = modifier.size(tamano)
    )
}

/** Carga la foto guardada en el teléfono sin trabar la pantalla (en un hilo de fondo). */
@Composable
private fun cargarFoto(ruta: String?, ladoMaximo: Int): ImageBitmap? {
    val foto by produceState<ImageBitmap?>(initialValue = null, ruta) {
        value = withContext(Dispatchers.IO) { CamaraUtils.cargarMiniatura(ruta, ladoMaximo)?.asImageBitmap() }
    }
    return foto
}

/** Foto de perfil redonda; si no hay foto, muestra las iniciales. */
@Composable
fun AvatarUsuario(
    iniciales: String,
    fotoPath: String?,
    modifier: Modifier = Modifier,
    tamano: Dp = 48.dp
) {
    val foto = cargarFoto(fotoPath, 400)
    Box(
        modifier = modifier
            .size(tamano)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer)
            .border(2.dp, MaterialTheme.colorScheme.secondary, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (foto != null) {
            Image(
                bitmap = foto,
                contentDescription = "Foto de perfil",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                iniciales,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                fontWeight = FontWeight.ExtraBold,
                fontSize = (tamano.value * 0.38f).sp
            )
        }
    }
}

/** Vista previa de una foto tomada con la cámara (ej: foto del cuaderno). */
@Composable
fun FotoMiniatura(ruta: String, modifier: Modifier = Modifier) {
    val foto = cargarFoto(ruta, 900)
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        if (foto != null) {
            Image(
                bitmap = foto,
                contentDescription = "Foto adjunta",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text("Cargando foto…", style = MaterialTheme.typography.labelSmall)
        }
    }
}
