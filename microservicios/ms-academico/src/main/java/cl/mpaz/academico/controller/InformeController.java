package cl.mpaz.academico.controller;

import cl.mpaz.academico.dto.InformeDto;
import cl.mpaz.academico.dto.RespuestaInformeRequest;
import cl.mpaz.academico.service.InformeService;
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
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/informes")
@Tag(name = "Informes", description = "UTP solicita informes pedagógicos y el docente los responde")
public class InformeController {

    private final InformeService informeService;

    public InformeController(InformeService informeService) {
        this.informeService = informeService;
    }

    @GetMapping
    @Operation(summary = "Lista los informes (los más nuevos primero)")
    public List<InformeDto> listar() {
        return informeService.listar();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtiene un informe")
    public InformeDto obtener(@PathVariable("id") Long id) {
        return informeService.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Solicita un informe al docente")
    public InformeDto solicitar(@Valid @RequestBody InformeDto request) {
        return informeService.solicitar(request);
    }

    @PutMapping("/{id}/respuesta")
    @Operation(summary = "El docente responde el informe")
    public InformeDto responder(@PathVariable("id") Long id, @Valid @RequestBody RespuestaInformeRequest request) {
        return informeService.responder(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Cancela una solicitud", description = "409 si el informe ya fue respondido")
    public void eliminar(@PathVariable("id") Long id) {
        informeService.eliminar(id);
    }
}
