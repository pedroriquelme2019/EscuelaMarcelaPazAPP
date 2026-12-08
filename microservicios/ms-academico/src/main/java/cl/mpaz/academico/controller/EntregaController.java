package cl.mpaz.academico.controller;

import cl.mpaz.academico.dto.CalificacionRequest;
import cl.mpaz.academico.dto.EntregaDto;
import cl.mpaz.academico.service.EntregaService;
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
@RequestMapping("/api/entregas")
@Tag(name = "Entregas", description = "Tareas entregadas por los estudiantes y sus notas")
public class EntregaController {

    private final EntregaService entregaService;

    public EntregaController(EntregaService entregaService) {
        this.entregaService = entregaService;
    }

    @GetMapping
    @Operation(summary = "Lista las entregas", description = "Con ?email= solo las de ese estudiante; sin email todas")
    public List<EntregaDto> listar(@RequestParam(name = "email", required = false) String email) {
        return entregaService.listar(email);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtiene una entrega")
    public EntregaDto obtener(@PathVariable("id") Long id) {
        return entregaService.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registra una entrega", description = "409 si el estudiante ya había entregado esa tarea")
    public EntregaDto crear(@Valid @RequestBody EntregaDto request) {
        return entregaService.crear(request);
    }

    @PutMapping("/{id}/calificacion")
    @Operation(summary = "Califica una entrega", description = "Nota de 1.0 a 7.0 y observación opcional")
    public EntregaDto calificar(@PathVariable("id") Long id, @Valid @RequestBody CalificacionRequest request) {
        return entregaService.calificar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Devuelve (elimina) una entrega", description = "El estudiante puede volver a enviarla")
    public void eliminar(@PathVariable("id") Long id) {
        entregaService.eliminar(id);
    }
}
