-- Datos de prueba para demostración (Sprint 4).
-- Ejecutar manualmente DESPUÉS de Flyway: psql -f backend/src/main/resources/db/seed/seed.sql
-- No es una migración Flyway: se puede repetir en una BD desechable.

BEGIN;

-- 1 ADMIN + 4 CICLISTA; contraseña de prueba para todos: Bicisafe2026!
INSERT INTO usuario (id, correo, hash_password, nombre, rol, reputacion, estado, fecha_registro) VALUES
    ('00000000-0000-0000-0000-000000000001', 'admin@bicisafe.pe', '$2a$10$GuzJif7ZwSlz1fkRFqvw7OK3oMabjVN0t5YQI04Svpaz4ELJnmijK', 'Admin BiciSafe', 'ADMIN', 20, 'ACTIVO', NOW() - interval '30 days'),
    ('00000000-0000-0000-0000-000000000002', 'ana@bicisafe.pe', '$2a$10$GuzJif7ZwSlz1fkRFqvw7OK3oMabjVN0t5YQI04Svpaz4ELJnmijK', 'Ana Ciclista', 'CICLISTA', 18, 'ACTIVO', NOW() - interval '30 days'),
    ('00000000-0000-0000-0000-000000000003', 'bruno@bicisafe.pe', '$2a$10$GuzJif7ZwSlz1fkRFqvw7OK3oMabjVN0t5YQI04Svpaz4ELJnmijK', 'Bruno Ciclista', 'CICLISTA', 15, 'ACTIVO', NOW() - interval '30 days'),
    ('00000000-0000-0000-0000-000000000004', 'carla@bicisafe.pe', '$2a$10$GuzJif7ZwSlz1fkRFqvw7OK3oMabjVN0t5YQI04Svpaz4ELJnmijK', 'Carla Ciclista', 'CICLISTA', 20, 'ACTIVO', NOW() - interval '30 days'),
    ('00000000-0000-0000-0000-000000000005', 'diego@bicisafe.pe', '$2a$10$GuzJif7ZwSlz1fkRFqvw7OK3oMabjVN0t5YQI04Svpaz4ELJnmijK', 'Diego Ciclista', 'CICLISTA', 12, 'ACTIVO', NOW() - interval '30 days');

INSERT INTO incidente (
    id, categoria, titulo, descripcion, ubicacion_texto, distrito, latitud, longitud,
    foto_url, usuario_id, autor_nombre, autor_reputacion, estado, votos_confirmar,
    votos_rechazar, votos_requeridos, denuncias_falso, denuncias_duplicado,
    fecha_creacion, fecha_expiracion, fecha_ultima_confirmacion
) VALUES
    ('10000000-0000-0000-0000-000000000001', 'BACHE', 'Bache en Miraflores #1', 'Incidente simulado para pruebas de la comunidad BiciSafe.', 'Av. Arequipa cdra 34, Miraflores', 'MIRAFLORES', -12.10500, -77.03150, NULL, '00000000-0000-0000-0000-000000000002', 'Ana Ciclista', 18, 'PENDIENTE', 1, 0, 3, 0, 0, NOW() - interval '1 hours', NOW() + interval '2 hours', NULL),
    ('10000000-0000-0000-0000-000000000002', 'OBRAS', 'Obras en Miraflores #2', 'Incidente simulado para pruebas de la comunidad BiciSafe.', 'Av. Larco con Angamos, Miraflores', 'MIRAFLORES', -12.11400, -77.03000, NULL, '00000000-0000-0000-0000-000000000003', 'Bruno Ciclista', 15, 'PENDIENTE', 2, 0, 3, 0, 0, NOW() - interval '2 hours', NOW() + interval '2 hours', NULL),
    ('10000000-0000-0000-0000-000000000003', 'BLOQUEO', 'Bloqueo en San Isidro #3', 'Incidente simulado para pruebas de la comunidad BiciSafe.', 'Ciclovía de la Av. del Ejército, San Isidro', 'SAN ISIDRO', -12.09700, -77.02800, NULL, '00000000-0000-0000-0000-000000000004', 'Carla Ciclista', 20, 'CONFIRMADO', 5, 0, 3, 0, 0, NOW() - interval '3 hours', NOW() + interval '5 hours', NOW() - interval '1 hour'),
    ('10000000-0000-0000-0000-000000000004', 'ILUMINACION', 'Iluminacion en San Borja #4', 'Incidente simulado para pruebas de la comunidad BiciSafe.', 'Av. Javier Prado Este, San Borja', 'SAN BORJA', -12.09800, -77.01000, NULL, '00000000-0000-0000-0000-000000000005', 'Diego Ciclista', 12, 'CONFIRMADO', 3, 0, 3, 0, 0, NOW() - interval '4 hours', NOW() + interval '5 hours', NOW() - interval '1 hour'),
    ('10000000-0000-0000-0000-000000000005', 'OTRO', 'Otro en Miraflores #5', 'Incidente simulado para pruebas de la comunidad BiciSafe.', 'Parque Kennedy, Miraflores', 'MIRAFLORES', -12.12000, -77.02900, NULL, '00000000-0000-0000-0000-000000000002', 'Ana Ciclista', 18, 'EN_DISPUTA', 3, 0, 3, 3, 0, NOW() - interval '5 hours', NOW() + interval '2 hours', NULL),
    ('10000000-0000-0000-0000-000000000006', 'BACHE', 'Bache en Lima #6', 'Incidente simulado para pruebas de la comunidad BiciSafe.', 'Av. Tacna con Moquegua, Cercado de Lima', 'LIMA', -12.05500, -77.03000, NULL, '00000000-0000-0000-0000-000000000003', 'Bruno Ciclista', 15, 'RESUELTO', 2, 3, 3, 0, 0, NOW() - interval '6 hours', NOW() + interval '2 hours', NULL),
    ('10000000-0000-0000-0000-000000000007', 'OBRAS', 'Obras en Jesus Maria #7', 'Incidente simulado para pruebas de la comunidad BiciSafe.', 'Av. Colon, Jesus Maria', 'JESUS MARIA', -12.07000, -77.04000, NULL, '00000000-0000-0000-0000-000000000004', 'Carla Ciclista', 20, 'INVALIDO', 1, 0, 3, 3, 0, NOW() - interval '7 hours', NOW() + interval '2 hours', NULL),
    ('10000000-0000-0000-0000-000000000008', 'BLOQUEO', 'Bloqueo en Barranco #8', 'Incidente simulado para pruebas de la comunidad BiciSafe.', 'Plaza de Armas, Barranco', 'BARRANCO', -12.14000, -77.02000, NULL, '00000000-0000-0000-0000-000000000005', 'Diego Ciclista', 12, 'EXPIRADO', 1, 0, 3, 0, 0, NOW() - interval '8 hours', NOW() - interval '1 hour', NULL),
    ('10000000-0000-0000-0000-000000000009', 'ILUMINACION', 'Iluminacion en Rimac #9', 'Incidente simulado para pruebas de la comunidad BiciSafe.', 'Av. Brasil con Grau, Rímac', 'RIMAC', -12.03000, -77.02000, NULL, '00000000-0000-0000-0000-000000000002', 'Ana Ciclista', 18, 'PENDIENTE', 1, 0, 3, 0, 0, NOW() - interval '9 hours', NOW() + interval '2 hours', NULL),
    ('10000000-0000-0000-0000-000000000010', 'OTRO', 'Otro en Comas #10', 'Incidente simulado para pruebas de la comunidad BiciSafe.', 'Av. Universitaria, Comas', 'COMAS', -12.02000, -77.05000, NULL, '00000000-0000-0000-0000-000000000003', 'Bruno Ciclista', 15, 'PENDIENTE', 2, 0, 3, 0, 0, NOW() - interval '10 hours', NOW() + interval '2 hours', NULL);

COMMIT;
