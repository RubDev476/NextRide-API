# Next Ride — API & Backoffice Administrativo

Backend full-featured para la plataforma de vehículos seminuevos **Next Ride** ([Frontend Next.js](https://github.com/RubDev476/RE-Cars)). Combina una **API REST stateless** (consumida por el catálogo público con filtros avanzados) y un **Panel Administrativo SSR (Thymeleaf)** con control de acceso basado en roles (RBAC), paginación en servidor, gestión de catálogos, subida de imágenes a Cloudinary con fallback automático y migraciones versionadas con Flyway.

---

## 📌 Tabla de Contenidos

- [Enlaces Rápidos](#-enlaces-rápidos)
- [Notas Previas](#-notas-previas)
- [Stack Tecnológico](#-stack-tecnológico)
- [Arquitectura (Package-by-Feature)](#-arquitectura-package-by-feature)
- [Seguridad y Control de Acceso (RBAC)](#-seguridad-y-control-de-acceso-rbac)
- [Contrato JSON Unificado y Endpoints](#-contrato-json-unificado-y-endpoints)
- [Instalación y Ejecución Rápida (Docker)](#-instalación-y-ejecución-rápida-docker)
- [Pruebas Automatizadas](#-pruebas-automatizadas)

---

## 🔗 Enlaces Rápidos

- **Repositorio Frontend (Next.js):** https://github.com/RubDev476/RE-Cars
- **Demo Frontend:** https://re-cars.vercel.app/

## 🧭 Notas Previas

- **Arranque en un comando:** Docker Compose levanta MySQL 8.4 y la aplicación Spring Boot; **Flyway** crea automáticamente el esquema (`V1`–`V4`) y carga los 6 catálogos y 29 vehículos iniciales (sin importaciones manuales de CSV).
- **Imágenes sin configuración obligatoria:** Si no se definen credenciales de **Cloudinary** en `.env`, el backend activa automáticamente un servicio *fallback* (`PlaceholderImageStorageService`) que valida el archivo subido y asigna una imagen de automóvil de Unsplash para que cualquier persona pueda probar el flujo completo del panel administrativo de inmediato.
- **Perfiles `dev` y `prod`:** El perfil `dev` ofrece valores por defecto seguros para desarrollo local y Swagger UI habilitado. El perfil `prod` implementa política *fail-fast* (falla al arrancar si falta algún secreto obligatorio), desactiva Swagger y refuerza las cookies de sesión (`HttpOnly`, `Secure`, `SameSite=Lax`).

## 🛠️ Stack Tecnológico

| Categoría | Tecnologías |
| --- | --- |
| **Core** | Java 25, Spring Boot 4.1.1, Spring Web MVC, Spring Data JPA, Jakarta Bean Validation |
| **Seguridad** | Spring Security (doble `SecurityFilterChain`), BCrypt, CSRF, API Key en tiempo constante |
| **Rate Limiting** | Bucket4j 8.21 + Caffeine Cache (evita fugas de memoria por IP) |
| **Base de Datos** | MySQL 8.4, Flyway (`flyway-mysql`) con migraciones SQL versionadas |
| **Backoffice SSR** | Thymeleaf + CSS modular (*Carbon & Racing Crimson*, diseño responsive) |
| **Almacenamiento** | Cloudinary HTTP5 SDK 2.3.2 + fallback automático de Unsplash |
| **Documentación** | SpringDoc OpenAPI 3.1 (Swagger UI) |
| **Infraestructura** | Docker (build multi-stage con usuario no-root) & Docker Compose |
| **Testing** | JUnit 5, Mockito, Spring MockMvc (`@WebMvcTest`) y Spring Security Test |

## 🏗️ Arquitectura (Package-by-Feature)

El proyecto sigue una arquitectura orientada a dominio (*Package-by-Feature*), evitando el acoplamiento horizontal y separando las responsabilidades de negocio, seguridad e infraestructura:

```text
NextRide-API/
├── Dockerfile                              # Multi-stage (Maven JDK 25 -> JRE 25, usuario no-root)
├── docker-compose.yml                      # MySQL 8.4 (volumen persistente + healthcheck) + API
├── .env.example                            # Plantilla de variables de entorno
└── src/
    ├── main/
    │   ├── java/com/rubdev476/next_ride/
    │   │   ├── auth/
    │   │   │   ├── admin/                  # AdminUserInitializer, CreateUserFormDTO, UserAdminController & Service
    │   │   │   ├── login/                  # AuthWebController (/login) & CustomUserDetailsService
    │   │   │   └── user/                   # Entidad User, enum Role (RBAC) & UserRepository
    │   │   ├── car/
    │   │   │   ├── admin/                  # CarAdminController, CarFormDTO, CarCatalogOptions & InventoryStats
    │   │   │   ├── api/                    # CarRestController (/api/cars) & CarDTO
    │   │   │   └── domain/                 # Entidad Car, CarRepository & CarService
    │   │   ├── catalog/                    # Catálogos (brand, color, transmission, body, fuel, finish) + CatalogAdminController
    │   │   ├── security/                   # SecurityConfig (2 cadenas), ApiKeyFilter, GlobalRateLimitFilter
    │   │   └── common/
    │   │       ├── config/                 # OpenApiConfig (Swagger + API Key)
    │   │       ├── dto/                    # ApiResponse<T> unificado
    │   │       ├── exception/              # GlobalExceptionHandler (@RestControllerAdvice) & ResourceNotFoundException
    │   │       ├── storage/                # ImageStorageService, CloudinaryImageStorageService, Placeholder fallback
    │   │       ├── util/                   # ErrorResponseWriter (Jackson 3)
    │   │       └── web/                    # AdminModelAdvice (contexto global Thymeleaf)
    │   └── resources/
    │       ├── application.yaml            # Configuración base / perfil dev
    │       ├── application-prod.yaml       # Perfil producción fail-fast
    │       ├── db/migration/               # V1 (schema), V2 (seed), V3 (users), V4 (super_admin)
    │       ├── static/css/admin.css        # Tema oscuro Carbon & Racing Crimson
    │       └── templates/                  # Vistas Thymeleaf (login, cars, catalogs, users, 403)
    └── test/
        └── java/com/rubdev476/next_ride/   # 5 suites automatizadas (33 tests, sin dependencia de MySQL)
```

## 🔐 Seguridad y Control de Acceso (RBAC)

### Doble `SecurityFilterChain`

1. **Cadena 1 — API REST (`/api/**`, `@Order(1)`):**
   - Sesión `STATELESS`, CSRF deshabilitado y CORS restringido a orígenes configurados (`CORS_ALLOWED_ORIGINS`).
   - **Rate Limiting** con Bucket4j + Caffeine (`maximumSize=10,000`, `expireAfterAccess=15m`) con resolución de IP real detrás de proxy (`X-Forwarded-For`).
   - **API Key** mediante header `x-api-key` validado en tiempo constante (`MessageDigest.isEqual`) para prevenir ataques de temporización, asignando `ROLE_API_CLIENT`.
2. **Cadena 2 — Backoffice Web (`/admin/**`, `@Order(2)`):**
   - Sesión stateful con protección **CSRF** habilitada, contraseñas hasheadas con **BCrypt**, login personalizado (`/login`) y página de acceso denegado (`/error/403`).

### Matriz de Roles Jerárquicos

| Acción / Módulo | `ROLE_EMPLOYEE` | `ROLE_ADMIN` | `ROLE_SUPER_ADMIN` |
| --- | :---: | :---: | :---: |
| Ver inventario, crear y editar vehículos (`/admin/cars`) | ✅ | ✅ | ✅ |
| Eliminar vehículos | ❌ | ✅ | ✅ |
| Crear marcas y colores (`/admin/catalogs`) | ✅ | ✅ | ✅ |
| Editar y eliminar marcas/colores (con protección FK) | ❌ | ✅ | ✅ |
| Gestionar usuarios `EMPLOYEE` (`/admin/users`) | ❌ | ✅ | ✅ |
| Promover / degradar `ADMIN ↔ EMPLOYEE` y gestionar `ADMIN`s | ❌ | ❌ | ✅ |

## 📡 Contrato JSON Unificado y Endpoints

Todas las respuestas REST (tanto exitosas `200` como errores `400`, `401`, `404`, `429`, `500`) comparten el mismo envoltorio `ApiResponse<T>`:

```json
{
  "error": false,
  "message": "Cars retrieved successfully",
  "path": "/api/cars",
  "status": 200,
  "data": [
    {
      "carId": 1,
      "year": 2022,
      "doors": 4,
      "mileage": 32000,
      "price": 24500.00,
      "imgUrl": "https://...",
      "model": "Civic",
      "transmission": "Automatic",
      "color": "White",
      "brand": "Honda"
    }
  ]
}
```

### Endpoints REST (`/api/**` — requieren header `x-api-key`)

| Método | Ruta | Descripción |
| --- | --- | --- |
| `GET` | `/api/cars` | Listado completo de vehículos con sus características |
| `GET` | `/api/cars/{id}` | Detalle de un vehículo por ID (`404` JSON si no existe) |
| `GET` | `/api/cars/years` | Lista de años únicos disponibles en inventario |
| `GET` | `/api/cars/doors` | Lista de números de puertas únicos disponibles |
| `GET` | `/api/brands` | Todas las marcas registradas |
| `GET` | `/api/brands/in-use` | Marcas que cuentan con al menos un auto en inventario |
| `GET` | `/api/colors` | Todos los colores registrados |
| `GET` | `/api/colors/in-use` | Colores en uso dentro del inventario |
| `GET` | `/api/transmissions` | Todas las transmisiones registradas |
| `GET` | `/api/transmissions/in-use` | Transmisiones en uso dentro del inventario |

### Rutas del Panel Administrativo (Thymeleaf)

| Ruta | Descripción |
| --- | --- |
| `/login` | Inicio de sesión del panel administrativo |
| `/admin/cars` | Inventario paginado en servidor (`Page<CarDTO>`, 10/página), estadísticas agregadas SQL, alta/edición con carga Drag & Drop de imágenes |
| `/admin/catalogs` | CRUD de Marcas y Colores con conteo de autos asociados (`LEFT JOIN GROUP BY`) y bloqueo de borrado cuando tienen vehículos vinculados |
| `/admin/users` | Administración de usuarios y jerarquía de roles RBAC |

## 🚀 Instalación y Ejecución Rápida (Docker)

### Requisitos
- [Docker Desktop](https://www.docker.com/products/docker-desktop/) (con Docker Compose v2)

### 1. Clonar el repositorio

```bash
git clone https://github.com/RubDev476/NextRide-API.git
cd NextRide-API
```

### 2. (Opcional) Configurar variables de entorno

Puedes levantar el proyecto directamente con los valores por defecto de desarrollo o crear tu propio `.env` a partir de la plantilla:

```bash
cp .env.example .env
```

> **Cloudinary opcional:** Si dejas vacías `CLOUDINARY_CLOUD_NAME`, `CLOUDINARY_API_KEY` y `CLOUDINARY_API_SECRET`, la app usa automáticamente el fallback de Unsplash. En cuanto agregues credenciales válidas y reinicies el contenedor, las imágenes subidas en `/admin/cars` se guardarán en tu cuenta de Cloudinary.

### 3. Levantar con Docker Compose

```bash
docker compose up -d --build
```

Al finalizar el arranque:
- **Panel Administrativo:** http://localhost:8080/admin/cars (credenciales por defecto en `dev`: `admin` / `admin123`, rol `ROLE_SUPER_ADMIN`)
- **Swagger UI:** http://localhost:8080/swagger-ui/index.html (botón **Authorize** → pega tu `API_KEY`, por defecto `supersecret123`)
- **API REST:** http://localhost:8080/api/cars

### Modo Producción (`SPRING_PROFILES_ACTIVE=prod`)

En producción establece `SPRING_PROFILES_ACTIVE=prod` y define obligatoriamente `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `API_KEY` y `CORS_ALLOWED_ORIGINS`. El perfil deshabilita Swagger UI, desactiva el bootstrap automático de usuario (`ADMIN_BOOTSTRAP_ENABLED=false`) y exige cookies de sesión seguras sobre HTTPS.

## 🧪 Pruebas Automatizadas

La suite está diseñada para ejecutarse de forma rápida y **sin depender de una base de datos MySQL externa** (mocks unitarios con Mockito + slice web con `@WebMvcTest` y Spring Security Test):

```bash
# Con Docker (usa volumen caché para no re-descargar dependencias en cada ejecución)
docker run --rm -v "${PWD}:/app" -v nextride_m2_cache:/root/.m2 -w /app maven:3.9-eclipse-temurin-25 mvn test

# O localmente con Maven Wrapper (si cuentas con Java 25 instalado)
./mvnw test        # macOS / Linux
.\mvnw.cmd test    # Windows PowerShell
```

### Cobertura de la Suite (**33 tests — 0 errores**)

| Suite | Tests | Qué valida |
| --- | :---: | --- |
| `CarServiceTest` | 8 | CRUD de autos, paginación defensiva, estadísticas agregadas, manejo de `ResourceNotFoundException` y subida de imágenes |
| `BrandAndColorServiceTest` | 6 | Validación de duplicados case-insensitive, normalización y bloqueo de borrado con integridad referencial (`carsCount > 0`) |
| `UserAdminServiceTest` | 8 | Reglas jerárquicas RBAC (`SUPER_ADMIN` vs `ADMIN` vs `EMPLOYEE`), protección contra auto-borrado y cambio seguro de roles |
| `PlaceholderImageStorageServiceTest` | 3 | Validación de archivos, tipos MIME permitidos y retorno seguro de URL fallback |
| `ApiAndWebSecurityMvcTest` | 8 | Doble `SecurityFilterChain`: API Key `401`/`200`, `404` en formato `ApiResponse`, preflight CORS `OPTIONS`, redirección a `/login`, autorización por rol (`403`/`200`) y protección CSRF |
