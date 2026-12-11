package com.example.aplic_movil_didact.domain.validacion

import com.example.aplic_movil_didact.domain.model.Rol

/**
 * Validadores listos para cada campo de los formularios de la app.
 * Los ViewModels los usan; las pantallas solo muestran el mensaje que les llega.
 */
object Validaciones {

    val email = Validador(
        Requerido("El correo es requerido"),
        FormatoEmail("Ingresa un correo válido"),
        DominioInstitucional("Usa tu correo del colegio (${Rol.dominiosValidos()})")
    )

    val emailRegistro = Validador(
        Requerido("El correo es requerido"),
        FormatoEmail("Ingresa un correo válido"),
        DominioAutoRegistro(
            "Solo se registran estudiantes y apoderados (${Rol.dominiosAutoRegistro()}). " +
                "Las cuentas del personal las crea el administrador."
        )
    )

    val emailPupilo = Validador(
        Requerido("Ingresa el correo de tu pupilo"),
        FormatoEmail("Ingresa un correo válido"),
        EsDeRol(Rol.Estudiante, "El pupilo debe tener correo de estudiante (${Rol.Estudiante.dominio})")
    )

    val passwordLogin = Validador(
        Requerido("La contraseña es requerida"),
        LongitudMinima(6, "Mínimo 6 caracteres")
    )

    val passwordNueva = Validador(
        Requerido("La contraseña es requerida"),
        LongitudMinima(6, "Mínimo 6 caracteres"),
        LongitudMaxima(30, "Máximo 30 caracteres"),
        ConLetraYNumero("Debe tener al menos una letra y un número")
    )

    val nombre = Validador(
        Requerido("El nombre es requerido"),
        LongitudMinima(3, "Mínimo 3 caracteres"),
        LongitudMaxima(60, "Máximo 60 caracteres"),
        SoloLetras("Solo letras y espacios")
    )

    val telefono = Validador(TelefonoChileno("Formato válido: 9 1234 5678"))

    val curso = Validador(
        Requerido("El curso es requerido"),
        LongitudMaxima(30, "Máximo 30 caracteres")
    )

    val codigo = Validador(
        Requerido("Ingresa el código que te llegó"),
        CodigoNumerico(6, "El código tiene 6 números")
    )

    val nota = Validador(
        Requerido("Ingresa la nota"),
        NotaValida("Ingresa una nota entre 1.0 y 7.0 usando punto (ej: 5.8)")
    )

    val observacion = Validador(LongitudMaxima(300, "Máximo 300 caracteres"))

    val respuestaTarea = Validador(LongitudMaxima(2000, "Máximo 2000 caracteres"))

    val indicacionesInforme = Validador(LongitudMaxima(300, "Máximo 300 caracteres"))

    val contenidoInforme = Validador(
        Requerido("El informe no puede ir vacío"),
        LongitudMinima(20, "Escribe al menos 20 caracteres")
    )

    /** Se crea cada vez porque depende de la contraseña escrita en el otro campo. */
    fun confirmacion(password: String) = Validador(
        Requerido("Repite la contraseña"),
        IgualA({ password }, "Las contraseñas no coinciden")
    )
}
