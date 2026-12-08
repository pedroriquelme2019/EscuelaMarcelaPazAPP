package cl.mpaz.usuarios.controller;

import cl.mpaz.usuarios.dto.CambioPasswordRequest;
import cl.mpaz.usuarios.dto.MensajeResponse;
import cl.mpaz.usuarios.dto.UsuarioRequest;
import cl.mpaz.usuarios.dto.UsuarioResponse;
import cl.mpaz.usuarios.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
@Tag(name = "Usuarios", description = "CRUD de usuarios (administrador) y datos del perfil")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    @Operation(summary = "Lista los usuarios", description = "Opcional: ?rol=Estudiante|Apoderado|Docente|UTP|Administrador")
    public List<UsuarioResponse> listar(@RequestParam(name = "rol", required = false) String rol) {
        return usuarioService.listar(rol);
    }

    @GetMapping("/buscar")
    @Operation(summary = "Busca un usuario por correo")
    public UsuarioResponse buscarPorEmail(@RequestParam("email") String email) {
        return usuarioService.buscarPorEmail(email);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtiene un usuario por id")
    public UsuarioResponse obtener(@PathVariable("id") Long id) {
        return usuarioService.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crea un usuario de cualquier rol", description = "El rol tiene que calzar con el dominio del correo")
    public UsuarioResponse crear(@Valid @RequestBody UsuarioRequest request) {
        return usuarioService.crear(request);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualiza un usuario", description = "Si la contraseña viene vacía se mantiene la actual")
    public UsuarioResponse actualizar(@PathVariable("id") Long id, @Valid @RequestBody UsuarioRequest request) {
        return usuarioService.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Elimina un usuario")
    public void eliminar(@PathVariable("id") Long id) {
        usuarioService.eliminar(id);
    }

    @PutMapping("/{id}/password")
    @Operation(summary = "Cambia la contraseña", description = "Pide la contraseña actual; 401 si no coincide")
    public MensajeResponse cambiarPassword(@PathVariable("id") Long id, @Valid @RequestBody CambioPasswordRequest request) {
        return usuarioService.cambiarPassword(id, request);
    }
}
