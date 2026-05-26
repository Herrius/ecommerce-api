# B1 — E-commerce API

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

## Documentación
Requisitos y plan: nota de Obsidian *"Proyecto B1 - API E-commerce (Spring Boot)"*.
