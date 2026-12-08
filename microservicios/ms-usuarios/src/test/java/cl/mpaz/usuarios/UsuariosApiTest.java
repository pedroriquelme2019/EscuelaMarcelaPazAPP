package cl.mpaz.usuarios;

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
 * Pruebas de los endpoints con la base H2 en memoria (se cargan las 9 cuentas de prueba).
 * Cada prueba corre en una transacción que se deshace al final, así no se pisan entre ellas.
 */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:usuarios_test;DB_CLOSE_DELAY=-1",
        "spring.h2.console.enabled=false"
})
@AutoConfigureMockMvc
@Transactional
class UsuariosApiTest {

    @Autowired
    private MockMvc mvc;

    private MvcResult postJson(String url, String json, int statusEsperado) throws Exception {
        return mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(json))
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
                .andExpect(jsonPath("$.servicio").value("ms-usuarios"))
                .andExpect(jsonPath("$.estado").value("OK"));
    }

    @Test
    @DisplayName("Login correcto devuelve el usuario sin la contraseña")
    void loginCorrecto() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "Ana.Garcia@emp.cl", "password": "123456"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("ana.garcia@emp.cl"))
                .andExpect(jsonPath("$.rol").value("Estudiante"))
                .andExpect(jsonPath("$.curso").value("2° Básico A"))
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
    }

    @Test
    @DisplayName("Login con contraseña mala responde 401 con mensaje")
    void loginClaveIncorrecta() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "ana.garcia@emp.cl", "password": "otra123"}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.mensaje").value("Correo o contraseña incorrectos"));
    }

    @Test
    @DisplayName("Login sin correo responde 400 por la validación")
    void loginSinCorreo() throws Exception {
        postJson("/api/auth/login", """
                {"email": "", "password": "123456"}
                """, 400);
    }

    @Test
    @DisplayName("Registro de estudiante: 201, queda con el curso por defecto y puede entrar")
    void registroEstudiante() throws Exception {
        mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre": "Tomás Rojas", "email": "tomas.rojas@emp.cl", "password": "clave123"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rol").value("Estudiante"))
                .andExpect(jsonPath("$.curso").value("2° Básico A"));

        postJson("/api/auth/login", """
                {"email": "tomas.rojas@emp.cl", "password": "clave123"}
                """, 200);
    }

    @Test
    @DisplayName("Registro con un correo que ya existe responde 409")
    void registroDuplicado() throws Exception {
        postJson("/api/auth/registro", """
                {"nombre": "Ana Otra", "email": "ana.garcia@emp.cl", "password": "clave123"}
                """, 409);
    }

    @Test
    @DisplayName("El personal no se puede registrar solo (403)")
    void registroDocenteProhibido() throws Exception {
        postJson("/api/auth/registro", """
                {"nombre": "Profe Nueva", "email": "nueva@docente.cl", "password": "clave123"}
                """, 403);
    }

    @Test
    @DisplayName("Apoderado: el pupilo tiene que ser un estudiante registrado")
    void registroApoderado() throws Exception {
        postJson("/api/auth/registro", """
                {"nombre": "Pedro López", "email": "pedro.lopez@apoderado.cl", "password": "clave123", "emailPupilo": "no.existe@emp.cl"}
                """, 400);

        mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre": "Pedro López", "email": "pedro.lopez@apoderado.cl", "password": "clave123", "emailPupilo": "Carlos.Lopez@emp.cl"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rol").value("Apoderado"))
                .andExpect(jsonPath("$.emailPupilo").value("carlos.lopez@emp.cl"));
    }

    @Test
    @DisplayName("Recuperar contraseña: el código sirve una sola vez")
    void recuperarYRestablecer() throws Exception {
        MvcResult pedido = postJson("/api/auth/recuperar", """
                {"email": "juan.perez@emp.cl"}
                """, 200);
        String codigo = JsonPath.read(pedido.getResponse().getContentAsString(), "$.codigo");

        String cambio = """
                {"email": "juan.perez@emp.cl", "codigo": "%s", "nuevaPassword": "nueva123"}
                """.formatted(codigo);
        postJson("/api/auth/restablecer", cambio, 200);
        postJson("/api/auth/login", """
                {"email": "juan.perez@emp.cl", "password": "nueva123"}
                """, 200);
        // el mismo código ya no sirve
        postJson("/api/auth/restablecer", cambio, 400);
    }

    @Test
    @DisplayName("Recuperar con un correo que no existe responde 404")
    void recuperarCorreoInexistente() throws Exception {
        postJson("/api/auth/recuperar", """
                {"email": "nadie@emp.cl"}
                """, 404);
    }

    @Test
    @DisplayName("Listar por rol devuelve solo ese rol")
    void listarPorRol() throws Exception {
        mvc.perform(get("/api/usuarios").param("rol", "Estudiante"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(5)));
        mvc.perform(get("/api/usuarios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(9)));
        mvc.perform(get("/api/usuarios").param("rol", "Director"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("CRUD completo del administrador: crear, editar, eliminar")
    void crudUsuario() throws Exception {
        MvcResult creado = postJson("/api/usuarios", """
                {"nombre": "Laura Soto", "email": "laura.soto@docente.cl", "rol": "Docente", "password": "clave123"}
                """, 201);
        long id = idDe(creado);

        mvc.perform(put("/api/usuarios/{id}", id).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre": "Laura Soto Díaz", "email": "laura.soto@docente.cl", "rol": "Docente", "telefono": "912345678"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Laura Soto Díaz"))
                .andExpect(jsonPath("$.telefono").value("912345678"));

        // la contraseña no cambió porque no se mandó
        postJson("/api/auth/login", """
                {"email": "laura.soto@docente.cl", "password": "clave123"}
                """, 200);

        mvc.perform(delete("/api/usuarios/{id}", id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/usuarios/{id}", id)).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("El rol tiene que calzar con el dominio del correo")
    void rolNoCalzaConCorreo() throws Exception {
        postJson("/api/usuarios", """
                {"nombre": "Laura Soto", "email": "laura@emp.cl", "rol": "Docente", "password": "clave123"}
                """, 400);
    }

    @Test
    @DisplayName("No se puede eliminar al único administrador (409)")
    void unicoAdministrador() throws Exception {
        MvcResult admin = mvc.perform(get("/api/usuarios/buscar").param("email", "admin@admin.cl"))
                .andExpect(status().isOk())
                .andReturn();
        mvc.perform(delete("/api/usuarios/{id}", idDe(admin))).andExpect(status().isConflict());
    }

    @Test
    @DisplayName("Cambiar contraseña pide la actual correcta")
    void cambiarPassword() throws Exception {
        MvcResult usuario = mvc.perform(get("/api/usuarios/buscar").param("email", "sofia.munoz@emp.cl"))
                .andExpect(status().isOk())
                .andReturn();
        long id = idDe(usuario);

        mvc.perform(put("/api/usuarios/{id}/password", id).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"passwordActual": "equivocada", "passwordNueva": "nueva123"}
                                """))
                .andExpect(status().isUnauthorized());
        mvc.perform(put("/api/usuarios/{id}/password", id).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"passwordActual": "123456", "passwordNueva": "nueva123"}
                                """))
                .andExpect(status().isOk());
    }
}
