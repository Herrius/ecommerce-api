# CLAUDE.md — B1 E-commerce API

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

## Hitos (roadmap)
- [x] M0 Setup (app + Postgres + Flyway + /health, dockerizado) ✅ verificado 2026-05-25
- [x] M1 Auth & usuarios (Spring Security 7 + JWT RS256: register, login, /users/me, roles) ✅ verificado 2026-05-26
- [ ] M2 Catálogo · [ ] M3 Carrito · [ ] M4 Órdenes · [ ] M5 Pagos
- [ ] M6 Calidad · [ ] M7 Despliegue

Requisitos y plan completos: nota de Obsidian "Proyecto B1 - API E-commerce (Spring Boot)".

## No hacer
- No meter Swagger/springdoc hasta confirmar versión compatible con Spring Boot 4.
- No agregar microservicios, colas ni abstracciones que el MVP no necesita.
- No poner secretos en el código ni en el repo (usar variables de entorno / `.env` no commiteado).
