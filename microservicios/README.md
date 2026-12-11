# Microservicios de MPAZ PRO 2°

Son dos proyectos **Spring Boot 3.3 (Java 17)** independientes. Cada uno tiene su propia base de datos y su propio puerto:

| Microservicio | Puerto | Qué maneja | Base de datos (por defecto) |
|---|---|---|---|
| `ms-usuarios` | 8081 | Login, registro, recuperación de contraseña, perfil y CRUD de usuarios (5 roles) | H2 en archivo `ms-usuarios/data/usuarios_db` |
| `ms-academico` | 8082 | Asignaturas, unidades, entregas de tareas, notas e informes pedagógicos | H2 en archivo `ms-academico/data/academico_db` |

La app Android consume los dos con Retrofit. Si están apagados, la app sigue funcionando con lo que tiene guardado en Room y sube los cambios cuando vuelven.

## Requisitos

- **Java 17 o superior**. Sirve el que trae Android Studio: `C:\Program Files\Android\Android Studio\jbr`.
  Si al correr dice que no encuentra Java, configura `JAVA_HOME` apuntando a esa carpeta.
- **No hace falta instalar Maven**: cada proyecto trae el *Maven Wrapper* (`mvnw` / `mvnw.cmd`), que lo descarga solo la primera vez.
- Internet la primera vez (para bajar Maven y las dependencias).

## Cómo levantarlos

**Opción 1 (Windows, lo más fácil):** doble clic en `iniciar-microservicios.bat`. Se abren dos ventanas, una por microservicio. Están listos cuando aparece `Started MsUsuariosApplication` y `Started MsAcademicoApplication`.

**Opción 2 (consola, uno por uno):**

```bash
cd microservicios/ms-usuarios
<<<<<<< HEAD
./mvnw spring-boot:run
```

En Windows: `mvnw.cmd spring-boot:run`. Después, en otra consola:

```bash
=======
./mvnw spring-boot:run        # en Windows: mvnw.cmd spring-boot:run

# en otra consola
>>>>>>> fdc0e4a06338fd67955b9bfdbe13db134ed79c30
cd microservicios/ms-academico
./mvnw spring-boot:run
```

**Opción 3 (IntelliJ IDEA / VS Code):** abrir la carpeta `ms-usuarios` (o `ms-academico`) como proyecto Maven y ejecutar la clase `MsUsuariosApplication` / `MsAcademicoApplication`.

Para comprobar que están arriba: <http://localhost:8081/api/salud> y <http://localhost:8082/api/salud> tienen que responder `{"servicio": "...", "estado": "OK"}`.

## Documentación y base de datos

| | ms-usuarios | ms-academico |
|---|---|---|
| Swagger (probar endpoints) | <http://localhost:8081/swagger-ui.html> | <http://localhost:8082/swagger-ui.html> |
| Consola H2 (ver las tablas) | <http://localhost:8081/h2-console> | <http://localhost:8082/h2-console> |
| JDBC URL para la consola | `jdbc:h2:file:./data/usuarios_db` | `jdbc:h2:file:./data/academico_db` |

Usuario de H2: `sa`, sin contraseña.

**Postman:** importar `docs/MPAZ-PRO.postman_collection.json` (está en la raíz del repositorio). Trae todas las peticiones en orden, incluidos los casos de error (401, 403, 409, 400), y guarda solas los ids y el código de recuperación.

La base queda guardada en la carpeta `data/` de cada microservicio, así que **los datos no se pierden al apagarlos**. Para partir de cero basta con borrar esa carpeta: al volver a levantar se cargan de nuevo los datos iniciales.

### Usar MySQL en vez de H2 (opcional)

Con XAMPP o Laragon encendido (usuario `root` sin clave):

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=mysql
```

Las bases `mpaz_usuarios` y `mpaz_academico` se crean solas (`createDatabaseIfNotExist=true`). La configuración está en `src/main/resources/application-mysql.properties`.

## Datos iniciales

Se cargan solos la primera vez (cuando las tablas están vacías):

- **9 cuentas de prueba**, todas con contraseña `123456` (las mismas que trae Room en la app):

  | Rol | Correo |
  |---|---|
  | Estudiante | `ana.garcia@emp.cl`, `carlos.lopez@emp.cl`, `maria.torres@emp.cl`, `juan.perez@emp.cl`, `sofia.munoz@emp.cl` |
  | Apoderado (de Ana) | `patricia.garcia@apoderado.cl` |
  | Docente | `profesor@docente.cl` |
  | UTP | `utp@utp.cl` |
  | Administrador | `admin@admin.cl` |

- **4 asignaturas y 8 unidades** del 2° básico, con los mismos ids que usa la app.
- **3 entregas y 1 solicitud de informe de ejemplo** para que la demo no parta vacía. Se desactivan con `app.datos-demo=false` en `ms-academico/src/main/resources/application.properties`.

## Endpoints

Todas las respuestas son JSON. Cuando algo falla, los dos responden con el mismo formato y la app muestra el campo `mensaje`:

```json
{ "status": 409, "error": "Conflict", "mensaje": "Ya existe una cuenta con el correo ana.garcia@emp.cl" }
```

### ms-usuarios (puerto 8081)

| Método | Ruta | Qué hace | Respuestas |
|---|---|---|---|
| GET | `/api/salud` | Estado del servicio | 200 |
| POST | `/api/auth/login` | Inicia sesión `{email, password}` | 200 usuario · 401 · 403 cuenta desactivada |
| POST | `/api/auth/registro` | Registro de estudiante o apoderado | 201 · 400 · 403 correo del personal · 409 correo repetido |
| POST | `/api/auth/recuperar` | Genera un código de 6 dígitos (vence en 10 min) | 200 `{mensaje, codigo}` · 404 |
| POST | `/api/auth/restablecer` | Nueva contraseña con el código `{email, codigo, nuevaPassword}` | 200 · 400 código malo o vencido |
| GET | `/api/usuarios?rol=` | Lista usuarios (filtro opcional por rol) | 200 · 400 rol desconocido |
| GET | `/api/usuarios/buscar?email=` | Busca por correo | 200 · 404 |
| GET | `/api/usuarios/{id}` | Obtiene un usuario | 200 · 404 |
| POST | `/api/usuarios` | Crea un usuario de cualquier rol (administrador) | 201 · 400 · 409 |
| PUT | `/api/usuarios/{id}` | Edita usuario o perfil (si `password` viene vacía se mantiene) | 200 · 400 · 404 · 409 |
| DELETE | `/api/usuarios/{id}` | Elimina un usuario | 204 · 404 · 409 único administrador |
| PUT | `/api/usuarios/{id}/password` | Cambia la contraseña `{passwordActual, passwordNueva}` | 200 · 401 actual incorrecta |

Reglas de negocio que valida el servidor (además de las de la app):
- El rol tiene que calzar con el dominio del correo (`@emp.cl` = Estudiante, `@apoderado.cl` = Apoderado, `@docente.cl` = Docente, `@utp.cl` = UTP, `@admin.cl` = Administrador).
- Solo estudiantes y apoderados se registran solos; el personal lo crea el administrador.
- El apoderado tiene que indicar un pupilo que exista y sea estudiante.
- No se puede eliminar (ni quitarle el rol) al único administrador.
- Las contraseñas se guardan con **BCrypt** y nunca se devuelven en las respuestas.
- El código de recuperación sirve una sola vez y vence a los 10 minutos.

### ms-academico (puerto 8082)

| Método | Ruta | Qué hace | Respuestas |
|---|---|---|---|
| GET | `/api/salud` | Estado del servicio | 200 |
| GET | `/api/asignaturas` | Lista las asignaturas | 200 |
| GET | `/api/asignaturas/{id}` | Obtiene una asignatura | 200 · 404 |
| PUT | `/api/asignaturas/{id}/estado` | Habilita / deshabilita `{habilitada}` (UTP) | 200 · 400 · 404 |
| GET | `/api/unidades?asignaturaId=` | Lista unidades (filtro opcional) | 200 |
| PUT | `/api/unidades/{id}/estado` | Habilita / deshabilita una unidad (UTP) | 200 · 400 · 404 |
| GET | `/api/entregas?email=` | Entregas de un estudiante, o todas si no va `email` | 200 |
| GET | `/api/entregas/{id}` | Obtiene una entrega | 200 · 404 |
| POST | `/api/entregas` | Registra una entrega | 201 · 400 · 409 ya entregada |
| PUT | `/api/entregas/{id}/calificacion` | Pone nota y observación `{calificacion, observacion}` | 200 · 400 nota fuera de 1.0–7.0 · 404 |
| DELETE | `/api/entregas/{id}` | Devuelve la entrega (el estudiante la puede rehacer) | 204 · 404 |
| GET | `/api/informes` | Lista los informes pedagógicos | 200 |
| GET | `/api/informes/{id}` | Obtiene un informe | 200 · 404 |
| POST | `/api/informes` | UTP solicita un informe | 201 · 400 |
| PUT | `/api/informes/{id}/respuesta` | El docente responde `{contenido, respondidoPor}` | 200 · 400 · 404 |
| DELETE | `/api/informes/{id}` | Cancela una solicitud | 204 · 404 · 409 ya respondido |

Reglas de negocio:
- Una tarea se entrega **una sola vez** por estudiante (se valida en el servicio y además hay una restricción `UNIQUE` en la tabla).
- La entrega tiene que traer respuesta escrita o archivo adjunto.
- Nota chilena de 1.0 a 7.0, se guarda con un decimal.
- Un informe ya respondido no se puede borrar.

## Estructura (igual en los dos)

```
src/main/java/cl/mpaz/<servicio>/
├── controller/   endpoints REST (solo reciben y responden)
├── service/      reglas de negocio
├── repository/   Spring Data JPA (consultas por nombre de método)
├── model/        entidades JPA (tablas)
├── dto/          lo que entra y sale en JSON (records con validaciones)
├── exception/    ApiException (clase sellada con una subclase por código HTTP) + manejador global
└── config/       datos iniciales, BCrypt, Swagger
```

## Pruebas

Cada microservicio tiene pruebas de integración con MockMvc y H2 en memoria (no tocan la base real):

```bash
./mvnw test
```

- `ms-usuarios`: `UsuariosApiTest` (15 pruebas: login, registro, recuperación, CRUD, reglas de negocio).
- `ms-academico`: `AcademicoApiTest` (9 pruebas: contenido, entregas únicas, notas, informes).
