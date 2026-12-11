package com.example.aplic_movil_didact.di

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.aplic_movil_didact.MpazApp
import com.example.aplic_movil_didact.viewmodels.AdminUsuariosViewModel
import com.example.aplic_movil_didact.viewmodels.AsignaturaViewModel
import com.example.aplic_movil_didact.viewmodels.HomeViewModel
import com.example.aplic_movil_didact.viewmodels.InformesViewModel
import com.example.aplic_movil_didact.viewmodels.LoginViewModel
import com.example.aplic_movil_didact.viewmodels.MainViewModel
import com.example.aplic_movil_didact.viewmodels.NotasViewModel
import com.example.aplic_movil_didact.viewmodels.PerfilViewModel
import com.example.aplic_movil_didact.viewmodels.RecuperarViewModel
import com.example.aplic_movil_didact.viewmodels.RegistroViewModel
import com.example.aplic_movil_didact.viewmodels.RevisionViewModel
import com.example.aplic_movil_didact.viewmodels.TareaViewModel

/**
 * Fábrica de todos los ViewModels. En una pantalla se usa así:
 *   val vm: LoginViewModel = viewModel(factory = AppViewModelProvider.Factory)
 */
object AppViewModelProvider {
    val Factory: ViewModelProvider.Factory = viewModelFactory {
        initializer { LoginViewModel(contenedor().usuarioRepository, contenedor().vibrador) }
        initializer { RegistroViewModel(contenedor().usuarioRepository, contenedor().vibrador) }
        initializer { RecuperarViewModel(contenedor().usuarioRepository, contenedor().notificador, contenedor().vibrador) }
        initializer { PerfilViewModel(contenedor().sesion, contenedor().usuarioRepository, contenedor().vibrador) }
        initializer { MainViewModel(contenedor().sesion, contenedor().usuarioRepository, contenedor().academicoRepository) }
        initializer { HomeViewModel(contenedor().sesion, contenedor().academicoRepository, contenedor().feriadosRepository) }
        initializer { AsignaturaViewModel(contenedor().sesion, contenedor().academicoRepository, contenedor().usuarioRepository) }
        initializer {
            TareaViewModel(contenedor().sesion, contenedor().academicoRepository, contenedor().notificador, contenedor().vibrador)
        }
        initializer {
            RevisionViewModel(contenedor().sesion, contenedor().academicoRepository, contenedor().usuarioRepository, contenedor().vibrador)
        }
        initializer {
            InformesViewModel(contenedor().sesion, contenedor().academicoRepository, contenedor().usuarioRepository, contenedor().vibrador)
        }
        initializer {
            NotasViewModel(contenedor().sesion, contenedor().academicoRepository, contenedor().usuarioRepository, contenedor().notificador)
        }
        initializer { AdminUsuariosViewModel(contenedor().sesion, contenedor().usuarioRepository, contenedor().vibrador) }
    }
}

/** Saca el contenedor desde la Application (MpazApp). */
fun CreationExtras.contenedor(): AppContainer =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as MpazApp).contenedor
