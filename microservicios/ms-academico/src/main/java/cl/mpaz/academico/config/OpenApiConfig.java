package cl.mpaz.academico.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Documentación en http://localhost:8082/swagger-ui.html */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI documentacion() {
        return new OpenAPI().info(new Info()
                .title("ms-academico · MPAZ PRO 2°")
                .version("1.0.0")
                .description("Asignaturas, unidades, entregas de tareas, notas e informes pedagógicos del 2° básico."));
    }
}
