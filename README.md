# Backend Tienda - Desarrollo Fullstack II (Spring Boot + JWT + Swagger)

API REST en **Java 17 + Spring Boot 3.4 + Maven** siguiendo arquitectura clásica por capas (`controller`, `service`, `repository`, `entity`, `dto`, `security`, `config`, `exception`).

## 1. Cómo ejecutar

Desde la carpeta que contiene `pom.xml`, define `JWT_SECRET` con una clave aleatoria Base64 de al menos 32 bytes. En PowerShell puedes generarla para la terminal actual:

```powershell
$bytes = New-Object byte[] 32
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($bytes)
$rng.Dispose()
$env:JWT_SECRET = [Convert]::ToBase64String($bytes)
mvn spring-boot:run
```

Conserva la misma clave entre reinicios para mantener la validez de los JWT emitidos. Para la demostración local con usuarios precargados y consola H2 ejecuta `mvn "-Dspring-boot.run.profiles=demo" spring-boot:run`. Este perfil utiliza una base persistente separada.

El servidor se levanta en: **http://localhost:8080**

- **Swagger UI:** http://localhost:8080/swagger-ui.html
- **Consola H2 (perfil demo):** http://localhost:8080/h2-console (JDBC URL: `jdbc:h2:file:./datos/tiendadb-demo`, usuario: `sa`, contraseña vacía)

> Para cambiar a **MySQL**, comenta el bloque H2 y descomenta el bloque MySQL en `src/main/resources/application.properties`.

## 2. Usuarios de prueba precargados (`DataInitializer`)

Todas las contraseñas se almacenan cifradas con **BCrypt**:

| Rol | Correo | Contraseña | Permisos principales |
|---|---|---|---|
| **ADMINISTRADOR** | `admin@duoc.cl` | `admin123` | Acceso total (usuarios, categorías, productos v1/v2, boletas) |
| **VENDEDOR** | `vendedor@duoc.cl` | `vend123` | Consulta de productos, stock crítico y boletas (sin editar ni comprar) |
| **CLIENTE** | `cliente@duoc.cl` | `clie123` | Consulta de catálogo, creación y consulta de sus propias boletas |

## 3. Endpoints principales (prefijo común `/api`)

- **Autenticación (`/v1/auth`)**
  - `POST /v1/auth/login` devuelve `token` y `tokenRenovacion`.
  - `POST /v1/auth/renovar` acepta `{"tokenRenovacion":"..."}` y devuelve un par nuevo. Cada token de renovación se consume una vez, dentro de las 24 horas del ingreso.
  - `POST /v1/auth/register` (público, registra siempre como `CLIENTE`)
  - `GET /v1/auth/me` (requiere JWT)
- **Productos v1 (`/v1/productos`)** — compatible con el formato JSON del frontend (`codigo`, `nombre`, `descripcion`, `precio`, `stock`, `critico`, `categoria`, `imagen`)
  - `GET /v1/productos`, `GET /v1/productos/{id}`, `GET /v1/productos/codigo/{codigo}`
  - `POST /v1/productos`, `PUT /v1/productos/{id}`, `DELETE /v1/productos/{id}` (`ADMINISTRADOR`)
- **Productos v2 (`/v2/productos`)** — versión evolucionada con filtros (`?categoria=`, `?soloDisponibles=`, `?buscar=`), indicadores (`disponible`, `stockCritico`), detalle completo de categoría y `GET /v2/productos/stock-critico` (`ADMINISTRADOR` / `VENDEDOR`)
- **Categorías (`/v1/categorias`)** — CRUD completo (`GET` público, escritura `ADMINISTRADOR`)
- **Boletas (`/v1/boletas`)**
  - `POST /v1/boletas` (`CLIENTE` / `ADMINISTRADOR`): valida y descuenta stock en transacción `@Transactional`
  - `GET /v1/boletas` (`ADMINISTRADOR` / `VENDEDOR`)
  - `GET /v1/boletas/mis-boletas` (usuario autenticado)
  - `GET /v1/boletas/{id}` (`ADMINISTRADOR` / `VENDEDOR`, o `CLIENTE` solo si es su propia boleta)
  - `DELETE /v1/boletas/{id}` (`ADMINISTRADOR`)
- **Usuarios (`/v1/usuarios`)** — CRUD completo (`ADMINISTRADOR`)
