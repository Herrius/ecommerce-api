# B1 E-commerce API — Guía para agentes

> Este archivo es la fuente de verdad. `AGENTS.md` es un symlink a él (estándar
> neutral leído por Cursor/Codex/etc.); `CLAUDE.md` lo lee Claude Code. Editar solo este.

Proyecto del pivote a desarrollo de Enrique (track Backend). API REST de e-commerce.
Construido **AI-native** siguiendo la skill `desarrollo-backend` (leerla al trabajar aquí).

## Stack
- Java 21 · Spring Boot 4.0.x · Maven (wrapper `./mvnw`)
- PostgreSQL 17 · Flyway (migraciones) · Spring Data JPA
- Tests: JUnit 5 + Testcontainers
- Docker (compose: db + app) · Dev Container para editar

## Convenciones (seguir SIEMPRE)
- Arquitectura en capas: controller → service → repository.
- DTOs (`record`) separados de entidades JPA. Nunca exponer entidades en la API.
- Inyección por constructor.
- Validación con Bean Validation en los DTOs de entrada.
- Errores: formato JSON único vía `@RestControllerAdvice` (error_code + message + request_id).
- Flyway es el dueño del esquema (`ddl-auto: validate`). Nunca editar una migración aplicada; crear una nueva.
- Tests como parte del DoD, no opcionales.
- Commits chicos con el porqué.

## Comandos
- Levantar todo en Docker:      `docker compose up --build`
- Solo la base de datos:        `docker compose up -d db`
- Correr la app (en dev):       `./mvnw spring-boot:run`
- Tests:                        `./mvnw test`   (requiere Docker para Testcontainers)
- Health:                       `curl localhost:8080/actuator/health`

## Estructura del código

Paquete base: `com.enrique.ecommerce`

- `security/` — `SecurityConfig` (filter chain SS7: públicos vs autenticados, GET catálogo público, escritura ADMIN), `JwtConfig` (par RSA + `JwtEncoder`/`JwtDecoder` + `JwtAuthenticationConverter` que mapea claim `role`→`ROLE_*`), `TokenService` (emite JWT RS256).
- `user/` — `User` (entidad), `Role` (enum), `UserRepository`; `UserService` (registro/perfil), `AuthService` (login); `AuthController` (`/v1/auth/register|login`), `UserController` (`/v1/users/me`); excepciones (`EmailAlreadyExists`, `InvalidCredentials`, `UserNotFound`); DTOs en `user/dto/`.
- `catalog/` — `Category`, `Product` (entidades; `Product` `@ManyToOne` LAZY a `Category`), repos, services, controllers (`/v1/categories`, `/v1/products`); DTOs en `catalog/dto/`.
- `common/` — `ApiError`, `GlobalExceptionHandler` (sin catch-all goloso), `NotFoundException` (404), `ConflictException` (409).
- `resources/db/migration/` — Flyway: `V1__baseline`, `V2__users`, `V3__categories`, `V4__products`.

### Patrón de recurso (catálogo)
GET = público; POST/PUT/DELETE = `@PreAuthorize("hasRole('ADMIN')")`. Validación en el DTO; conflictos (nombre dup) → 409; inexistente → 404.

## Hitos (roadmap)
- [x] M0 Setup (app + Postgres + Flyway + /health, dockerizado) ✅ verificado 2026-05-25
- [x] M1 Auth & usuarios (Spring Security 7 + JWT RS256: register, login, /users/me, roles) ✅ verificado 2026-05-26
- [x] M2 Catálogo (categorías + productos + listado paginado con filtros) ✅ verificado 2026-05-26
- [x] M3 Carrito (ver + agregar/actualizar/quitar ítems, validación de stock) ✅ verificado 2026-05-26
- [x] M4 Órdenes (crear desde carrito, historial, máquina de estados, admin) ✅ verificado 2026-05-26
- [x] M5 Pagos (mock; PENDIENTE→PAGADA) ✅ verificado 2026-05-26
- [x] M6 Calidad (tests unitarios JUnit+Mockito, 5 verdes) ✅ verificado 2026-05-26
- [x] M7 Despliegue (imagen prod no-root verificada; README deploy + hardening) ✅ 2026-05-26

Requisitos y plan completos: nota de Obsidian "Proyecto B1 - API E-commerce (Spring Boot)".

## No hacer
- No meter Swagger/springdoc hasta confirmar versión compatible con Spring Boot 4.
- No agregar microservicios, colas ni abstracciones que el MVP no necesita.
- No poner secretos en el código ni en el repo (usar variables de entorno / `.env` no commiteado).
