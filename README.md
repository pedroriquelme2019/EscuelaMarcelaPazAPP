# MPAZ PRO 2° · App de la Escuela Escritora Marcela Paz

App móvil para el **2° básico de la Escuela Escritora Marcela Paz**. Los estudiantes entregan sus tareas (escritas, con un archivo o con una foto del cuaderno), los docentes las revisan y ponen nota, UTP decide qué contenido se ve y pide informes pedagógicos, los apoderados siguen las notas de su pupilo y el administrador maneja las cuentas.

La app funciona aunque el servidor esté caído: trabaja con lo guardado en el teléfono (Room) y sube los cambios sola cuando vuelve la conexión.

- **Asignatura:** DSY1105 · Desarrollo de Aplicaciones Móviles · Duoc UC
- **Evaluación:** Evaluación Final Transversal
- **Stack:** Kotlin · Jetpack Compose (Material 3) · MVVM · Room · Retrofit · Spring Boot 3 · H2 / MySQL

---

## 1. Integrantes

| Integrante | Usuario GitHub | Responsable principal de |
|---|---|---|
| Viktor *(completar apellido)* | *(completar)* | *(completar)* |
| *(nombre del compañero)* | *(completar)* | *(completar)* |

> El historial de commits de este repositorio muestra el aporte de cada integrante (ver sección 12).

---

## 2. Contenido del repositorio

```
EscuelaMarcelaPazAPP/
├── Aplic_Movil_Didact/                 App Android (abrir esta carpeta en Android Studio)
│   ├── app/src/main/java/...           código fuente de la app
│   ├── app/src/test/java/...           168 pruebas unitarias (JUnit + MockK + Kotest)
│   ├── app/build.gradle.kts            firma release + JaCoCo
│   ├── keystore/escuela_marcela_paz.jks   llave para firmar el APK
│   └── keystore.properties             datos de la llave (uso académico)
├── microservicios/                     Backend propio (Spring Boot)
│   ├── ms-usuarios/                    puerto 8081: cuentas y roles
│   ├── ms-academico/                   puerto 8082: contenido, entregas, notas, informes
│   └── iniciar-microservicios.bat      levanta los dos de una
├── apk/                                aquí va el APK release firmado
└── docs/                               guía de defensa, tablero Trello y colección Postman
```

---

## 3. Funcionalidades

### Para todos los usuarios
- **Login** con validación por campo (íconos y mensajes de error debajo de cada campo, el formulario "tiembla" si hay error).
- **Registro** de estudiantes y apoderados (el personal lo crea el administrador).
- **Recuperar contraseña** en 2 pasos: se pide un código de 6 dígitos que llega como **notificación** y con él se elige una contraseña nueva.
- **Perfil:** editar nombre y teléfono, **foto de perfil con la cámara** y cambio de contraseña.
- **Ajustes:** acceso al perfil, estado de la conexión con los microservicios, última sincronización, botón *Sincronizar ahora* y cerrar sesión.
- **Modo sin conexión:** si el servidor no responde, se puede entrar con una cuenta guardada en el teléfono (las de prueba vienen precargadas) y lo que se haga queda "pendiente" hasta que vuelva la conexión.
- **Sincronización automática** cada 15 segundos mientras la app está abierta (CRUD en tiempo real entre teléfonos).

### Por rol (5 roles, cada uno con privilegios distintos)

El rol sale del **dominio del correo** y además se guarda como atributo del usuario en la base de datos; al iniciar sesión se comprueban las dos cosas.

| Rol | Dominio | Pestañas | Qué puede hacer |
|---|---|---|---|
| Estudiante | `@emp.cl` | Inicio · Mis notas · Ajustes | Ver asignaturas y unidades habilitadas, entregar tareas (texto, archivo o foto), ver sus notas y promedios. Recibe notificación cuando le ponen nota. |
| Apoderado | `@apoderado.cl` | Mi pupilo · Ajustes | Ver las entregas, notas y promedio de su pupilo. Recibe notificación de notas nuevas. |
| Docente | `@docente.cl` | Inicio · Avances · Informes · Ajustes | Revisar entregas por tarea, calificar con observación, devolver entregas, ver quién falta, responder informes (vienen pre-armados con los datos del curso). |
| UTP | `@utp.cl` | Inicio · Avances · Informes · Ajustes | Habilitar o deshabilitar asignaturas y unidades, revisar avances, solicitar informes pedagógicos y cancelarlos. |
| Administrador | `@admin.cl` | Usuarios · Ajustes | CRUD completo de usuarios de los 5 roles (crear, editar, eliminar, filtrar por rol). |

### Cuentas de prueba (contraseña `123456` en todas)

| Rol | Correo |
|---|---|
| Estudiante | `ana.garcia@emp.cl` (también `carlos.lopez`, `maria.torres`, `juan.perez`, `sofia.munoz` `@emp.cl`) |
| Apoderado (de Ana) | `patricia.garcia@apoderado.cl` |
| Docente | `profesor@docente.cl` |
| UTP | `utp@utp.cl` |
| Administrador | `admin@admin.cl` |

### Personalización visual
Nombre propio (**MPAZ PRO 2°**), logo propio (vector, también usado como ícono de la app e ícono de notificación), paleta de la escuela (azul Marcela Paz, amarillo lápiz y fondo papel), tipografía Nunito incluida en la app y tema claro/oscuro con colores fijos (se desactivó el color dinámico de Android 12 para que siempre se vea con los colores de la escuela).

### Animaciones
Entrada del logo con rebote en el login, formulario que tiembla al fallar, campos que aparecen/desaparecen (`AnimatedVisibility`), pestañas deslizables (`HorizontalPager`), cambio de mes animado en el calendario de feriados, tarjetas que se "hunden" al presionarlas y lista de tareas con entrada escalonada.

---

## 4. Arquitectura

```
Pantallas Compose  ──>  ViewModels (StateFlow)  ──>  Repositorios  ──>  Room (caché + cambios pendientes)
  (ui/screens)            (viewmodels)                (data/repository)   └─> Retrofit ──> ms-usuarios  (8081)
                                                                                     ├─> ms-academico (8082)
                                                                                     └─> API Boostr (feriados)
```

- **MVVM con estado desacoplado:** cada pantalla solo dibuja un `UiState` inmutable que expone su ViewModel con `StateFlow`; las acciones del usuario son funciones del ViewModel. La UI no tiene lógica ni validaciones.
- **Validación en la lógica:** las reglas viven en `domain/validacion` y las usan los ViewModels; la pantalla solo muestra el mensaje de cada campo.
- **Inyección manual de dependencias:** `di/AppContainer` crea una sola vez la base de datos, los clientes Retrofit y los repositorios, y `AppViewModelProvider` se los pasa a los ViewModels por constructor (por eso se pueden probar con dobles de prueba).
- **Recursos nativos detrás de interfaces:** `Notificador` y `Vibrador` (en `domain/recursos`) son interfaces; la implementación Android está en `device/`. Así los ViewModels no dependen de Android.

### Paquetes (modularidad)

| Paquete | Contenido |
|---|---|
| `domain/model` | Modelo de negocio: `Rol` (clase sellada), `Usuario` (abstracta) y sus 5 subclases, `UsuarioFactory`, `Resultado`, `Permiso`, `Pestana`, catálogo de tareas, generador de informes |
| `domain/validacion` | `ReglaValidacion` (abstracta) + 13 reglas concretas y `Validador` |
| `domain/error` | `AppException` (clase sellada: sin conexión, credenciales, permiso, no encontrado, conflicto…) |
| `domain/recursos` | Interfaces de recursos nativos (`Notificador`, `Vibrador`) |
| `data/local` | Room: `AppDatabase`, 5 entidades, 5 DAOs y datos iniciales |
| `data/remote` | Retrofit: 3 APIs, DTOs, `ApiFactory` y `LlamadaApi` (convierte errores HTTP en `AppException`) |
| `data/repository` | `UsuarioRepository`, `AcademicoRepository`, `FeriadosRepository` |
| `data/sync` | `FusionDatos`: reglas para mezclar lo del servidor con lo pendiente local |
| `data/session` | `SesionManager`: usuario conectado |
| `viewmodels` | 12 ViewModels |
| `ui` | `theme`, `components` (formularios, cámara, identidad visual) y `screens` (14 pantallas) |
| `device` | Implementación Android de cámara, notificaciones y vibración |
| `di`, `navigation` | Contenedor de dependencias y rutas |

### Programación orientada a objetos
- **Herencia:** `Usuario` es abstracta y la heredan `Estudiante`, `Apoderado`, `Docente`, `Utp` y `Administrador` (cada una agrega lo suyo, ej: curso o correo del pupilo). Las reglas de validación heredan de `ReglaValidacion`. Los errores heredan de `AppException`.
- **Polimorfismo:** cada rol sobrescribe sus `permisos` y `pestanas`; la barra de navegación se arma con `usuario.rol.pestanas` sin `if` por rol. Cada subclase de `Usuario` sobrescribe `descripcionCorta()` (y `Docente` y `Administrador` también `saludo()`). El `Validador` recorre una lista de `ReglaValidacion` llamando `cumple()` sin saber cuál es.
- **Encapsulamiento:** los ViewModels exponen `StateFlow` de solo lectura y guardan el `MutableStateFlow` privado.
- **Clases selladas:** `Rol`, `Resultado<T>`, `AppException` (los `when` quedan completos sin `else`).

Lo mismo en los microservicios: `ApiException` es una clase sellada con una subclase por cada código HTTP y el manejador global solo llama `getStatus()`.

---

## 5. Persistencia: qué se guarda en el teléfono y qué en el servidor

| Dato | Room (local) | Microservicio (externo) | Por qué |
|---|---|---|---|
| Cuentas de usuario | Copia de las cuentas que entraron, con la contraseña en **hash SHA-256** (con el correo como sal) | Fuente de verdad, contraseña en **BCrypt** | Permite entrar sin señal con una cuenta conocida; el servidor es el que valida de verdad |
| Asignaturas y unidades | Caché | Fuente de verdad (UTP las habilita) | Lo que UTP cambia en su teléfono lo tienen que ver todos |
| Entregas y notas | Caché + entregas/notas **pendientes** (ids temporales negativos) | Fuente de verdad | El estudiante y el docente usan teléfonos distintos; si no hay señal la entrega no se pierde |
| Informes pedagógicos | Caché + pendientes | Fuente de verdad | UTP y docente están en teléfonos distintos |
| Foto de perfil y fotos de tareas | Archivo en la carpeta **privada** de la app (`filesDir/fotos`) | Solo el nombre del archivo | Son pesadas y personales; no salen del teléfono (excluidas también del respaldo en la nube) |
| Sesión | En memoria (`SesionManager`) | — | Se pierde al cerrar sesión |
| Feriados | — | API externa Boostr | Dato público que no es nuestro |

Cómo se sincroniza: al escribir se intenta mandar al microservicio; si no hay conexión se guarda en Room como `pendiente` y la app avisa "Guardado sin conexión". Cada 15 segundos (y al presionar Sincronizar) se suben los pendientes y luego se baja todo del servidor. `FusionDatos` evita que lo bajado pise un cambio local que todavía no se sube. Si el servidor responde que una entrega ya existía (409), manda el servidor.

---

## 6. Endpoints

### Propios: microservicios Spring Boot

Detalle completo (respuestas y reglas) en [`microservicios/README.md`](microservicios/README.md). Swagger: <http://localhost:8081/swagger-ui.html> y <http://localhost:8082/swagger-ui.html>. También hay una colección de Postman lista para importar: [`docs/MPAZ-PRO.postman_collection.json`](docs/MPAZ-PRO.postman_collection.json).

**ms-usuarios — `http://10.0.2.2:8081/` (desde el emulador)**

| Método | Ruta | Uso en la app |
|---|---|---|
| GET | `/api/salud` | Saber si hay conexión (Ajustes y sincronización) |
| POST | `/api/auth/login` | Iniciar sesión |
| POST | `/api/auth/registro` | Registro de estudiante / apoderado |
| POST | `/api/auth/recuperar` | Pedir código de recuperación |
| POST | `/api/auth/restablecer` | Cambiar contraseña con el código |
| GET | `/api/usuarios?rol=` | Lista de usuarios (administrador: todos; docente y UTP: estudiantes) |
| GET | `/api/usuarios/buscar?email=` | Buscar cuenta por correo |
| GET | `/api/usuarios/{id}` | Consulta puntual (no la usa la app, sirve en Swagger) |
| POST | `/api/usuarios` | Crear usuario (administrador) |
| PUT | `/api/usuarios/{id}` | Editar usuario / perfil propio |
| DELETE | `/api/usuarios/{id}` | Eliminar usuario (administrador) |
| PUT | `/api/usuarios/{id}/password` | Cambiar contraseña desde el perfil |

**ms-academico — `http://10.0.2.2:8082/`**

| Método | Ruta | Uso en la app |
|---|---|---|
| GET | `/api/salud` | Estado del servicio |
| GET | `/api/asignaturas` | Asignaturas (y `/{id}` para consulta puntual) |
| PUT | `/api/asignaturas/{id}/estado` | UTP habilita / deshabilita |
| GET | `/api/unidades?asignaturaId=` | Unidades |
| PUT | `/api/unidades/{id}/estado` | UTP habilita / deshabilita |
| GET | `/api/entregas?email=` | Entregas: estudiante y apoderado bajan solo las suyas, docente y UTP todas (y `/{id}` para consulta puntual) |
| POST | `/api/entregas` | Entregar tarea (409 si ya estaba entregada) |
| PUT | `/api/entregas/{id}/calificacion` | Docente pone nota y observación |
| DELETE | `/api/entregas/{id}` | Docente devuelve la entrega |
| GET | `/api/informes` | Informes (y `/{id}` para consulta puntual) |
| POST | `/api/informes` | UTP solicita informe |
| PUT | `/api/informes/{id}/respuesta` | Docente responde |
| DELETE | `/api/informes/{id}` | UTP cancela la solicitud |

### Externo: API Boostr (feriados de Chile)

| Método | URL | Uso |
|---|---|---|
| GET | `https://api.boostr.cl/holidays/{año}.json` | Calendario institucional de la pantalla Inicio: marca los feriados en el mes y al tocar un día muestra cuál es |

Respuesta: `{ "status": "success", "data": [ { "date": "2026-09-18", "title": "Independencia Nacional", "type": "Civil", "inalienable": true, "extra": "..." } ] }`. Se consume con Retrofit (`FeriadosApi`) y si falla la pantalla muestra un aviso con botón para reintentar.

---

## 7. Recursos nativos (con permisos seguros)

| Recurso | Dónde se usa | Seguridad |
|---|---|---|
| **Cámara** | Foto de perfil y foto del cuaderno al entregar una tarea | Permiso `CAMERA` pedido en tiempo de ejecución (si se niega se avisa y no se cae). La foto se guarda en la carpeta privada de la app y se comparte con la cámara solo mediante `FileProvider` (sin permisos de almacenamiento). Se corrige la rotación con EXIF. |
| **Notificaciones** | Código de recuperación de contraseña, comprobante de entrega de tarea, aviso de nota nueva (estudiante y apoderado) | Permiso `POST_NOTIFICATIONS` pedido en tiempo de ejecución en Android 13+; canal propio; `PendingIntent` con `FLAG_IMMUTABLE`. |
| **Vibración** | Patrón corto al guardar bien, patrón doble al haber error en un formulario | Permiso normal `VIBRATE`; usa `VibratorManager` en Android 12+. |
| **Selector de archivos** | Adjuntar un documento a la entrega | Selector del sistema (`OpenDocument`): la app solo recibe el archivo elegido, no pide acceso a todo el almacenamiento. |

Otras medidas: tráfico **HTTPS obligatorio** salvo hacia el servidor local de desarrollo (`network_security_config.xml`), la base de datos local y las fotos se excluyen de los respaldos en la nube, contraseñas solo en hash y ningún dato sensible en los logs del build release.

---

## 8. Cómo ejecutar el proyecto

### Requisitos
<<<<<<< HEAD
- Android Studio actualizado (el proyecto usa AGP 9.1, Gradle 9.3, Kotlin 2.2 y Room 2.7) con un emulador de Android 7.0 (API 24) o superior.
=======
- Android Studio actualizado (el proyecto usa AGP 8.13, el mismo que ya traía) con un emulador de Android 7.0 (API 24) o superior.
>>>>>>> fdc0e4a06338fd67955b9bfdbe13db134ed79c30
- Java 17+ para los microservicios (sirve el que trae Android Studio).

### Paso 1: levantar los microservicios
En Windows, doble clic en `microservicios/iniciar-microservicios.bat` (abre una ventana por microservicio). O por consola:

```bash
<<<<<<< HEAD
cd microservicios/ms-usuarios && ./mvnw spring-boot:run
cd microservicios/ms-academico && ./mvnw spring-boot:run
```

En Windows se usa `mvnw.cmd spring-boot:run`, cada uno en su propia consola.

=======
cd microservicios/ms-usuarios && ./mvnw spring-boot:run     # Windows: mvnw.cmd spring-boot:run
cd microservicios/ms-academico && ./mvnw spring-boot:run
```

>>>>>>> fdc0e4a06338fd67955b9bfdbe13db134ed79c30
La primera vez demora porque descarga Maven y las dependencias. Están listos cuando <http://localhost:8081/api/salud> y <http://localhost:8082/api/salud> responden `OK`.

### Paso 2: correr la app
1. Android Studio → **File > Open** → carpeta `Aplic_Movil_Didact`.
2. Esperar el **Gradle Sync**.
3. Elegir el emulador y presionar **Run ▶**.
4. Entrar con una de las cuentas de prueba.

El emulador llega al computador por `10.0.2.2`, por eso las URLs de `build.gradle.kts` usan esa IP.

**Con un teléfono físico:** el teléfono y el computador tienen que estar en la misma red Wi-Fi. Cambiar `10.0.2.2` por la IP del computador (ej: `192.168.1.20`) en `app/build.gradle.kts` (`MS_USUARIOS_URL` y `MS_ACADEMICO_URL`) y agregar esa IP en `app/src/main/res/xml/network_security_config.xml`.

**Sin microservicios:** la app igual abre y deja entrar con las cuentas de prueba (vienen precargadas en Room), pero lo que se haga queda pendiente hasta que el servidor esté arriba.

---

## 9. Pruebas unitarias y cobertura

**168 pruebas** en `Aplic_Movil_Didact/app/src/test` sobre la lógica de la app:

| Archivo | Qué prueba |
|---|---|
| `viewmodels/AuthViewModelsTest` | Login, registro y recuperación: validaciones por campo, errores del servidor, modo sin conexión |
| `viewmodels/LoginViewModelMockkTest` | Login con el repositorio simulado con **MockK** |
| `viewmodels/PerfilYMainViewModelTest` | Perfil (foto, datos, contraseña) y sincronización |
| `viewmodels/AcademicoViewModelsTest` | Inicio, asignaturas y entrega de tareas |
| `viewmodels/RevisionInformesNotasAdminTest` | Revisión y notas del docente, informes, mis notas / pupilo, CRUD del administrador |
| `data/UsuarioRepositoryTest`, `data/UsuarioRepositoryMockkTest` | Cuentas: login con y sin conexión, registro, recuperación, CRUD, pendientes |
| `data/AcademicoRepositoryTest` | Entregas únicas, notas, informes, cambios sin conexión y sincronización |
| `data/LlamadaApiYFeriadosTest`, `data/MappersYFusionTest` | Errores HTTP, API de feriados, conversiones y fusión de datos |
| `domain/*Test`, `utils/UtilsTest` | Roles y polimorfismo, validaciones, notas, fechas, seguridad |

Herramientas: **JUnit 4**, **MockK**, **Kotest assertions**, **kotlinx-coroutines-test** y dobles de prueba propios (DAOs y APIs en memoria en `testutil/`).

<<<<<<< HEAD
Desde la carpeta `Aplic_Movil_Didact` (en Windows se puede escribir `gradlew` en vez de `./gradlew`):

| Comando | Qué hace |
|---|---|
| `./gradlew testDebugUnitTest` | Corre las pruebas |
| `./gradlew jacocoTestReport` | Pruebas + reporte de cobertura |
| `./gradlew jacocoCoverageVerification` | Falla si la cobertura de líneas baja de 80 % |

Reporte: `Aplic_Movil_Didact/app/build/reports/jacoco/jacocoTestReport/html/index.html`.

La cobertura se mide sobre el **código lógico** (ViewModels, repositorios, dominio, validaciones, sincronización y utilidades). No se cuentan las pantallas Compose, la implementación Android de los recursos nativos, la inyección de dependencias ni el código generado. **Resultado: 95,6 % de líneas cubiertas** (94,4 % de instrucciones, 84,3 % de ramas).

En Android Studio también se puede: clic derecho en la carpeta `test` → **Run 'Tests in ...' with Coverage**. Esa vista mide todos los paquetes, incluidas las pantallas; para ver la cobertura de la lógica hay que mirar los paquetes `viewmodels`, `data`, `domain` y `utils` (todos sobre 89 %).
=======
```bash
cd Aplic_Movil_Didact
./gradlew testDebugUnitTest                 # corre las pruebas
./gradlew jacocoTestReport                  # pruebas + reporte de cobertura
./gradlew jacocoCoverageVerification        # falla si la cobertura de líneas baja de 80%
```

Reporte: `Aplic_Movil_Didact/app/build/reports/jacoco/jacocoTestReport/html/index.html`.

La cobertura se mide sobre el **código lógico** (ViewModels, repositorios, dominio, validaciones, sincronización y utilidades). No se cuentan las pantallas Compose, la implementación Android de los recursos nativos, la inyección de dependencias ni el código generado. **Resultado: 98,4 % de líneas cubiertas** (96,5 % de instrucciones, 85 % de ramas).

En Android Studio también se puede: clic derecho en la carpeta `test` → **Run 'Tests in ...' with Coverage**. Esa vista mide todos los paquetes, incluidas las pantallas; para ver la cobertura de la lógica hay que mirar los paquetes `viewmodels`, `data`, `domain` y `utils` (todos sobre 95 %).
>>>>>>> fdc0e4a06338fd67955b9bfdbe13db134ed79c30

Los microservicios tienen sus propias pruebas de integración (24, con MockMvc y H2 en memoria): `./mvnw test` dentro de cada uno.

---

## 10. APK firmado y llave (.jks)

- **Llave:** `Aplic_Movil_Didact/keystore/escuela_marcela_paz.jks`
- **Datos de la llave:** `Aplic_Movil_Didact/keystore.properties` (alias `mpazpro`, contraseña `MpazPro2026`). Se suben al repositorio solo porque la evaluación lo pide; en un proyecto real nunca se publican.
- **Configuración:** bloque `signingConfigs { create("release") { ... } }` en `Aplic_Movil_Didact/app/build.gradle.kts`, que lee `keystore.properties`.
- **APK firmado:** `apk/MPAZ-PRO-2-release.apk`

Cómo generarlo:

```bash
cd Aplic_Movil_Didact
./gradlew assembleRelease
```

Queda en `Aplic_Movil_Didact/app/build/outputs/apk/release/app-release.apk` y se copia a la carpeta `apk/` del repositorio con el nombre `MPAZ-PRO-2-release.apk`. También se puede con **Build > Generate Signed App Bundle / APK > APK**, eligiendo el mismo `.jks`.

Para comprobar la firma: `apksigner verify --print-certs apk/MPAZ-PRO-2-release.apk` (apksigner está en `Android/Sdk/build-tools/<versión>/`).

---

## 11. Código fuente

- **App:** `Aplic_Movil_Didact/app/src/main/java/com/example/aplic_movil_didact/`
- **Microservicio de usuarios:** `microservicios/ms-usuarios/src/main/java/cl/mpaz/usuarios/`
- **Microservicio académico:** `microservicios/ms-academico/src/main/java/cl/mpaz/academico/`

---

## 12. Trabajo colaborativo

- **GitHub:** cada integrante sube sus cambios desde su propia cuenta, en commits separados por funcionalidad. El historial se ve en la pestaña *Commits* del repositorio o en *Insights > Contributors*.
- **Trello:** tablero con las columnas Por hacer / En progreso / En revisión / Listo, con una tarjeta por funcionalidad asignada a su responsable (detalle en [`docs/TRELLO.md`](docs/TRELLO.md)).
- **Link del tablero:** *(completar)*

| Integrante | Commits principales |
|---|---|
| Viktor | *(completar con los commits del historial)* |
| *(compañero)* | *(completar)* |
