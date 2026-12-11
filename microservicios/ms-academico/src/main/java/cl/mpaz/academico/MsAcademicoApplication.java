package cl.mpaz.academico;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Microservicio ms-academico (puerto 8082). */
@SpringBootApplication
public class MsAcademicoApplication {
    public static void main(String[] args) {
        SpringApplication.run(MsAcademicoApplication.class, args);
    }
}
