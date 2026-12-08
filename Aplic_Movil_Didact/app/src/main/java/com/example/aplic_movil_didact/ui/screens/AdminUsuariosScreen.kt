package com.example.aplic_movil_didact.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.Class
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.aplic_movil_didact.data.local.entity.UsuarioEntity
import com.example.aplic_movil_didact.di.AppViewModelProvider
import com.example.aplic_movil_didact.domain.model.Rol
import com.example.aplic_movil_didact.ui.components.AvatarUsuario
import com.example.aplic_movil_didact.ui.components.CampoTexto
import com.example.aplic_movil_didact.ui.components.ConfirmarDialog
import com.example.aplic_movil_didact.ui.components.EstadoChip
import com.example.aplic_movil_didact.ui.components.EstadoVacio
import com.example.aplic_movil_didact.viewmodels.AdminUiState
import com.example.aplic_movil_didact.viewmodels.AdminUsuariosViewModel

/** Rol Administrador: CRUD de usuarios contra el microservicio ms-usuarios. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminUsuariosScreen(
    onRefrescar: () -> Unit,
    vm: AdminUsuariosViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val estado by vm.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(estado.mensaje) {
        estado.mensaje?.let {
            snackbar.showSnackbar(it)
            vm.mensajeMostrado()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Usuarios de la escuela")
                        Text("${estado.usuarios.size} cuentas", style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                actions = { IconButton(onClick = onRefrescar) { Icon(Icons.Filled.Refresh, contentDescription = "Actualizar") } }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = vm::abrirNuevo,
                icon = { Icon(Icons.Filled.PersonAdd, contentDescription = null) },
                text = { Text("Nuevo usuario") }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize().padding(innerPadding)
        ) {
            item(key = "buscar") {
                CampoTexto(
                    valor = estado.busqueda,
                    onCambio = vm::onBusquedaChange,
                    etiqueta = "Buscar por nombre o correo",
                    icono = Icons.Filled.Search
                )
            }
            item(key = "filtros") {
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = estado.filtroRol == null, onClick = { vm.cambiarFiltro(null) }, label = { Text("Todos") })
                    Rol.todos().forEach { rol ->
                        FilterChip(
                            selected = estado.filtroRol == rol,
                            onClick = { vm.cambiarFiltro(rol) },
                            label = { Text("${rol.nombre} (${estado.cantidad(rol)})") }
                        )
                    }
                }
            }
            if (estado.visibles.isEmpty()) {
                item(key = "vacio") { EstadoVacio(Icons.Filled.Group, "Sin resultados", "Prueba con otro filtro o búsqueda") }
            }
            items(estado.visibles, key = { it.email }) { usuario ->
                UsuarioCard(
                    usuario = usuario,
                    esPropio = usuario.email == estado.emailPropio,
                    modifier = Modifier.animateItem(),
                    onEditar = { vm.abrirEdicion(usuario) },
                    onEliminar = { vm.pedirEliminar(usuario) }
                )
            }
        }
    }

    if (estado.form != null) FormUsuarioDialog(estado, vm)
    estado.usuarioAEliminar?.let { u ->
        ConfirmarDialog(
            titulo = "Eliminar usuario",
            mensaje = "Se eliminará la cuenta de ${u.nombre} (${u.email}) del servidor. Esta acción no se puede deshacer.",
            textoConfirmar = "Eliminar",
            icono = Icons.Filled.Delete,
            onConfirmar = vm::confirmarEliminar,
            onCancelar = vm::cancelarEliminar
        )
    }
}

@Composable
private fun UsuarioCard(
    usuario: UsuarioEntity,
    esPropio: Boolean,
    modifier: Modifier = Modifier,
    onEditar: () -> Unit,
    onEliminar: () -> Unit
) {
    ElevatedCard(modifier = modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            val iniciales = usuario.nombre.split(" ").filter { it.isNotBlank() }.take(2).joinToString("") { it.first().uppercase() }
            AvatarUsuario(iniciales.ifBlank { "?" }, usuario.fotoPath)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(usuario.nombre, style = MaterialTheme.typography.titleSmall)
                Text(usuario.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    EstadoChip(usuario.rol, MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer)
                    if (esPropio) EstadoChip("Tú", MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer)
                }
            }
            IconButton(onClick = onEditar) { Icon(Icons.Filled.Edit, contentDescription = "Editar") }
            if (!esPropio) {
                IconButton(onClick = onEliminar) {
                    Icon(Icons.Filled.Delete, contentDescription = "Eliminar", tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
private fun FormUsuarioDialog(estado: AdminUiState, vm: AdminUsuariosViewModel) {
    val form = estado.form ?: return
    AlertDialog(
        onDismissRequest = vm::cerrarForm,
        title = { Text(if (form.esNuevo) "Nuevo usuario" else "Editar usuario") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text("Rol", style = MaterialTheme.typography.labelLarge)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Rol.todos().forEach { rol ->
                        FilterChip(selected = form.rol == rol, onClick = { vm.onRolChange(rol) }, label = { Text(rol.nombre) })
                    }
                }
                CampoTexto(
                    valor = form.nombre, onCambio = vm::onNombreChange, etiqueta = "Nombre completo",
                    icono = Icons.Filled.Person, error = form.nombreError, capitalizacion = KeyboardCapitalization.Words
                )
                CampoTexto(
                    valor = form.email, onCambio = vm::onEmailChange, etiqueta = "Correo",
                    icono = Icons.Filled.Email, error = form.emailError, ayuda = "Debe terminar en ${form.rol.dominio}",
                    teclado = KeyboardType.Email
                )
                CampoTexto(
                    valor = form.telefono, onCambio = vm::onTelefonoChange, etiqueta = "Teléfono (opcional)",
                    icono = Icons.Filled.Phone, error = form.telefonoError, teclado = KeyboardType.Phone
                )
                AnimatedVisibility(visible = form.necesitaCurso) {
                    CampoTexto(valor = form.curso, onCambio = vm::onCursoChange, etiqueta = "Curso", icono = Icons.Filled.Class, error = form.cursoError)
                }
                AnimatedVisibility(visible = form.necesitaPupilo) {
                    CampoTexto(
                        valor = form.emailPupilo, onCambio = vm::onEmailPupiloChange, etiqueta = "Correo del pupilo",
                        icono = Icons.Filled.ChildCare, error = form.emailPupiloError, teclado = KeyboardType.Email
                    )
                }
                CampoTexto(
                    valor = form.password,
                    onCambio = vm::onPasswordChange,
                    etiqueta = if (form.esNuevo) "Contraseña inicial" else "Nueva contraseña (opcional)",
                    icono = Icons.Filled.Lock,
                    error = form.passwordError,
                    ayuda = if (form.esNuevo) null else "Déjala vacía para no cambiarla",
                    esPassword = true,
                    teclado = KeyboardType.Password
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Badge, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(form.rol.descripcion, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        },
        confirmButton = { Button(onClick = vm::guardar, enabled = !estado.guardando) { Text(if (form.esNuevo) "Crear" else "Guardar") } },
        dismissButton = { TextButton(onClick = vm::cerrarForm) { Text("Cancelar") } }
    )
}
