# Tablero Trello · MPAZ PRO 2°

Estructura del tablero para mostrar la organización del equipo (IE 2.3.2). Cada tarjeta se asigna al integrante que la hizo y se mueve de columna a medida que avanza. Conviene poner en cada tarjeta el link al commit o a la carpeta del repositorio.

**Columnas:** `Backlog` → `Por hacer` → `En progreso` → `En revisión` → `Listo`

**Etiquetas:** 🟦 App · 🟩 Microservicios · 🟨 Pruebas · 🟥 Seguridad · 🟪 Documentación

## Tarjetas

| Tarjeta | Etiqueta | Checklist |
|---|---|---|
| Modelo de dominio POO (roles, usuarios, permisos) | App | Rol sellado con 5 roles · Usuario abstracto + subclases · UsuarioFactory · Permisos y pestañas por rol |
| Validaciones de formularios | App | ReglaValidacion + reglas · Mensajes e íconos por campo · Animación de error |
| Login, registro y recuperación de contraseña | App | Login con verificación de rol · Registro estudiante/apoderado · Código de 6 dígitos por notificación |
| Perfil y ajustes | App | Editar datos · Foto con cámara · Cambiar contraseña · Estado de conexión |
| Persistencia local con Room | App | 5 entidades y DAOs · Datos iniciales · Cambios pendientes sin conexión |
| Sincronización con microservicios | App | Retrofit + manejo de errores · Fusión de datos · Auto-sincronización cada 15 s |
| Pantallas por rol | App | Estudiante · Apoderado · Docente · UTP · Administrador |
| API externa de feriados (Boostr) | App | FeriadosApi · Calendario institucional · Reintentar si falla |
| Recursos nativos | Seguridad | Cámara + FileProvider · Notificaciones · Vibración · Permisos en tiempo de ejecución |
| Microservicio ms-usuarios | Microservicios | Entidades y repositorios · Login/registro/recuperación · CRUD · BCrypt · Swagger |
| Microservicio ms-academico | Microservicios | Asignaturas/unidades · Entregas únicas · Notas · Informes · Datos iniciales |
| Pruebas unitarias de la app | Pruebas | ViewModels · Repositorios · Dominio · MockK · Cobertura ≥ 80 % (JaCoCo) |
| Pruebas de los microservicios | Pruebas | MockMvc con H2 en memoria |
| Firma del APK | Seguridad | Keystore .jks · signingConfig · APK release en `apk/` |
| Identidad visual | App | Logo · Colores de la escuela · Tipografía · Ícono de la app |
| README y guía de defensa | Documentación | Endpoints · Instrucciones · Evidencia de trabajo en equipo |

## Link del tablero

*(pegar aquí el link del tablero y dejarlo visible para el docente)*
