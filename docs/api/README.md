# Especificaciones OpenAPI

La especificación pública actual es la del gateway (contrato único para el frontend):

- `gateway.openapi.yaml` — rutas `/api/auth`, `/api/usuarios`, `/api/lugares`,
  `/api/rutas` (incluye `/guardadas`), `/api/incidentes` y `/api/v1/admin`.

El documento OpenAPI generado en caliente sigue disponible en
`http://localhost:8080/v3/api-docs` (springdoc del núcleo, expuesto por cada servicio).

**Pendiente fase 2:** una especificación por servicio (`usuarios`, `rutas`,
`incidentes`, `alertas`) cuando se separen los contratos y la BD.
