package cl.mpaz.usuarios.controller;

import cl.mpaz.usuarios.dto.LoginRequest;
import cl.mpaz.usuarios.dto.MensajeResponse;
import cl.mpaz.usuarios.dto.RecuperarRequest;
import cl.mpaz.usuarios.dto.RecuperarResponse;
import cl.mpaz.usuarios.dto.RegistroRequest;
import cl.mpaz.usuarios.dto.RestablecerRequest;
import cl.mpaz.usuarios.dto.UsuarioResponse;
import cl.mpaz.usuarios.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticación", description = "Login, registro y recuperación de contraseña")
public class AuthController {

    private final UsuarioService usuarioService;

    public AuthController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @PostMapping("/login")
    @Operation(summary = "Inicia sesión", description = "Devuelve los datos del usuario o 401 si el correo o la contraseña no coinciden")
    public UsuarioResponse login(@Valid @RequestBody LoginRequest request) {
        return usuarioService.login(request);
    }

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registra un estudiante o apoderado", description = "409 si el correo ya existe, 403 si es un correo del personal")
    public UsuarioResponse registrar(@Valid @RequestBody RegistroRequest request) {
        return usuarioService.registrar(request);
    }

    @PostMapping("/recuperar")
    @Operation(summary = "Pide un código de recuperación", description = "Genera un código de 6 dígitos que vence en 10 minutos")
    public RecuperarResponse recuperar(@Valid @RequestBody RecuperarRequest request) {
        return usuarioService.solicitarCodigo(request);
    }

    @PostMapping("/restablecer")
    @Operation(summary = "Cambia la contraseña con el código", description = "400 si el código no es válido o ya venció")
    public MensajeResponse restablecer(@Valid @RequestBody RestablecerRequest request) {
        return usuarioService.restablecerPassword(request);
    }
}
