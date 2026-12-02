USE almacenes_uady;

SET SESSION max_recursive_iterations = 2000;

START TRANSACTION;

-- Inserta 4 cambios de precio para SN-UADY-0001 (id_producto = 1)
-- y 1 registro para cada producto presente en SN-UADY-0001 .. SN-UADY-0010
INSERT INTO historial_precio (id_historial, id_producto, precio_historico, fecha_cambio)
SELECT
    ROW_NUMBER() OVER (ORDER BY src.id_producto, src.fecha_cambio) AS id_historial,
    src.id_producto,
    src.precio_historico,
    src.fecha_cambio
FROM (
    -- 4 cambios de precio para SN-UADY-0001 (id_producto = 1)
    SELECT 1 AS id_producto, 16500.00 AS precio_historico, '2026-01-15 09:30:00' AS fecha_cambio UNION ALL
    SELECT 1 AS id_producto, 17200.00 AS precio_historico, '2026-03-10 14:15:00' AS fecha_cambio UNION ALL
    SELECT 1 AS id_producto, 18150.00 AS precio_historico, '2026-06-22 11:00:00' AS fecha_cambio UNION ALL
    SELECT 1 AS id_producto, 18999.00 AS precio_historico, '2026-09-05 16:45:00' AS fecha_cambio UNION ALL
    -- 1 registro inicial por cada otro producto ligado a SN-UADY-0001..SN-UADY-0010
    SELECT DISTINCT
        p.id_producto,
        p.precio_actual AS precio_historico,
        '2026-01-15 09:30:00' AS fecha_cambio
    FROM mercancia m
    JOIN productos p ON p.id_producto = m.id_producto
    WHERE m.numero_serie BETWEEN 'SN-UADY-0001' AND 'SN-UADY-0010' AND p.id_producto <> 1
) AS src
ON DUPLICATE KEY UPDATE
    id_producto = VALUES(id_producto),
    precio_historico = VALUES(precio_historico),
    fecha_cambio = VALUES(fecha_cambio);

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
        SELECT n + 1 FROM secuencia WHERE n < 1000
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

SELECT COUNT(*) AS total_unidades_uady
FROM mercancia
WHERE numero_serie LIKE 'SN-UADY-%';