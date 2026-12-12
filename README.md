# BiciSafe

Plataforma web para ciclistas urbanos en Lima. Permite planificar rutas seguras por ciclovías, reportar incidencias viales y validarlas mediante consenso comunitario.

## Requisitos

- **Java 21**
- **Node.js 18+** y npm
- **PostgreSQL** con extensión **PostGIS**

## Ejecutar el proyecto

### 1. Base de datos y servicios (monorepo)

```bash
docker compose up -d --build
```

Levanta PostgreSQL + el gateway y los cuatro servicios. El gateway escucha en
`http://localhost:8080` y enruta por prefijo; los servicios están en 8081–8084.
Solo `ms-usuarios` ejecuta Flyway (V1..V5) sobre la BD compartida.

Para ejecutar un módulo sin Docker:

```bash
./mvnw -pl services/ms-usuarios -am spring-boot:run
```

### 2. Frontend

```bash
cd frontend
npm install
npm run dev
```

La SPA usa una sola URL base (`VITE_API_URL`, por defecto `http://localhost:8080`)
que apunta al gateway.

## Pruebas

```bash
./mvnw test                 # reactor: commons + core + gateway + 4 servicios
cd frontend && npm test     # Vitest
```

## Administración y datos de prueba

- El panel `Administración` solo aparece para rol `ADMIN` y consulta
  `/api/v1/admin/` a través del gateway.
- Seed con **1 ADMIN + 4 CICLISTA y 30 incidentes** (contraseña `Bicisafe2026!`):
  ```bash
  psql "$DB_URL" -f libs/bicisafe-core/src/main/resources/db/seed/seed.sql
  ```
- Variables nuevas: `SUPABASE_URL`, `SUPABASE_STORAGE_BUCKET`,
  `SUPABASE_SERVICE_ROLE_KEY`, `ORS_TIMEOUT_SECONDS`, `VITE_API_URL` y
  `MS_*_URL`/`JWT_SECRET` para el gateway. Ver `.env.example`.

## Calidad

```bash
./mvnw verify              # JUnit + ArquitecturaBiciSafeTest + JaCoCo
cd frontend && npm run lint
```

JaCoCo exige ≥70 % global y en servicios, y ≥80 % en `ReglasComunitarias`.
CI compila el reactor, corre ESLint/Vitest/build y construye las cinco imágenes.

## Estructura (fase 1 del monorepo)

```
pom.xml                       POM padre (modules)
libs/bicisafe-commons/        excepciones y utilidades compartidas
libs/bicisafe-core/           núcleo modular (auth, ruta, incidente, admin, integracion)
services/gateway/             Spring Cloud Gateway: rutas, CORS, rate limit, JWT, correlación
services/ms-usuarios/         E1, puerto 8081 ( Flyway )
services/ms-rutas/            E2, puerto 8082
services/ms-incidentes/       E3 + E5, puerto 8083
services/ms-alertas/          E4 + correos, puerto 8084
frontend/                     SPA React 18 + Vite
docs/cambios/                 registro técnico de decisiones
```

**Estado de la migración:** fase 1 completada. Los servicios son despliegues
independientes con una PostgreSQL compartida y comparten el núcleo JVM, por lo que
las llamadas entre módulos aún son en proceso. Fase 2 pendiente: BD por servicio,
outbox/eventos asíncronos, firma RS256 con clave pública, circuit breakers entre
servicios y una especificación OpenAPI por servicio.
