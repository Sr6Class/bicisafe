-- Sprint 4: módulo de administración, catálogo de categorías y parámetros comunitarios.
-- Las migraciones V1..V4 no se modifican: todos los cambios son aditivos.

CREATE TABLE categoria_incidente (
    codigo           VARCHAR(30) PRIMARY KEY,
    nombre           VARCHAR(80)  NOT NULL,
    icono            VARCHAR(80),
    vigencia_minutos INT          NOT NULL DEFAULT 120,
    activa           BOOLEAN      NOT NULL DEFAULT TRUE
);

-- Cinco categorías base (HU-11). El código es inmutable en el catálogo: no se repite.
INSERT INTO categoria_incidente (codigo, nombre, icono, vigencia_minutos, activa) VALUES
    ('BACHE',              'Bache',                'pothole',          120, TRUE),
    ('OBRAS',              'Obra',                 'construction',     120, TRUE),
    ('BLOQUEO',            'Bloqueo',              'block',            120, TRUE),
    ('ILUMINACION',        'Vía sin iluminación',  'light_off',        120, TRUE),
    ('OTRO',               'Otro',                 'report_problem',   120, TRUE);

CREATE TABLE parametro_comunitario (
    clave       VARCHAR(80) PRIMARY KEY,
    valor       VARCHAR(100) NOT NULL,
    descripcion VARCHAR(255)
);

-- Umbrales, vigencias y límites. El panel ADMIN los modifica sin reiniciar (lectura en caliente).
INSERT INTO parametro_comunitario (clave, valor, descripcion) VALUES
    ('reportes_diarios_maximos',        '10',  'Reportes permitidos por usuario y día (HU-11)'),
    ('duplicado_radio_metros',          '50',  'Distancia máxima para considerar reportes duplicados (HU-11)'),
    ('duplicado_horas',                 '24',  'Ventana horaria para detectar duplicados (HU-11)'),
    ('voto_reputacion_doble',           '20',  'Reputación mínima para que un voto valga doble (HU-12)'),
    ('votos_requeridos',                '3',   'Confirmaciones necesarias para CONFIRMADO (HU-12)'),
    ('rutas_guardadas_maximas',         '10',  'Rutas frecuentes permitidas por usuario (HU-16)'),
    ('incidente_vigencia_horas',        '2',   'Horas de vigencia sin confirmar (HU-15)'),
    ('incidente_confirmado_vigencia_horas', '6', 'Horas de vigencia desde la última confirmación (HU-15)'),
    ('alerta_radio_metros',             '500', 'Radio de alerta por correo sobre rutas guardadas (HU-17)');

CREATE TABLE cambio_parametro (
    id             UUID PRIMARY KEY,
    clave          VARCHAR(80)  NOT NULL,
    valor_anterior VARCHAR(100),
    valor_nuevo    VARCHAR(100) NOT NULL,
    usuario_id     UUID         REFERENCES usuario (id) ON DELETE SET NULL,
    usuario_nombre VARCHAR(120),
    fecha_cambio   TIMESTAMPTZ  NOT NULL
);

CREATE INDEX idx_cambio_parametro_clave ON cambio_parametro (clave, fecha_cambio DESC);

-- HU-15: marca de la última confirmación (la vigencia de un CONFIRMADO parte de aquí).
ALTER TABLE incidente ADD COLUMN IF NOT EXISTS fecha_ultima_confirmacion TIMESTAMPTZ;

-- Sprint 4: distrito derivado de la ubicación, usado por las estadísticas del panel ADMIN.
ALTER TABLE incidente ADD COLUMN IF NOT EXISTS distrito VARCHAR(80);
