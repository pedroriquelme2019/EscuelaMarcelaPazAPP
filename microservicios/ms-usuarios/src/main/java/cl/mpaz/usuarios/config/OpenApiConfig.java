package cl.mpaz.usuarios.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Documentación en http://localhost:8081/swagger-ui.html */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI documentacion() {
        return new OpenAPI().info(new Info()
                .title("ms-usuarios · MPAZ PRO 2°")
                .version("1.0.0")
                .description("Cuentas de la app: login, registro, recuperación de contraseña y CRUD de usuarios con 5 roles."));
    }
}
