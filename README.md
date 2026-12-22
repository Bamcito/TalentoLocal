# TalentoLocal

Aplicación social educativa para compartir apuntes, tutoriales, proyectos y recursos de aprendizaje. Incluye una API REST en Kotlin/Spring Boot, una base de datos PostgreSQL versionada con Flyway y una app Android nativa en Kotlin + Jetpack Compose.

> **Estado:** MVP funcional y verificado de extremo a extremo en emulador Android contra el backend real y PostgreSQL.
>
> **¿Solo quieres ejecutarlo?** Sigue `GUIA-RAPIDA.md` (Docker o JDK + PostgreSQL en pocos pasos).

---

## 1. Funcionalidades del MVP

- Registro, inicio de sesión, cierre de sesión y sesión persistente (JWT + DataStore).
- Perfil editable: nombre, biografía, institución, carrera, ciudad y foto.
- CRUD de publicaciones educativas con categoría, tipo de contenido, etiquetas, imagen y enlace externo.
- Feed paginado ordenado por fecha de publicación.
- Búsqueda por título o contenido y filtros por categoría y tipo de contenido.
- Me gusta, comentarios y publicaciones guardadas.
- Gestión de publicaciones propias (editar y eliminar con confirmación).
- Perfil público con datos limitados (sin correo) y publicaciones del autor.
- Roles `USUARIO` y `ADMINISTRADOR` con endpoints administrativos protegidos.
- UI completamente en español, Material 3, estados de carga, error y vacío.
- Navegación inferior: **Inicio, Explorar, Publicar, Guardados, Perfil**.

Fuera del alcance del MVP: ofertas de empleo, empresas, mensajería, LMS, pagos, IA, notificaciones push, grupos privados, gamificación, analítica y versión web.

---

## 2. Tecnologías

### Backend

| Componente | Versión / tecnología |
|---|---|
| Lenguaje | Kotlin 2.2.10 (JVM 17) |
| Framework | Spring Boot 3.5.16 |
| Seguridad | Spring Security + JWT HS256 (JJWT 0.12.6) + BCrypt |
| Persistencia | Spring Data JPA / Hibernate (validación de esquema) |
| Validación | Jakarta Bean Validation |
| Base de datos | PostgreSQL 18 |
| Migraciones | Flyway (V1–V3) |
| Documentación API | Springdoc OpenAPI 2.8.17 / Swagger UI |
| Build | Gradle 9.5.0 (wrapper) |
| Pruebas | JUnit 5 + Spring Boot Test + MockMvc |

### Android

| Componente | Versión / tecnología |
|---|---|
| Lenguaje | Kotlin 2.2.10 |
| UI | Jetpack Compose + Material 3 |
| Arquitectura | MVVM + ViewModel + StateFlow |
| Navegación | Navigation Compose |
| Red | Retrofit 2.11.0 + OkHttp + Kotlin Serialization 1.9.0 |
| Sesión | DataStore Preferences |
| Imágenes | Coil |
| SDK | compileSdk/targetSdk 37, minSdk 26 |
| Build | AGP 9.3.3 / Gradle 9.5.0 |

---

## 3. Estructura del proyecto

```text
TalentoLocal/
├── backend/
│   ├── src/main/kotlin/com/talentolocal/
│   │   ├── config/          # Seguridad, JWT, OpenAPI, CORS
│   │   ├── controller/      # Endpoints REST
│   │   ├── dto/             # Contratos de entrada/salida
│   │   ├── entity/          # Entidades JPA
│   │   ├── exception/       # Errores centralizados
│   │   ├── mapper/          # Entidad ↔ DTO
│   │   ├── repository/      # Repositorios Spring Data
│   │   └── service/         # Reglas de negocio
│   ├── src/main/resources/
│   │   ├── application.yml
│   │   └── db/migration/    # V1 esquema, V2 categorías, V3 datos demo
│   ├── src/test/            # Pruebas de integración
│   ├── Dockerfile
│   └── build.gradle.kts
├── android/
│   └── app/src/main/kotlin/com/talentolocal/app/
│       ├── core/            # Red, sesión, navegación, tema, componentes
│       └── features/        # auth, feed, search, detail, editor, profile, saved, settings
├── docs/
│   ├── tecnica/             # Documentación formal: arquitectura, backend, Android, datos, API, seguridad, operación y pruebas
│   ├── modelo-datos.md      # Diagrama ER y modelo relacional
│   ├── guia-tecnica.md      # Qué hace cada archivo y qué rompe si se cambia
│   └── codigo/              # Explicación línea por línea (backend 00-07, Android 08-09)
├── scripts/                 # Utilidades PowerShell (Windows)
├── docker-compose.yml
├── .env.example
├── .gitignore
└── README.md
```

---

## 4. Requisitos previos

- **JDK 17 o superior** (probado con JDK 17–25; bytecode objetivo 17).
- **PostgreSQL 18** local o Docker.
- **Android Studio** (o SDK de Android con `ANDROID_HOME` definido) y un emulador/dispositivo con API 26+.
- **Git**.
- Opcional: Docker Desktop para levantar todo con Compose.

---

## 5. Puesta en marcha

### 5.1 Variables de entorno

Copie `.env.example` a `.env` y ajuste los valores. Para desarrollo local los valores por defecto de `application.yml` ya funcionan con la base descrita abajo.

| Variable | Descripción | Valor por defecto |
|---|---|---|
| `SERVER_PORT` | Puerto HTTP del backend | `8080` |
| `DB_URL` | JDBC de PostgreSQL | `jdbc:postgresql://localhost:5433/talentolocal` |
| `DB_USER` | Usuario de base de datos | `talentolocal` |
| `DB_PASSWORD` | Contraseña de base de datos | `TalentoLocal_2026*` |
| `JWT_SECRET` | Secreto HS256 (mínimo 32 bytes) | Solo valor de desarrollo |
| `JWT_EXPIRATION_MS` | Vigencia del token | `86400000` (24 h) |
| `CORS_ALLOWED_ORIGINS` | Orígenes permitidos separados por coma | `http://localhost:3000,http://localhost:5173` |
| `TEST_DB_URL` | Base usada por las pruebas | `jdbc:postgresql://localhost:5433/talentolocal_test` |

> En producción es obligatorio definir `JWT_SECRET` y una contraseña de base de datos propia. El secreto incluido en `application.yml` es exclusivamente para desarrollo.

### 5.2 Opción A: Docker Compose (recomendada)

```bash
docker compose up --build
```

Esto levanta:

- PostgreSQL 18 en `localhost:5433` (base `talentolocal`).
- Backend en `http://localhost:8080`, aplicando las migraciones Flyway al iniciar.

Para detener:

```bash
docker compose down
```

Para borrar también los datos:

```bash
docker compose down -v
```

### 5.3 Opción B: PostgreSQL local + backend con Gradle

1. Cree la base de datos y el usuario (una sola vez):

```sql
CREATE USER talentolocal WITH PASSWORD 'TalentoLocal_2026*';
CREATE DATABASE talentolocal OWNER talentolocal;
CREATE DATABASE talentolocal_test OWNER talentolocal;
```

2. Inicie el backend:

```powershell
cd backend
$env:JAVA_HOME="C:\Program Files\Java\jdk-21"   # cualquier JDK 17+
.\gradlew.bat bootRun
```

En Linux/macOS:

```bash
cd backend
JAVA_HOME=/ruta/al/jdk17 ./gradlew bootRun
```

3. Verifique:

- API: `http://localhost:8080/api/v1`
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`
- Salud: `http://localhost:8080/actuator/health`

> **Abrir el backend en el IDE:** Gradle 9.5.0 funciona con JDK 17–25, así que normalmente no hay que configurar nada. Si el IDE usa un JDK anterior a 17, configure *Settings → Build, Execution, Deployment → Build Tools → Gradle → Gradle JVM* con un JDK 17+, o copie `backend/gradle.properties.example` como `backend/gradle.properties` y ajuste la ruta. El archivo `gradle.properties` no se versiona porque la ruta del JDK es propia de cada equipo.

#### Abrir la base de datos con una herramienta gráfica

El clúster local escucha en el puerto **5433** (no en el 5432 por defecto), por eso las herramientas no lo detectan solas: la conexión se crea a mano con estos datos.

| Campo | Valor |
| --- | --- |
| Motor | PostgreSQL |
| Host | `localhost` |
| Puerto | `5433` |
| Base de datos | `talentolocal` |
| Usuario | `talentolocal` |
| Contraseña | `TalentoLocal_2026*` |

**DBeaver**

1. *Base de datos → Nueva conexión* (o el icono del enchufe con el `+`) → seleccione **PostgreSQL** → *Siguiente*.
2. Complete los campos de la tabla anterior.
3. Pulse *Probar conexión*: la primera vez descarga el driver JDBC y luego muestra "Conectado".
4. *Finalizar* y expanda `talentolocal → public → Tablas` para ver `usuarios`, `categorias`, `publicaciones`, `comentarios`, `me_gusta` y `publicaciones_guardadas`.

**psql (consola)**

```powershell
$env:PGPASSWORD="TalentoLocal_2026*"
& "C:\Program Files\PostgreSQL\18\bin\psql.exe" -h localhost -p 5433 -U talentolocal -d talentolocal
```

```sql
\dt                                    -- lista las tablas
SELECT id, correo, nombre FROM usuarios;
SELECT id, titulo, estado FROM publicaciones;
```

> En este equipo **no está instalado pgAdmin**; DBeaver o `psql` cubren la misma función. Si prefiere pgAdmin, instálelo desde <https://www.pgadmin.org/download/> y registre el servidor con los mismos datos (puerto 5433).

### 5.4 Android

1. Abra la carpeta `android/` en Android Studio o compile por consola:

```powershell
cd android
$env:ANDROID_HOME="$env:LOCALAPPDATA\Android\Sdk"
.\gradlew.bat assembleDebug
```

2. El APK se genera en `android/app/build/outputs/apk/debug/app-debug.apk`.

3. Instálelo en un emulador/dispositivo:

```powershell
adb install -r android\app\build\outputs\apk\debug\app-debug.apk
```

La app elige sola el servidor al arrancar: prueba la IP local del PC (detectada al compilar), la dirección del emulador (`10.0.2.2`) y `127.0.0.1`. Por eso el mismo APK funciona en emulador y en celular físico conectado a la misma red, sin escribir IPs. Para forzar otra URL:

```powershell
cd android
.\gradlew.bat assembleDebug -PAPI_BASE_URL=http://192.168.1.50:8080/api/v1/
```

> **Android 16+:** la app solicita el permiso `ACCESS_LOCAL_NETWORK` al abrirse. Es necesario para acceder al backend por la red local (IP del PC o `10.0.2.2`). Si se rechaza, el inicio de sesión mostrará un error de conexión.

### 5.5 Cuentas de demostración

Creadas por la migración `V3__datos_demostracion.sql`:

| Correo | Contraseña | Rol |
|---|---|---|
| `ana@talentolocal.co` | `Talento123*` | USUARIO |
| `carlos@talentolocal.co` | `Talento123*` | USUARIO |
| `admin@talentolocal.co` | `Admin123*` | ADMINISTRADOR |

> Cambie o elimine estas cuentas antes de un despliegue real.

---

## 6. Documentación de la API

Con el backend en ejecución:

- **Swagger UI:** `http://localhost:8080/swagger-ui.html`
- **OpenAPI JSON:** `http://localhost:8080/v3/api-docs`

Resumen de endpoints:

| Método | Ruta | Descripción | Autenticación |
|---|---|---|---|
| POST | `/api/v1/auth/register` | Registro | Pública |
| POST | `/api/v1/auth/login` | Inicio de sesión | Pública |
| GET | `/api/v1/users/me` | Perfil propio | JWT |
| PUT | `/api/v1/users/me` | Actualizar perfil | JWT |
| GET | `/api/v1/users/{id}` | Perfil público limitado | Pública |
| GET | `/api/v1/users/me/posts` | Mis publicaciones | JWT |
| GET | `/api/v1/users/me/saved` | Mis guardados | JWT |
| GET | `/api/v1/posts` | Feed / búsqueda / filtros | Pública (personaliza si hay JWT) |
| GET | `/api/v1/posts/{id}` | Detalle | Pública (personaliza si hay JWT) |
| GET | `/api/v1/posts/user/{userId}` | Publicaciones de un autor | Pública |
| POST | `/api/v1/posts` | Crear publicación | JWT |
| PUT | `/api/v1/posts/{id}` | Editar (solo autor) | JWT |
| DELETE | `/api/v1/posts/{id}` | Eliminar lógicamente (autor o admin) | JWT |
| POST/DELETE | `/api/v1/posts/{id}/like` | Dar/quitar me gusta | JWT |
| POST/DELETE | `/api/v1/posts/{id}/save` | Guardar/quitar guardado | JWT |
| GET/POST | `/api/v1/posts/{postId}/comments` | Listar/crear comentarios | GET pública, POST JWT |
| DELETE | `/api/v1/comments/{commentId}` | Eliminar comentario (autor o admin) | JWT |
| GET | `/api/v1/categories` | Categorías | Pública |
| GET | `/api/v1/tags` | Etiquetas | Pública |
| GET | `/api/v1/admin/users` | Listar usuarios | ADMINISTRADOR |
| PATCH | `/api/v1/admin/users/{id}/activo` | Activar/desactivar usuario | ADMINISTRADOR |
| GET | `/api/v1/admin/posts` | Listar publicaciones | ADMINISTRADOR |
| PATCH | `/api/v1/admin/posts/{id}/estado` | Cambiar estado de publicación | ADMINISTRADOR |

Ejemplo de login:

```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"correo":"ana@talentolocal.co","password":"Talento123*"}'
```

La respuesta incluye `token`; envíelo como `Authorization: Bearer <token>`.

Los errores usan un formato uniforme:

```json
{
  "fecha": "2026-11-01T00:00:00Z",
  "estado": 400,
  "error": "Solicitud incorrecta",
  "mensaje": "Datos inválidos",
  "ruta": "/api/v1/posts",
  "erroresCampo": { "titulo": "El título es obligatorio" }
}
```

### 6.1 Documentación técnica formal

La carpeta [`docs/tecnica/`](docs/tecnica/README.md) contiene la documentación de arquitectura y diseño
alineada con IEEE 1016, arc42 y C4:

| Documento | Contenido |
| --- | --- |
| [`docs/tecnica/01-vision-y-alcance.md`](docs/tecnica/01-vision-y-alcance.md) | Visión, alcance, actores, casos de uso y requisitos |
| [`docs/tecnica/02-arquitectura.md`](docs/tecnica/02-arquitectura.md) | Vistas C4, flujos, decisiones y riesgos |
| [`docs/tecnica/03-backend.md`](docs/tecnica/03-backend.md) | Capas, servicios, reglas, DTO y persistencia |
| [`docs/tecnica/04-frontend-android.md`](docs/tecnica/04-frontend-android.md) | Arranque, navegación, estado, red y pantallas |
| [`docs/tecnica/05-base-de-datos.md`](docs/tecnica/05-base-de-datos.md) | Modelo relacional, diccionario de datos e índices |
| [`docs/tecnica/06-interfaces.md`](docs/tecnica/06-interfaces.md) | Contratos HTTP y ejemplos |
| [`docs/tecnica/07-seguridad.md`](docs/tecnica/07-seguridad.md) | Autenticación, autorización y riesgos |
| [`docs/tecnica/08-operacion-despliegue.md`](docs/tecnica/08-operacion-despliegue.md) | Entornos, configuración, respaldo y diagnóstico |
| [`docs/tecnica/09-pruebas-y-calidad.md`](docs/tecnica/09-pruebas-y-calidad.md) | Pruebas, cobertura y deuda técnica |
| [`docs/tecnica/10-trazabilidad.md`](docs/tecnica/10-trazabilidad.md) | Requisitos → código → API → datos → pruebas |

---

## 7. Modelo de datos

Diagrama entidad-relación (Mermaid):

```mermaid
erDiagram
    USUARIOS ||--o{ PUBLICACIONES : "publica"
    USUARIOS ||--o{ COMENTARIOS : "escribe"
    USUARIOS ||--o{ ME_GUSTA : "reacciona"
    USUARIOS ||--o{ PUBLICACIONES_GUARDADAS : "guarda"
    CATEGORIAS ||--o{ PUBLICACIONES : "clasifica"
    PUBLICACIONES ||--o{ COMENTARIOS : "recibe"
    PUBLICACIONES ||--o{ ME_GUSTA : "recibe"
    PUBLICACIONES ||--o{ PUBLICACIONES_GUARDADAS : "es guardada"
    PUBLICACIONES ||--o{ PUBLICACION_ETIQUETAS : "tiene"
    ETIQUETAS ||--o{ PUBLICACION_ETIQUETAS : "etiqueta"

    USUARIOS {
        bigint id PK
        varchar nombre
        varchar correo UK
        varchar password_hash
        varchar rol
        varchar biografia
        varchar foto_url
        varchar institucion
        varchar carrera
        varchar ciudad
        boolean activo
        timestamptz created_at
        timestamptz updated_at
    }
    CATEGORIAS {
        bigint id PK
        varchar nombre UK
        varchar descripcion
    }
    PUBLICACIONES {
        bigint id PK
        bigint usuario_id FK
        bigint categoria_id FK
        varchar titulo
        varchar descripcion
        text contenido
        varchar tipo_contenido
        varchar imagen_url
        varchar enlace_externo
        varchar estado
        timestamptz created_at
        timestamptz updated_at
    }
    ETIQUETAS {
        bigint id PK
        varchar nombre UK
    }
    PUBLICACION_ETIQUETAS {
        bigint publicacion_id PK, FK
        bigint etiqueta_id PK, FK
    }
    COMENTARIOS {
        bigint id PK
        bigint publicacion_id FK
        bigint usuario_id FK
        varchar contenido
        timestamptz created_at
        timestamptz updated_at
    }
    ME_GUSTA {
        bigint id PK
        bigint publicacion_id FK
        bigint usuario_id FK
        timestamptz created_at
    }
    PUBLICACIONES_GUARDADAS {
        bigint id PK
        bigint publicacion_id FK
        bigint usuario_id FK
        timestamptz created_at
    }
```

Descripción detallada de tablas, restricciones e índices: [`docs/modelo-datos.md`](docs/modelo-datos.md).
Explicación archivo por archivo (y qué se rompe si se modifica o se borra): [`docs/guia-tecnica.md`](docs/guia-tecnica.md).

Explicación **línea por línea**, con el porqué de cada bloque y qué pasa si se modifica o se borra:
[`docs/codigo/00-como-leer.md`](docs/codigo/00-como-leer.md) (índice de la colección).

Decisiones relevantes:

- Claves primarias `BIGINT IDENTITY` por simplicidad y rendimiento en el MVP; los identificadores son internos y no se exponen como datos sensibles.
- Correo único con índice `LOWER(correo)` para evitar duplicados por mayúsculas.
- `me_gusta` y `publicaciones_guardadas` tienen restricción única `(publicacion_id, usuario_id)`.
- Etiquetas normalizadas en `etiquetas` + tabla puente; no se almacenan listas separadas por comas.
- Publicaciones con borrado lógico (`estado = 'ELIMINADA'`); comentarios e interacciones se eliminan en cascada cuando corresponde.
- Todas las marcas de tiempo son `TIMESTAMPTZ` y se manejan en UTC.
- Triggers actualizan `updated_at` incluso ante cambios fuera de la aplicación.

---

## 8. Migraciones

Las migraciones están en `backend/src/main/resources/db/migration` y se aplican automáticamente al iniciar el backend (`spring.flyway.enabled=true`).

| Versión | Archivo | Contenido |
|---|---|---|
| V1 | `V1__esquema_inicial.sql` | Tablas, FKs, checks, índices, extensiones y triggers |
| V2 | `V2__categorias_iniciales.sql` | 10 categorías iniciales |
| V3 | `V3__datos_demostracion.sql` | Usuarios, publicaciones e interacciones de demostración |

Reglas para nuevas migraciones:

1. Cree un archivo nuevo con el patrón `V4__descripcion.sql`; nunca modifique una migración ya aplicada.
2. Use SQL compatible con PostgreSQL 18.
3. Mantenga los cambios compatibles con `hibernate.ddl-auto=validate`.
4. Pruebe en una base limpia y en la base de pruebas.

Para inspeccionar el historial:

```sql
SELECT installed_rank, version, description, success
FROM flyway_schema_history
ORDER BY installed_rank;
```

Si necesita reiniciar una base de desarrollo, elimine el esquema y vuelva a iniciar el backend; Flyway recreará todo:

```sql
DROP SCHEMA public CASCADE;
CREATE SCHEMA public;
```

> No ejecute esa sentencia en producción.

---

## 9. Pruebas

### 9.1 Backend

Las pruebas de integración usan una base PostgreSQL real (`talentolocal_test`) y cubren:

- Registro, login y acceso a endpoints protegidos.
- Creación, búsqueda, edición y eliminación de publicaciones.
- Me gusta, comentarios y guardados, incluyendo duplicados.
- Errores de validación, credenciales inválidas, correo duplicado y recursos inexistentes.
- Permisos de administrador frente a usuario normal.

Ejecutar:

```powershell
cd backend
$env:JAVA_HOME="C:\Program Files\Java\jdk-21"   # cualquier JDK 17+
.\gradlew.bat test --no-daemon --console=plain
```

En Linux/macOS:

```bash
cd backend
JAVA_HOME=/ruta/al/jdk17 ./gradlew test --no-daemon
```

Resultado verificado en este entorno: **3 pruebas, 0 fallos, 0 errores** (`FlujoPrincipalIntegrationTest`).

### 9.2 Android

Compilación verificada:

```powershell
cd android
$env:ANDROID_HOME="$env:LOCALAPPDATA\Android\Sdk"
.\gradlew.bat assembleDebug --no-daemon --console=plain
```

Resultado verificado: **BUILD SUCCESSFUL** y APK funcional instalado en emulador API 37.

### 9.3 Verificación manual realizada

Flujo comprobado en el emulador contra el backend y PostgreSQL reales:

1. Registro de una cuenta nueva y sesión automática.
2. Cierre de sesión y nuevo inicio de sesión con cuenta demo.
3. Persistencia de sesión tras cerrar y reabrir la app.
4. Creación de una publicación desde la UI.
5. Aparición inmediata en el feed y en el perfil.
6. Me gusta y comentario desde el detalle.
7. Guardado y aparición en la pestaña **Guardados**.
8. Búsqueda por texto en **Explorar**.
9. Edición de una publicación propia.
10. Eliminación con diálogo de confirmación y verificación en base de datos (`estado = 'ELIMINADA'`).
11. Edición del perfil y persistencia de la biografía.

---

## 10. Seguridad

- Contraseñas con **BCrypt**; nunca se almacenan ni registran en texto plano.
- JWT firmado con **HMAC-SHA** y secreto configurable por entorno, expiración de 24 h por defecto.
- Endpoints protegidos por rol y verificación de propiedad (solo el autor edita/elimina su publicación; autor o admin elimina comentarios).
- Perfil público sin correo ni datos sensibles.
- Validación de entrada con Bean Validation y restricciones en base de datos.
- Errores centralizados que no exponen trazas ni detalles internos.
- `open-in-view` desactivado y `ddl-auto=validate`.
- El logging HTTP de Android solo está activo en builds `debug` y no registra cuerpos con credenciales.
- Secretos mediante variables de entorno; `.env` está excluido de Git.

Recomendaciones antes de producción:

- Definir un `JWT_SECRET` largo y aleatorio.
- Servir la API exclusivamente por HTTPS.
- Restringir CORS a los orígenes reales.
- Rotar/eliminar las cuentas demo.
- Añadir rate limiting en autenticación.
- Configurar backups y monitoreo de PostgreSQL.

---

## 11. Limitaciones conocidas

- El MVP no incluye recuperación de contraseña ni verificación de correo.
- No hay subida de archivos: las imágenes se referencian por URL.
- El feed usa paginación por número de página, no cursor; suficiente para el volumen del MVP.
- No hay notificaciones push ni mensajería.
- La app Android no incluye pruebas instrumentadas automatizadas; la verificación fue manual en emulador.
- La UI administrativa no está implementada; solo existen los endpoints y permisos.
- El borrado de publicaciones es lógico; no se purgan datos automáticamente.
- La configuración de red de Android asume HTTP en desarrollo; en producción debe usarse HTTPS y desactivar tráfico en claro.
- El proyecto fue probado en Windows con PostgreSQL 18 y emulador Pixel 7 (API 37). No se verificó en dispositivos físicos ni en otras versiones de Android.
- La configuración de Docker Compose está incluida y validada sintácticamente (`docker compose config`), pero la imagen no se construyó en este entorno porque el daemon de Docker no estaba disponible. La ruta principal verificada fue PostgreSQL local + backend con Gradle.

---

## 12. Scripts de apoyo (Windows)

```powershell
# Iniciar el clúster PostgreSQL local del proyecto (puerto 5433)
.\scripts\start-postgres.ps1

# Detenerlo
.\scripts\stop-postgres.ps1

# Compilar y ejecutar el backend
.\scripts\run-backend.ps1

# Compilar e instalar la app en el emulador conectado
.\scripts\run-android.ps1
```

Los scripts asumen la estructura de este repositorio y las rutas de PostgreSQL/JDK indicadas en la sección de requisitos. Puede ajustarlas con parámetros o variables de entorno.

---

## 13. Compartir el proyecto

El proyecto se comparte como **repositorio Git** (recomendado) o como **ZIP**. En ambos casos quedan fuera
automáticamente los archivos que no deben viajar:

- `.local/`: datos del PostgreSQL local del equipo (~75 MB, no sirven en otra máquina).
- `build/`, `.gradle/`, `local.properties`, `.idea/`: artefactos de compilación y configuración del IDE.
- `backend/gradle.properties`: ruta del JDK de este equipo (ver `gradle.properties.example`).

### Opción 1: GitHub

```bash
git remote add origin https://github.com/<usuario>/talentolocal.git
git push -u origin main
```

- Repositorio **público**: cualquiera lo clona con `git clone <url>`.
- Repositorio **privado**: agregue a la persona en *Settings → Collaborators*.

### Opción 2: ZIP

```powershell
git archive --format=zip HEAD -o "..\TalentoLocal.zip"
```

El ZIP contiene solo los archivos versionados (código, migraciones, documentación, scripts y Docker),
pesa unos pocos MB y la persona solo tiene que descomprimirlo.

### Qué hace la persona que lo recibe

1. Descomprime el ZIP o clona el repositorio.
2. Abre `GUIA-RAPIDA.md` y elige un camino: **A. Docker** (recomendado, sin instalar Java ni PostgreSQL) o
   **B. JDK + PostgreSQL**.
3. Las tablas y los datos de demostración se crean solos con Flyway al arrancar el backend.

> Si el repositorio va a quedar accesible en internet, cambie `JWT_SECRET` y la contraseña de PostgreSQL
> antes de publicarlo.

---

## 14. Licencia y uso

Proyecto académico de demostración. El contenido publicado en la aplicación es responsabilidad de su autor.
