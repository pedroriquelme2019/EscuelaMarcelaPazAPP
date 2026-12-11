# Guía para la defensa · MPAZ PRO 2°

Apuntes para preparar la presentación y la defensa individual. Está ordenado por la pauta: para cada indicador dice **dónde está en el código** y **qué decir**.

---

## 1. Pauta → dónde está cada cosa

### IE 1.3.1 · POO: clases, herencia y polimorfismo (10 %)
- `domain/model/Usuario.kt`: `Usuario` es **abstracta**; la heredan `Estudiante`, `Apoderado`, `Docente`, `Utp` y `Administrador`. Cada una sobrescribe `descripcionCorta()` y algunas `saludo()`.
- `domain/model/Rol.kt`: `Rol` es **clase sellada**; cada rol es un objeto que sobrescribe `permisos` y `pestanas`.
- `domain/model/Usuario.kt` (`UsuarioFactory`): crea la subclase correcta según el rol (patrón fábrica).
- `domain/validacion/ReglaValidacion.kt`: `ReglaValidacion` abstracta + 13 reglas que sobrescriben `cumple()`. `Validador` las recorre sin saber cuál es cuál.
- `domain/error/AppException.kt`: jerarquía sellada de errores.
- Microservicios: `exception/ApiException.java` (sellada, una subclase por código HTTP).

**Qué decir:** "En vez de llenar la app de `if (rol == ...)`, cada rol sabe qué puede hacer. La barra de pestañas se arma con `usuario.rol.pestanas` y los botones se muestran con `usuario.puede(Permiso.X)`. Si mañana se agrega un rol, se crea un objeto nuevo y no hay que tocar las pantallas."

### IE 2.3.1 · Modularidad y persistencia local (10 %)
- Paquetes separados por capa: `domain`, `data/local`, `data/remote`, `data/repository`, `data/sync`, `viewmodels`, `ui`, `device`, `di`.
- Room: `data/local/AppDatabase.kt` (5 tablas), entidades en `data/local/entity`, DAOs en `data/local/dao`.
- Estado desacoplado: cada ViewModel expone un `StateFlow<XxxUiState>`; las pantallas solo lo dibujan.
- Inyección manual: `di/AppContainer.kt` + `di/AppViewModelProvider.kt`.

**Qué decir:** "Room es la caché del teléfono y la cola de cambios pendientes. El servidor es la fuente de verdad porque docente y estudiante usan teléfonos distintos. La UI siempre lee de Room con Flows, entonces se actualiza sola cuando llega algo del servidor."

### IE 2.3.2 · GitHub y Trello (10 %)
- Historial de commits por integrante, tablero Trello (`docs/TRELLO.md`).

### IE 2.4.1 · Recursos nativos seguros (15 %)
- Cámara: `ui/components/Camara.kt` (`rememberTomarFoto`) + `device/CamaraUtils.kt` + `res/xml/file_paths.xml` + `FileProvider` en el `AndroidManifest.xml`.
- Notificaciones: `device/NotificadorAndroid.kt` (canal, `FLAG_IMMUTABLE`, revisa el permiso antes de notificar). El permiso se pide en `MainScreen` (al entrar a la app) y en `RecuperarScreen` (antes de mandar el código).
- Vibración: `device/VibradorAndroid.kt`.
- Selector de archivos: `TaskScreen.kt` (`OpenDocument`).

**Qué decir:** "Los permisos peligrosos (cámara y notificaciones) se piden en tiempo de ejecución, justo cuando se van a usar. Si el usuario dice que no, la app avisa y sigue funcionando. La foto queda en la carpeta privada de la app y se comparte con la cámara por `FileProvider`, por eso no pedimos permiso de almacenamiento. Los ViewModels no conocen Android: usan las interfaces `Notificador` y `Vibrador`, y en las pruebas se reemplazan por falsos."

### IE 3.1.1 · App completa sin errores (15 %)
- Login, registro, recuperación, perfil, 5 roles con pestañas distintas, CRUD en tiempo real, validaciones por campo con ícono y mensaje, animaciones, modo sin conexión.
- Errores controlados: `data/remote/LlamadaApi.kt` transforma cualquier falla (sin red, 401, 404, 409, 500) en un `AppException` con mensaje entendible.

### IE 3.1.2 · Microservicios con BD y endpoints (20 %)
- `microservicios/ms-usuarios` (8081) y `microservicios/ms-academico` (8082).
- Capas: `controller` → `service` → `repository` (Spring Data JPA) → `model` (entidades).
- Base de datos H2 en archivo (no se borra al apagar) y perfil `mysql` opcional.
- Swagger en `/swagger-ui.html`, consola de BD en `/h2-console`.

**Qué decir:** "Separamos en dos microservicios porque son dominios distintos: cuentas y lo académico. Cada uno tiene su base de datos. Las reglas importantes también se validan en el servidor (por ejemplo, que una tarea se entrega una sola vez o que el rol calce con el dominio del correo), porque nunca hay que confiar solo en la app."

### IE 3.1.3 · API externa con Retrofit (5 %)
- `data/remote/api/FeriadosApi.kt` + `data/repository/FeriadosRepository.kt` + `ui/screens/CalendarioInstitucionalCard.kt`.
- Endpoint: `GET https://api.boostr.cl/holidays/{año}.json`.

### IE 3.2.1 · Pruebas unitarias ≥ 80 % (10 %)
- 168 pruebas en `app/src/test` (JUnit, MockK, Kotest, coroutines-test).
<<<<<<< HEAD
- Cobertura de la lógica: **95,6 % de líneas** (`./gradlew jacocoTestReport`).
=======
- Cobertura de la lógica: **98,4 % de líneas** (`./gradlew jacocoTestReport`).
>>>>>>> fdc0e4a06338fd67955b9bfdbe13db134ed79c30
- `./gradlew jacocoCoverageVerification` falla si baja de 80 %.
- Si lo revisan con **Run with Coverage** de Android Studio, esa vista suma también las pantallas Compose (que no son lógica). Ahí hay que mostrar los paquetes `viewmodels`, `data`, `domain` y `utils`, que están sobre 95 %, o abrir el reporte de JaCoCo.

**Qué decir:** "Antes teníamos 11 pruebas y la cobertura era muy baja porque se medía todo, incluidas las pantallas. Ahora probamos lo que tiene lógica: ViewModels, repositorios, validaciones, sincronización. Usamos dobles de prueba en memoria para Room y para las APIs (están en `testutil/`) y MockK en dos clases para mostrar mocks con `coEvery` y `coVerify`. Las pantallas Compose y el código de Android se excluyen del cálculo porque no son lógica, y eso está explicado en el `build.gradle.kts`."

### IE 3.3.1 · APK firmado + .jks (5 %)
- `app/build.gradle.kts` → `signingConfigs { create("release") }` leyendo `keystore.properties`.
- Llave: `Aplic_Movil_Didact/keystore/escuela_marcela_paz.jks` (alias `mpazpro`).
- APK: carpeta `apk/` del repositorio.

---

## 2. Orden sugerido para la demo (5 a 7 minutos)

1. Mostrar los microservicios arriba (las dos ventanas) y Swagger.
2. **Login con error** (correo de otro dominio o clave mala): se ven los mensajes por campo, vibra y el formulario tiembla.
3. **Registro** de un estudiante nuevo → vuelve al login con el correo ya escrito.
4. **Estudiante** (`ana.garcia@emp.cl`): Inicio con el calendario de feriados (API externa) → asignatura → tarea → escribir, **sacar foto** y entregar → llega la **notificación** de comprobante. Intentar entregar de nuevo: no deja.
5. **Docente** (`profesor@docente.cl`): Avances → revisar esa tarea → poner nota y observación.
6. Volver a la estudiante (o al apoderado `patricia.garcia@apoderado.cl`): la nota aparece sola (sincronización cada 15 s) y llega la notificación de nota nueva.
7. **UTP** (`utp@utp.cl`): deshabilitar una asignatura → el estudiante ya no la ve. Solicitar un informe; el docente lo responde.
8. **Administrador** (`admin@admin.cl`): crear, editar y eliminar un usuario.
9. **Modo sin conexión:** apagar `ms-academico`, entregar una tarea (queda "Guardado sin conexión"), volver a prender y ver cómo se sube sola.
10. **Recuperar contraseña:** el código llega como notificación.
11. Mostrar las pruebas corriendo y el reporte de cobertura.

---

## 3. Preguntas probables

**¿Por qué Room si ya tienen microservicios?**
Porque en la escuela la señal falla. Con Room se puede entrar y trabajar sin conexión; lo que se hace queda marcado como pendiente y se sube después. Además la UI lee de Room con `Flow`, entonces se actualiza sola.

**¿Cómo saben qué rol tiene el usuario?**
Por el dominio del correo (`@emp.cl`, `@docente.cl`...) y por el atributo `rol` guardado en la base de datos. En el login se comprueban las dos cosas: si no calzan, no entra.

**¿Cómo se guardan las contraseñas?**
En el servidor con BCrypt (hash con sal, lento a propósito). En el teléfono solo queda un hash SHA-256 con el correo como sal, para poder entrar sin conexión. Nunca se guarda la contraseña en texto plano ni viaja de vuelta en las respuestas.

**¿Qué pasa si dos personas cambian lo mismo?**
Manda el servidor. Si una entrega ya existe, el servidor responde 409 y la app se queda con la del servidor. Lo pendiente local no se pisa hasta que se sube (`data/sync/FusionDatos.kt`).

**¿Qué es `10.0.2.2`?**
Es la IP con la que el emulador ve al computador (el "localhost" del PC). En un teléfono físico se usa la IP del computador en la red Wi-Fi.

**¿Por qué el tráfico HTTP está permitido?**
Solo hacia el servidor local de desarrollo (`network_security_config.xml`). Todo lo demás tiene que ser HTTPS, como la API de feriados.

**¿Qué es un StateFlow y por qué no usan `mutableStateOf` en el ViewModel?**
Es un flujo que siempre tiene un valor y avisa cuando cambia. El ViewModel lo expone de solo lectura y la pantalla lo observa con `collectAsStateWithLifecycle`, que deja de escuchar cuando la app está en segundo plano.

**¿Cómo prueban el ViewModel si usa corrutinas?**
Con `MainDispatcherRule`, que reemplaza el dispatcher principal por uno de prueba, y con `runTest`. Los repositorios reciben DAOs y APIs falsos que guardan en memoria.

**¿Qué diferencia hay entre MockK y los dobles en memoria?**
Con MockK se define qué devuelve cada llamada (`coEvery`) y se verifica que se llamó (`coVerify`). Los dobles en memoria se comportan como una base de datos de verdad, y sirven para probar flujos completos.

**¿Por qué dos microservicios?**
Porque son responsabilidades distintas (cuentas vs. académico): se pueden desplegar, escalar o caer por separado. Si se cae el académico igual se puede iniciar sesión.

**¿Qué pasa si se pierde el .jks?**
No se puede volver a publicar una actualización de la app con la misma firma. Por eso en un proyecto real se guarda fuera del repositorio y con respaldo. Acá se sube porque la pauta lo pide.

---

## 4. Cambios que podrían pedir en vivo

| Pedido | Dónde | Cómo |
|---|---|---|
| Agregar una validación a un campo | `domain/validacion/Validaciones.kt` | Agregar una regla al `Validador` del campo (ej: `LongitudMaxima(40, "...")`). Si es una regla nueva, crear una clase que herede de `ReglaValidacion`. |
| Cambiar cada cuánto sincroniza | `ui/components/AutoRefresco.kt` | Cambiar `intervaloMs = 15_000L`. |
| Darle un permiso más a un rol | `domain/model/Rol.kt` | Agregar el `Permiso` al `setOf(...)` del rol. Para una pestaña nueva, agregarla a `pestanas`. |
| Cambiar los colores | `ui/theme/Color.kt` | Cambiar los valores `Color(0xFF......)`. |
| Agregar un campo al usuario | Microservicio: `model/Usuario.java` + `dto/UsuarioRequest.java` + `dto/UsuarioResponse.java`. App: `UsuarioDto`, `UsuarioEntity` (subir la versión de `AppDatabase`), mappers y formulario. |
| Agregar un endpoint | Microservicio: método en el `Service` + método en el `Controller`. App: función en la interfaz Retrofit (`data/remote/api`) + uso en el repositorio. |
| Cambiar el rango de notas | App: `NotaValida` en `ReglaValidacion.kt`. Servidor: `@DecimalMin/@DecimalMax` en `CalificacionRequest.java` y `EntregaDto.java`. |
| Agregar una prueba | Copiar una prueba de `app/src/test/...` parecida: preparar (`Entorno`), ejecutar y comprobar con `shouldBe`. |

---

## 5. Problemas típicos y solución

| Problema | Solución |
|---|---|
| La app dice "Sin conexión con el servidor" | Revisar que los dos microservicios estén arriba (`http://localhost:8081/api/salud`). En teléfono físico, cambiar la IP (README, sección 8). |
| `mvnw` dice que no encuentra Java | Configurar `JAVA_HOME` con el Java de Android Studio: `C:\Program Files\Android\Android Studio\jbr`. |
| "Port 8081 was already in use" | Ya hay otro microservicio corriendo: cerrar la otra ventana. |
| Quiero partir con los datos de cero | Apagar el microservicio y borrar su carpeta `data/`. En el emulador: desinstalar la app (o borrar sus datos). |
| Gradle Sync falla | **File > Invalidate Caches > Restart**, y revisar que Android Studio tenga internet. |
| Las pruebas no aparecen con cobertura | Correr `./gradlew jacocoTestReport` desde la carpeta `Aplic_Movil_Didact`. |
