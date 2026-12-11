package com.example.aplic_movil_didact.ui.screens

<<<<<<< HEAD
=======
<<<<<<< HEAD
>>>>>>> fdc0e4a06338fd67955b9bfdbe13db134ed79c30
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
<<<<<<< HEAD
=======
=======
import androidx.compose.foundation.layout.*
>>>>>>> 97dda63e879ec39c2da64eae190423bd17401d61
>>>>>>> fdc0e4a06338fd67955b9bfdbe13db134ed79c30
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.AccountCircle
<<<<<<< HEAD
=======
<<<<<<< HEAD
>>>>>>> fdc0e4a06338fd67955b9bfdbe13db134ed79c30
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
<<<<<<< HEAD
=======
=======
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
>>>>>>> 97dda63e879ec39c2da64eae190423bd17401d61
>>>>>>> fdc0e4a06338fd67955b9bfdbe13db134ed79c30
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.aplic_movil_didact.BuildConfig
import com.example.aplic_movil_didact.domain.model.Usuario
import com.example.aplic_movil_didact.ui.components.AvatarUsuario
import com.example.aplic_movil_didact.ui.components.ConfirmarCerrarSesionDialog
import com.example.aplic_movil_didact.ui.components.LogoMpaz
import com.example.aplic_movil_didact.utils.formatoFecha

/** Ajustes: cuenta, editar perfil, estado de los microservicios y cerrar sesión. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    usuario: Usuario,
    sincronizando: Boolean,
    ultimaSincronizacion: Long?,
    usuariosEnLinea: Boolean?,
    academicoEnLinea: Boolean?,
    onSincronizar: () -> Unit,
    onEditarPerfil: () -> Unit,
    onCerrarSesion: () -> Unit
) {
    var confirmarSalida by remember { mutableStateOf(false) }

    Scaffold(topBar = { TopAppBar(title = { Text("Ajustes") }) }) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Cuenta (cada tipo de usuario se describe distinto: polimorfismo)
            ElevatedCard(onClick = onEditarPerfil, modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    AvatarUsuario(usuario.iniciales(), usuario.fotoPath, tamano = 56.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(usuario.nombre, style = MaterialTheme.typography.titleMedium)
                        Text(usuario.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(usuario.descripcionCorta(), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    }
                    Icon(Icons.Filled.ChevronRight, contentDescription = null)
                }
            }
            OutlinedButton(onClick = onEditarPerfil, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.AccountCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Editar perfil, foto y contraseña")
            }

            // Estado de la conexión con los microservicios propios
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Conexión con el servidor", style = MaterialTheme.typography.titleMedium)
                    EstadoServicio("ms-usuarios (8081)", usuariosEnLinea)
                    EstadoServicio("ms-academico (8082)", academicoEnLinea)
                    Text(
                        ultimaSincronizacion?.let { "Última sincronización: ${formatoFecha(it)}" } ?: "Aún no se sincroniza",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FilledTonalButton(onClick = onSincronizar, enabled = !sincronizando, modifier = Modifier.fillMaxWidth()) {
                        if (sincronizando) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Filled.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Sincronizar ahora")
                    }
                    Text(
                        "La app guarda todo en el teléfono (Room) y lo sincroniza con los microservicios cada 15 segundos.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                LogoMpaz(tamano = 40.dp)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "MPAZ PRO 2° · versión ${BuildConfig.VERSION_NAME}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            OutlinedButton(
                onClick = { confirmarSalida = true },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Cerrar sesión")
            }
        }
    }

    if (confirmarSalida) {
        ConfirmarCerrarSesionDialog(
            onConfirmar = {
                confirmarSalida = false
                onCerrarSesion()
            },
            onCancelar = { confirmarSalida = false }
        )
    }
}

@Composable
private fun EstadoServicio(nombre: String, enLinea: Boolean?) {
    val (icono: ImageVector, texto: String) = when (enLinea) {
        true -> Icons.Filled.Cloud to "En línea"
        false -> Icons.Filled.CloudOff to "Sin conexión"
        null -> Icons.Filled.Sync to "Revisando…"
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            icono,
            contentDescription = null,
            tint = when (enLinea) {
                true -> MaterialTheme.colorScheme.tertiary
                false -> MaterialTheme.colorScheme.error
                null -> MaterialTheme.colorScheme.onSurfaceVariant
            },
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(nombre, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Text(texto, style = MaterialTheme.typography.labelMedium)
    }
}
