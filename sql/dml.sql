-- =============================================================================
-- DML — Datos de ejemplo para los reportes (PostgreSQL / Supabase)
-- =============================================================================
-- Ejecutar después de sql/ddl.sql. Es idempotente (ON CONFLICT DO NOTHING):
-- se puede correr varias veces sin duplicar datos.
-- Pensado para una base creada con ddl.sql (ids numéricos). Si tus tablas de
-- Supabase usan otros tipos de id, adapta los valores antes de ejecutarlo.
-- =============================================================================

SET client_encoding = 'UTF8';

-- Investigadores (Valentina Ríos no tiene productos: aparece con 0 puntos en la
-- consulta "Suma de puntos por investigador" gracias al LEFT JOIN).
INSERT INTO researcher (id, name) VALUES
    (1, 'Ana Martínez'),
    (2, 'Carlos Gómez'),
    (3, 'Laura Pérez'),
    (4, 'Jorge Ramírez'),
    (5, 'Valentina Ríos')
ON CONFLICT (id) DO NOTHING;

-- Productos: cubren todos los tipos, ambos estados y varios niveles de puntos.
INSERT INTO research_product (id, name, type, points, status) VALUES
    (1,  'Modelo predictivo de deserción estudiantil',   'ARTICLE',          10, 'PUBLISHED'),
    (2,  'Análisis de redes sociales académicas',         'ARTICLE',           8, 'PUBLISHED'),
    (3,  'Detección temprana de plagas con visión',       'ARTICLE',           6, 'IN_DEVELOPMENT'),
    (4,  'Ponencia: arquitectura hexagonal en la docencia', 'CONFERENCE_PAPER', 5, 'PUBLISHED'),
    (5,  'Ponencia: datos abiertos regionales',           'CONFERENCE_PAPER',  4, 'IN_DEVELOPMENT'),
    (6,  'Libro: Fundamentos de ingeniería de software',  'BOOK',              9, 'PUBLISHED'),
    (7,  'Plataforma de gestión de semilleros',           'SOFTWARE',          7, 'PUBLISHED'),
    (8,  'Aplicación móvil de monitoreo hídrico',         'SOFTWARE',          3, 'IN_DEVELOPMENT'),
    (9,  'Dispositivo de riego automatizado',             'PATENT',           12, 'PUBLISHED'),
    (10, 'Sensor de bajo costo para calidad del aire',    'PATENT',            2, 'IN_DEVELOPMENT')
ON CONFLICT (id) DO NOTHING;

-- Autoría: un PRINCIPAL por producto y co-investigadores.
INSERT INTO product_author (product_id, researcher_id, role) VALUES
    (1, 1, 'PRINCIPAL'),
    (1, 2, 'CO_INVESTIGATOR'),
    (2, 2, 'PRINCIPAL'),
    (2, 3, 'CO_INVESTIGATOR'),
    (3, 3, 'PRINCIPAL'),
    (4, 1, 'PRINCIPAL'),
    (4, 4, 'CO_INVESTIGATOR'),
    (5, 4, 'PRINCIPAL'),
    (6, 1, 'PRINCIPAL'),
    (6, 3, 'CO_INVESTIGATOR'),
    (7, 2, 'PRINCIPAL'),
    (7, 4, 'CO_INVESTIGATOR'),
    (8, 4, 'PRINCIPAL'),
    (9, 3, 'PRINCIPAL'),
    (9, 1, 'CO_INVESTIGATOR'),
    (10, 2, 'PRINCIPAL')
ON CONFLICT (product_id, researcher_id) DO NOTHING;

-- Ajusta las secuencias de identidad para que los próximos INSERT sin id no choquen.
SELECT setval(pg_get_serial_sequence('research_product', 'id'),
              (SELECT COALESCE(MAX(id), 1) FROM research_product));
SELECT setval(pg_get_serial_sequence('researcher', 'id'),
              (SELECT COALESCE(MAX(id), 1) FROM researcher));
