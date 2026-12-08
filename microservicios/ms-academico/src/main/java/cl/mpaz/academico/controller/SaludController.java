package cl.mpaz.academico.controller;

import cl.mpaz.academico.dto.SaludResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Salud")
public class SaludController {

    @GetMapping("/api/salud")
    @Operation(summary = "Indica si el microservicio está arriba", description = "La app lo usa para saber si hay conexión con el servidor")
    public SaludResponse salud() {
        return new SaludResponse("ms-academico", "OK");
    }
}
