-- Datos SOLO para pruebas de carga (entorno E4) del Sistema 2.
-- NO esta en docker/mariadb/init a proposito: ese directorio se ejecuta al crear cualquier base
-- nueva y alteraria los casos del Sistema 1 (p. ej. CP-29 y CP-33). Cargar a mano, despues de
-- 01_schema.sql y 02_seed.sql:
--   docker compose exec -T mariadb sh -c 'mariadb -u"$MARIADB_USER" -p"$MARIADB_PASSWORD"' < docker/mariadb/pruebas/03_test.sql
-- Es idempotente (ON DUPLICATE KEY UPDATE).

USE almacenes_uady;

SET SESSION max_recursive_iterations = 2000;

START TRANSACTION;

-- Historial de precios SOLO para el producto 1 (SN-UADY-0001): 4 cambios, todos con
-- precios que ya no estan vigentes (el precio actual es 18999.00, ver 02_seed.sql).
-- Los productos 2 a 5 se dejan sin historial para poder probar el mensaje
-- "Este producto no ha cambiado de precio." (CP-58 b del Sistema 2).
INSERT INTO historial_precio (id_historial, id_producto, precio_historico, fecha_cambio) VALUES
    (1, 1, 16500.00, '2026-01-15 09:30:00'),
    (2, 1, 17200.00, '2026-03-10 14:15:00'),
    (3, 1, 18150.00, '2026-06-22 11:00:00'),
    (4, 1, 18500.00, '2026-09-05 16:45:00')
ON DUPLICATE KEY UPDATE
    id_producto = VALUES(id_producto),
    precio_historico = VALUES(precio_historico),
    fecha_cambio = VALUES(fecha_cambio);

-- Carga masiva: 994 unidades EN_ALMACEN nuevas (SN-UADY-0011 a SN-UADY-1004) que, junto con las
-- 6 unidades EN_ALMACEN del seed, dan exactamente 1,000 unidades en almacen.
INSERT INTO mercancia (numero_serie, id_producto, estado, ruta_qr)
SELECT
    t.numero_serie,
    t.id_producto,
    t.estado,
    t.ruta_qr
FROM (
    WITH RECURSIVE secuencia AS (
        SELECT 11 AS n
        UNION ALL
        SELECT n + 1 FROM secuencia WHERE n < 1004
    )
    SELECT
        CONCAT('SN-UADY-', LPAD(n, 4, '0')) AS numero_serie,
        ((n - 1) % 5) + 1 AS id_producto,
        'EN_ALMACEN' AS estado,
        CONCAT('/app/storage/qr/SN-UADY-', LPAD(n, 4, '0'), '.png') AS ruta_qr
    FROM secuencia
) AS t
ON DUPLICATE KEY UPDATE
    id_producto = VALUES(id_producto),
    estado = VALUES(estado),
    ruta_qr = VALUES(ruta_qr);

COMMIT;

-- Verificacion: debe devolver 1000.
SELECT COUNT(*) AS unidades_en_almacen
FROM mercancia
WHERE estado = 'EN_ALMACEN';
