# E-commerce API

[![CI](https://github.com/Herrius/ecommerce-api/actions/workflows/ci.yml/badge.svg)](https://github.com/Herrius/ecommerce-api/actions/workflows/ci.yml)

API REST de e-commerce (catálogo, carrito, órdenes, pagos) en Spring Boot.
Proyecto de portafolio. Stack: **Java 21 · Spring Boot 4 · PostgreSQL · Docker**.

## Requisitos
- Docker + Docker Compose (no necesitas Java/Maven en el host).

## Arrancar
```bash
docker compose up --build
```
App en http://localhost:8080 · base en `localhost:5432`.

Verificar salud:
```bash
curl localhost:8080/actuator/health
# {"status":"UP"}
```

Apagar y limpiar (borra datos):
```bash
docker compose down -v
```

## Desarrollo (Dev Container)
Abrir la carpeta en VS Code → **Reopen in Container**. Levanta un entorno con
Java 21 + Maven y un Postgres, sin instalar nada en tu máquina. Dentro:
```bash
./mvnw spring-boot:run   # corre la app
./mvnw test              # tests (Testcontainers)
```

## API (resumen)

| Método | Ruta | Acceso |
|--------|------|--------|
| POST | `/v1/auth/register` · `/v1/auth/login` | público |
| GET | `/v1/users/me` | autenticado |
| GET | `/v1/categories` · `/v1/products` (paginado/filtros) | público |
| POST/PUT/DELETE | `/v1/categories` · `/v1/products` | ADMIN |
| GET/POST/PUT/DELETE | `/v1/cart` · `/v1/cart/items/...` | autenticado (propio) |
| POST/GET | `/v1/orders`, `/v1/orders/{id}`, `/v1/orders/{id}/pay` | autenticado (propio) |
| GET/PATCH | `/v1/admin/orders`, `/v1/admin/orders/{id}/status` | ADMIN |

## Despliegue

La imagen de producción se construye con el `Dockerfile` multi-stage (JRE, usuario no-root).

**Variables de entorno** (la app las lee; ver `.env.example`):

| Variable | Descripción |
|----------|-------------|
| `DB_URL` | JDBC de PostgreSQL (ej. `jdbc:postgresql://host:5432/ecommerce`) |
| `DB_USERNAME` / `DB_PASSWORD` | credenciales de la base |
| `APP_JWT_EXPIRY_SECONDS` | (opcional) duración del token; default 3600 |

**En un PaaS (Railway / Render):**
1. Conectar el repo; el proveedor detecta el `Dockerfile`.
2. Provisionar un PostgreSQL gestionado y mapear sus credenciales a `DB_URL`/`DB_USERNAME`/`DB_PASSWORD`.
3. Desplegar. Flyway corre las migraciones al arrancar.

**Bootstrap del primer admin:** el registro crea usuarios `CLIENTE`. Para tener un admin,
registrar un usuario y promoverlo en la base:
```sql
UPDATE users SET role = 'ADMIN' WHERE email = 'tu@correo.com';
```

**Pendientes de hardening para producción (ver M6/M7 en el roadmap):**
- **Externalizar las claves RSA** del JWT (hoy se generan in-memory al arrancar → los tokens
  no sobreviven reinicios ni se comparten entre instancias). Cargarlas de env/secret/vault y
  exponer un endpoint JWKS.
- Unificar **todos** los errores al formato `ApiError` (extender `ResponseEntityExceptionHandler`).
- Integrar **Stripe** real en lugar del pago mock.
- Limitar la exposición de Actuator y añadir rate limiting.

## Documentación
Requisitos y plan: nota de Obsidian *"Proyecto B1 - API E-commerce (Spring Boot)"*.
