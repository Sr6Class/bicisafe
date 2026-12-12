# Changelog

## v1.0.0 (2026-12-12)

### Agregado
- **HU-03**: Token de recuperación de contraseña válido por 15 minutos.
- **HU-05**: Hasta 6 sugerencias de direcciones en Lima desde 3 caracteres.
- **HU-09**: Filtro SQL de incidentes activos vigentes (no vencidos), consulta a menos de 150 m
  del trazado de la ruta.
- **HU-11**: Cinco categorías base (BACHE, OBRAS, BLOQUEO, ILUMINACION, OTRO). Límite de
  10 reportes/día/usuario. Rechazo de duplicados (misma categoría, <50 m en 24 h).
- **HU-11 (Fotos)**: Subida opcional JPG/PNG (≤2 MB, comprimida a 1 MB) a Supabase Storage.
  Solo la URL se guarda en BD. Endpoint `POST /api/incidentes/con-foto`.
- **HU-12**: El autor ya cuenta con su voto inicial. Voto doble cuando la reputación ≥20.
- **HU-14**: Estados: PENDIENTE, EN_DISPUTA, CONFIRMADO, INVALIDO, RESUELTO, EXPIRADO.
  Reputación acotada a 0–20 (nunca baja de 0).
- **HU-15**: `ExpiracionScheduler` cada minuto (2 h sin confirmar / 6 h desde última confirmación).
  Filtro de vencidos en consultas JPQL.
- **HU-16**: Máximo 10 rutas guardadas por usuario.
- **HU-17**: Alerta por correo al confirmar incidente a <500 m de una ruta guardada.
- **RNF-04**: Timeout explícito de 5 segundos en `OrsAdapter`.
- **RNF-10**: Endpoint `DELETE /api/usuarios/me` y botón en `Perfil.tsx` que elimina cuenta y
  rutas guardadas.
- **Módulo ADMIN (Sprint 4)**: CRUD de parámetros comunitarios en caliente, catálogo de
  categorías, estadísticas de incidentes/usuarios con filtro de fechas. Panel frontend con
  3 pestañas y gráfico de barras.
- **Migración V5**: `categoria_incidente`, `parametro_comunitario`, `cambio_parametro`.
- **Gateway (Spring Cloud Gateway)**: Enrutamiento por prefijo, CORS, validación JWT, límite
  de peticiones por IP, ID de correlación.
- **Monorepo multi-módulo**: POM padre con `bicisafe-commons`, `gateway`, `ms-usuarios`,
  `ms-rutas`, `ms-incidentes`, `ms-alertas`.
- **Estructura de microservicios (fase 1)**: Paquetes separados por dominio, Dockerfile
  por servicio, BD compartida.
- **Documentación**: ADR-001, diagrama C4 container, OpenAPI por servicio.
- **CI/CD**: Workflows independientes por módulo con filtros `paths:`, workflow manual de
  health check (`/actuator/health`).
- **Seed de prueba**: 5 usuarios (1 ADMIN + 4 CICLISTA) y 30 incidentes simulados en Lima.
- **ESLint + Dependabot**: Configuración plana en frontend y Dependabot para Maven/npm/GHA.

### Modificado
- Estructura del repositorio: de un solo `backend/` a `services/{gateway,ms-*}/` y
  `libs/bicisafe-commons/`.
- Umbrales comunitarios ahora leíbles desde BD (`ServicioParametrosImpl`) en lugar de
  constantes fijas. Los cambios del panel ADMIN aplican sin reiniciar.
- `docker-compose.yml` actualizado con los 6 contenedores (PostgreSQL + 5 servicios).
- README actualizado a la nueva estructura de monorepo.

### Corregido
- Arquitectura: dependencias circulares entre módulos resueltas con `<optional>true</optional>`
  y copia de interfaces/DTOs donde fue necesario.
- JaCoCo: umbral elevado a ≥70 % global/servicios y ≥80 % en `ReglasComunitarias`.