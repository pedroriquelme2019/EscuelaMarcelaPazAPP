package cl.mpaz.academico;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Pruebas de los endpoints con H2 en memoria (sin las entregas de ejemplo).
 * Cada prueba se deshace al terminar (@Transactional).
 */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:academico_test;DB_CLOSE_DELAY=-1",
        "spring.h2.console.enabled=false",
        "app.datos-demo=false"
})
@AutoConfigureMockMvc
@Transactional
class AcademicoApiTest {

    private static final String ENTREGA = """
            {"estudianteEmail": "ana.garcia@emp.cl", "estudianteNombre": "Ana García",
             "asignatura": "Matemática", "unidadTitulo": "Unidad 2 · Geometría", "tareaTitulo": "Tarea 1",
             "respuestaTexto": "El cuadrado tiene 4 lados iguales", "fechaEntrega": 1733580000000}
            """;

    @Autowired
    private MockMvc mvc;

    private MvcResult enviar(String metodo, String url, String json, int statusEsperado) throws Exception {
        var peticion = switch (metodo) {
            case "POST" -> post(url);
            case "PUT" -> put(url);
            default -> throw new IllegalArgumentException(metodo);
        };
        return mvc.perform(peticion.contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().is(statusEsperado))
                .andReturn();
    }

    private long idDe(MvcResult resultado) throws Exception {
        Number id = JsonPath.read(resultado.getResponse().getContentAsString(), "$.id");
        return id.longValue();
    }

    @Test
    @DisplayName("GET /api/salud responde que el servicio está OK")
    void salud() throws Exception {
        mvc.perform(get("/api/salud"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.servicio").value("ms-academico"));
    }

    @Test
    @DisplayName("Se cargan las 4 asignaturas y 8 unidades con los mismos ids que la app")
    void contenidoInicial() throws Exception {
        mvc.perform(get("/api/asignaturas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(4)))
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].nombre").value("Matemática"));
        mvc.perform(get("/api/unidades"))
                .andExpect(jsonPath("$", hasSize(8)));
        mvc.perform(get("/api/unidades").param("asignaturaId", "2"))
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].asignaturaId").value(2))
                .andExpect(jsonPath("$[0].titulo").value("Unidad 1 · Números y Operaciones"));
    }

    @Test
    @DisplayName("UTP deshabilita y habilita una asignatura y una unidad")
    void cambiarEstado() throws Exception {
        mvc.perform(put("/api/asignaturas/{id}/estado", 3).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"habilitada\": false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.habilitada").value(false));
        mvc.perform(put("/api/unidades/{id}/estado", 5).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"habilitada\": false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.habilitada").value(false));
        enviar("PUT", "/api/asignaturas/99/estado", "{\"habilitada\": true}", 404);
        enviar("PUT", "/api/asignaturas/1/estado", "{}", 400);
    }

    @Test
    @DisplayName("Una tarea se entrega una sola vez (la segunda vez responde 409)")
    void entregaUnica() throws Exception {
        mvc.perform(post("/api/entregas").contentType(MediaType.APPLICATION_JSON).content(ENTREGA))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.estado").value("ENTREGADA"));
        enviar("POST", "/api/entregas", ENTREGA, 409);
    }

    @Test
    @DisplayName("Una entrega sin respuesta ni archivo responde 400")
    void entregaVacia() throws Exception {
        enviar("POST", "/api/entregas", """
                {"estudianteEmail": "ana.garcia@emp.cl", "estudianteNombre": "Ana García",
                 "asignatura": "Matemática", "unidadTitulo": "Unidad 2 · Geometría", "tareaTitulo": "Tarea 2"}
                """, 400);
    }

    @Test
    @DisplayName("Calificar: nota de 1.0 a 7.0 con un decimal")
    void calificar() throws Exception {
        long id = idDe(enviar("POST", "/api/entregas", ENTREGA, 201));

        mvc.perform(put("/api/entregas/{id}/calificacion", id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"calificacion\": 6.84, \"observacion\": \"Muy bien\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.calificacion").value(6.8))
                .andExpect(jsonPath("$.estado").value("CALIFICADA"))
                .andExpect(jsonPath("$.observacion").value("Muy bien"));

        enviar("PUT", "/api/entregas/" + id + "/calificacion", "{\"calificacion\": 7.5}", 400);
        enviar("PUT", "/api/entregas/9999/calificacion", "{\"calificacion\": 5.0}", 404);
    }

    @Test
    @DisplayName("Filtrar entregas por estudiante y devolver (eliminar) una entrega")
    void listarYDevolver() throws Exception {
        long id = idDe(enviar("POST", "/api/entregas", ENTREGA, 201));
        enviar("POST", "/api/entregas", ENTREGA.replace("ana.garcia@emp.cl", "juan.perez@emp.cl"), 201);

        mvc.perform(get("/api/entregas").param("email", "ANA.GARCIA@emp.cl"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
        mvc.perform(get("/api/entregas"))
                .andExpect(jsonPath("$", hasSize(2)));

        mvc.perform(delete("/api/entregas/{id}", id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/entregas/{id}", id)).andExpect(status().isNotFound());
        // devuelta: el estudiante la puede enviar de nuevo
        enviar("POST", "/api/entregas", ENTREGA, 201);
    }

    @Test
    @DisplayName("Informe: UTP lo pide, el docente lo responde y ya no se puede borrar")
    void flujoInforme() throws Exception {
        long id = idDe(enviar("POST", "/api/informes", """
                {"asignatura": "Curso completo", "indicaciones": "Avance del semestre", "solicitadoPor": "Jefa UTP"}
                """, 201));

        mvc.perform(put("/api/informes/{id}/respuesta", id).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"contenido": "INFORME PEDAGÓGICO - Curso completo. Todo bien encaminado.", "respondidoPor": "Profesora Carolina Rojas"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enviado").value(true))
                .andExpect(jsonPath("$.fechaRespuesta").exists());

        mvc.perform(delete("/api/informes/{id}", id)).andExpect(status().isConflict());
    }

    @Test
    @DisplayName("Una solicitud de informe sin responder sí se puede cancelar")
    void cancelarInforme() throws Exception {
        long id = idDe(enviar("POST", "/api/informes", """
                {"asignatura": "Matemática", "solicitadoPor": "Jefa UTP"}
                """, 201));
        mvc.perform(delete("/api/informes/{id}", id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/informes")).andExpect(jsonPath("$", hasSize(0)));
    }
}
