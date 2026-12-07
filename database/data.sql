-- =====================================================================
-- La Esquina - Datos iniciales - MySQL 8
-- Idempotente: se puede ejecutar varias veces sin duplicar datos.
-- Claves de acceso: propietario / Propietario2026
--                   vendedor1, vendedor2 / Vendedor2026
-- (las claves se guardan con hash BCrypt, nunca en texto plano)
-- =====================================================================

INSERT INTO categoria (nombre) VALUES
    ('Abarrotes'), ('Bebidas'), ('Conservas'),
    ('Limpieza'), ('Higiene personal'), ('Golosinas')
ON DUPLICATE KEY UPDATE nombre = nombre;

INSERT INTO usuario (nombre_completo, usuario, clave_hash, rol) VALUES
    ('Propietario La Esquina', 'propietario',
     '$2b$10$SJI5ROkAsOEv27pzWYyna.BvJ.zWmz5yRFHK4UCe46qHqBlW0rUgG', 'PROPIETARIO'),
    ('Vendedor Turno Mañana', 'vendedor1',
     '$2b$10$CpGJyUqnW21KYTEUnuN7bOWqg70W66ztY9KA1npXgbqXheyJB02Q.', 'VENDEDOR'),
    ('Vendedor Turno Tarde', 'vendedor2',
     '$2b$10$CpGJyUqnW21KYTEUnuN7bOWqg70W66ztY9KA1npXgbqXheyJB02Q.', 'VENDEDOR')
ON DUPLICATE KEY UPDATE usuario = usuario;

INSERT INTO proveedor (nombre, telefono)
SELECT v.nombre, v.telefono
FROM (
    SELECT 'Distribuidora Santa Rosa' AS nombre, '987000001' AS telefono
    UNION ALL SELECT 'Comercial Los Andes', '987000002'
    UNION ALL SELECT 'Bebidas del Sur', '987000003'
) AS v
WHERE NOT EXISTS (SELECT 1 FROM proveedor);

INSERT INTO producto (codigo, nombre, id_categoria, unidad_medida,
                      precio_venta, stock_actual, stock_minimo)
SELECT v.codigo, v.nombre, c.id_categoria, v.unidad,
       v.precio, v.stock, v.minimo
FROM (
    SELECT 'P001' AS codigo, 'Aceite vegetal 1 L' AS nombre, 'Abarrotes' AS categoria, 'botella' AS unidad, 9.50 AS precio, 20 AS stock, 5 AS minimo
    UNION ALL SELECT 'P002', 'Arroz extra 1 kg',          'Abarrotes',        'bolsa',   4.20, 40, 10
    UNION ALL SELECT 'P003', 'Azúcar rubia 1 kg',         'Abarrotes',        'bolsa',   3.80, 35, 10
    UNION ALL SELECT 'P004', 'Fideos tallarín 500 g',     'Abarrotes',        'paquete', 3.20, 30, 8
    UNION ALL SELECT 'P005', 'Lentejas 500 g',            'Abarrotes',        'bolsa',   4.50, 18, 6
    UNION ALL SELECT 'P006', 'Sal de mesa 1 kg',          'Abarrotes',        'bolsa',   1.50, 25, 6
    UNION ALL SELECT 'P007', 'Harina preparada 1 kg',     'Abarrotes',        'bolsa',   4.00, 12, 5
    UNION ALL SELECT 'P008', 'Atún en aceite 170 g',      'Conservas',        'lata',    5.50, 24, 8
    UNION ALL SELECT 'P009', 'Leche evaporada 400 g',     'Conservas',        'lata',    4.30,  6, 6
    UNION ALL SELECT 'P010', 'Duraznos en almíbar 820 g', 'Conservas',        'lata',    9.80,  9, 4
    UNION ALL SELECT 'P011', 'Gaseosa cola 2 L',          'Bebidas',          'botella', 8.50, 15, 6
    UNION ALL SELECT 'P012', 'Agua mineral 625 ml',       'Bebidas',          'botella', 1.50, 48, 12
    UNION ALL SELECT 'P013', 'Jugo de naranja 1 L',       'Bebidas',          'caja',    5.20, 10, 4
    UNION ALL SELECT 'P014', 'Detergente en polvo 500 g', 'Limpieza',         'bolsa',   6.50,  3, 5
    UNION ALL SELECT 'P015', 'Lejía 1 L',                 'Limpieza',         'botella', 3.50, 14, 5
    UNION ALL SELECT 'P016', 'Lavavajilla 400 g',         'Limpieza',         'unidad',  4.80, 11, 4
    UNION ALL SELECT 'P017', 'Jabón de tocador',          'Higiene personal', 'unidad',  2.50, 30, 10
    UNION ALL SELECT 'P018', 'Papel higiénico x4',        'Higiene personal', 'paquete', 5.50, 16, 6
    UNION ALL SELECT 'P019', 'Champú 400 ml',             'Higiene personal', 'botella', 12.90, 7, 3
    UNION ALL SELECT 'P020', 'Galletas de soda',          'Golosinas',        'paquete', 1.80, 40, 12
    UNION ALL SELECT 'P021', 'Chocolate en barra 30 g',   'Golosinas',        'unidad',  1.50,  5, 10
    UNION ALL SELECT 'P022', 'Caramelos surtidos 100 g',  'Golosinas',        'bolsa',   2.00, 20, 8
) AS v
JOIN categoria c ON c.nombre = v.categoria
ON DUPLICATE KEY UPDATE codigo = producto.codigo;

-- El stock inicial queda respaldado por un ajuste del propietario,
-- de modo que el historial de movimientos explique cada existencia.
INSERT INTO movimiento_inventario (fecha, tipo, cantidad, motivo, id_producto, id_usuario)
SELECT UTC_TIMESTAMP(6), 'AJUSTE', p.stock_actual, 'Stock inicial por recuento físico',
       p.id_producto, u.id_usuario
FROM producto p
CROSS JOIN usuario u
WHERE u.usuario = 'propietario'
  AND p.stock_actual > 0
  AND NOT EXISTS (SELECT 1 FROM movimiento_inventario);