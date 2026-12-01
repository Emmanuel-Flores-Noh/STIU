USE almacenes_uady;

SET SESSION max_recursive_iterations = 2000;

START TRANSACTION;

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