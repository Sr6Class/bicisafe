# ADR-001: Monorepo multi-módulo con BD compartida (fase 1)

**Estado:** aceptado · **Fecha:** 2026-12-12

## Contexto

El proyecto era un monolito modular (`backend/` + `frontend/`) con suite en verde.
Se solicitó migrar a una estructura de microservicios sin romper rutas ni pruebas.

## Decisión

Crear un POM padre con módulos `bicisafe-commons`, `bicisafe-core`, `gateway`,
`ms-usuarios`, `ms-rutas`, `ms-incidentes` y `ms-alertas`. Cada servicio es un
despliegue independiente con Dockerfile propio; el gateway enruta por prefijo y
centraliza CORS, límite de peticiones, validación JWT e ID de correlación.
La PostgreSQL sigue siendo única y compartida; los módulos comparten el núcleo JVM.

## Consecuencias

- Positivo: despliegue independiente por dominio, punto de entrada único para el
  frontend, cero cambios en los contratos REST y suite JUnit/ArchUnit/Vitest en verde.
- Negativo: las llamadas entre dominios aún son en proceso y todos los servicios
  pueden ver todas las tablas. No es un microservicio puro.

## Fase 2 (pendiente)

BD por servicio, outbox + eventos asíncronos, RS256 con clave pública, clients con
circuit breaker y una especificación OpenAPI por servicio.
