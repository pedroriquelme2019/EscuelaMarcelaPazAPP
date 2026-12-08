package cl.mpaz.academico.controller;

import cl.mpaz.academico.dto.AsignaturaDto;
import cl.mpaz.academico.dto.EstadoRequest;
import cl.mpaz.academico.dto.UnidadDto;
import cl.mpaz.academico.service.ContenidoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
@Tag(name = "Contenido", description = "Asignaturas y unidades (UTP las habilita o deshabilita)")
public class ContenidoController {

    private final ContenidoService contenidoService;

    public ContenidoController(ContenidoService contenidoService) {
        this.contenidoService = contenidoService;
    }

    @GetMapping("/asignaturas")
    @Operation(summary = "Lista todas las asignaturas")
    public List<AsignaturaDto> asignaturas() {
        return contenidoService.listarAsignaturas();
    }

    @GetMapping("/asignaturas/{id}")
    @Operation(summary = "Obtiene una asignatura")
    public AsignaturaDto asignatura(@PathVariable("id") Integer id) {
        return contenidoService.obtenerAsignatura(id);
    }

    @PutMapping("/asignaturas/{id}/estado")
    @Operation(summary = "Habilita o deshabilita una asignatura")
    public AsignaturaDto cambiarEstadoAsignatura(@PathVariable("id") Integer id, @Valid @RequestBody EstadoRequest request) {
        return contenidoService.cambiarEstadoAsignatura(id, request.habilitada());
    }

    @GetMapping("/unidades")
    @Operation(summary = "Lista las unidades", description = "Opcional: ?asignaturaId=2 para ver solo las de una asignatura")
    public List<UnidadDto> unidades(@RequestParam(name = "asignaturaId", required = false) Integer asignaturaId) {
        return contenidoService.listarUnidades(asignaturaId);
    }

    @PutMapping("/unidades/{id}/estado")
    @Operation(summary = "Habilita o deshabilita una unidad")
    public UnidadDto cambiarEstadoUnidad(@PathVariable("id") Integer id, @Valid @RequestBody EstadoRequest request) {
        return contenidoService.cambiarEstadoUnidad(id, request.habilitada());
    }
}
