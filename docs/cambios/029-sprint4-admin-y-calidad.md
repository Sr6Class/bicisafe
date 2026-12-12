# 029 – Sprint 4: módulo ADMIN, reglas parametrizables y calidad

**Fecha:** 2026-12-11

## Archivos

- `backend/src/main/resources/db/migration/V5__modulo_admin_y_categorias.sql` (nueva; V1–V4 intactas)
- `backend/src/main/java/pe/edu/untels/bicisafe/admin/**` (dominio, repositorios, DTOs, servicios y controlador)
- `backend/src/main/java/pe/edu/untels/bicisafe/incidente/**` (reglas, límites, foto, expiración y consultas SQL)
- `backend/src/main/java/pe/edu/untels/bicisafe/integracion/storage/FotoStorageAdapter.java`
- `backend/src/main/java/pe/edu/untels/bicisafe/integracion/ors/OrsAdapter.java` (timeout 5 s)
- `backend/src/main/java/pe/edu/untels/bicisafe/config/security/ConfiguracionSeguridad.java` (`hasRole("ADMIN")`)
- `frontend/src/services/admin.ts`, `frontend/src/pages/PanelAdmin.tsx`, `App.tsx`, `Navbar.tsx`, `Perfil.tsx`
- `frontend/eslint.config.js`, `frontend/package.json`, `frontend/vercel.json`
- `.github/dependabot.yml`, `.github/workflows/ci.yml`, `.github/workflows/despertar-servidor.yml`
- `backend/Dockerfile`, `backend/src/main/resources/db/seed/seed.sql`, `.env.example`, `README.md`

## Qué se hizo

- Ajustes HU-03/HU-05/HU-09 confirmados y cubiertos: token de 15 min, 6 sugerencias desde 3 caracteres en Lima y filtro de activos a 150 m del trazado.
- HU-11: 5 categorías base, límite de 10 reportes/día, rechazo de duplicados (misma categoría, <50 m, 24 h) y subida opcional de foto JPG/PNG (≤2 MB, comprimida a 1 MB) a Supabase Storage; en BD solo se guarda la URL.
- HU-12/HU-14: voto inicial del autor y voto doble con reputación ≥20; reputación acotada a 0–20 sin bloqueo; los seis estados se calculan en `ReglasComunitarias`.
- HU-15: `ExpiracionScheduler` cada minuto (2 h sin confirmar / 6 h desde la última confirmación) y filtrado de vencidos en consultas JPQL del repositorio.
- HU-16/HU-17: tope de 10 rutas guardadas y alerta por correo al confirmar a <500 m; RNF-04 timeout explícito de 5 s en ORS; RNF-10 borrado de cuenta y rutas desde `Perfil.tsx`.
- Módulo `admin` bajo `/api/v1/admin/` (parámetros en caliente con auditoría, categorías sin códigos repetidos y estadísticas) y panel frontend de 3 pestañas con gráfico de barras propio.
- Calidad: ESLint, Dependabot, seed de 5 usuarios/30 incidentes, Dockerfile multi-stage, vercel rewrite, CI completo y workflow manual de health check.

## Por qué

Los umbrales debían poder cambiar sin reiniciar (decisión confirmada con el usuario): los servicios leen `parametro_comunitario` en cada operación. La foto se expuso como endpoint multipart nuevo para no romper el contrato JSON existente. El gráfico se implementó sin librerías nuevas para reducir dependencias y superficie de mantenimiento.

## Verificación

- `cd backend && ./mvnw -B verify` → **104 pruebas, 0 fallos**; `ArquitecturaBiciSafeTest` en verde; JaCoCo ≥70 % global/servicios y 100 % en `ReglasComunitarias`.
- `cd frontend && npm ci && npm run lint && npm test && npm run build` → **23 pruebas, 0 fallos**, build OK (3 avisos ESLint no bloqueantes).
- Build de Docker no ejecutado localmente (no hay daemon `docker` en el entorno); lo ejecuta `.github/workflows/ci.yml`.

## Notas / pendientes

- Para usar el panel se necesita un usuario `ADMIN` (incluido en el seed).
- Supabase requiere configurar `SUPABASE_URL`, bucket público y `SUPABASE_SERVICE_ROLE_KEY`.
