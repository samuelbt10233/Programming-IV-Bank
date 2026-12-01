-- Datos ficticios para probar creditosBBB-web. Se pueden ejecutar varias veces.
-- Reproducen la ejecucion de ejemplo del CLI: asesor Ana Ruiz, director Luis Paz
-- y un credito de libre inversion de 5.000.000 a 36 meses.

USE creditos_bbb;

INSERT IGNORE INTO empleado (cargo, cedula, nombre, apellido, salario, retencion) VALUES
  ('ASESOR',   1010000001, 'Ana',   'Ruiz',   3000000.00, 100000.00),
  ('ASESOR',   1010000002, 'Jorge', 'Medina', 2800000.00,  80000.00),
  ('DIRECTOR', 1010000003, 'Luis',  'Paz',    6000000.00, 300000.00);

INSERT IGNORE INTO cliente (cedula, nombre, apellido, ingresos, egresos, antiguedad, vinculacion, asesor_id)
SELECT 1020000001, 'Emp', 'Prueba', 8000000.00, 2000000.00, 5, 'EMPLEADO', id
FROM empleado WHERE cedula = 1010000001;

INSERT IGNORE INTO cliente (cedula, nombre, apellido, ingresos, egresos, antiguedad, vinculacion, asesor_id)
SELECT 1020000002, 'Marta', 'Gómez', 1000000.00, 200000.00, 2, 'INDEPENDIENTE', id
FROM empleado WHERE cedula = 1010000002;

-- Credito aprobado: cuota 302.172 <= 35 % de 8.000.000 y superavit suficiente
INSERT INTO credito (fecha, cliente_id, asesor_id, director_id, tipo, monto, plazo, tasa, cuota, aprobado,
                     ingresos_cliente, egresos_cliente)
SELECT '2026-11-20 10:00:00', c.id, a.id, d.id, 'LIBREINVERSION', 5000000.00, 36, 0.05,
       ROUND(5000000 * 0.05 / (1 - POW(1.05, -36)), 2), 1, c.ingresos, c.egresos
FROM cliente c
JOIN empleado a ON a.cedula = 1010000001
JOIN empleado d ON d.cedula = 1010000003
WHERE c.cedula = 1020000001
  AND NOT EXISTS (SELECT 1 FROM credito x WHERE x.cliente_id = c.id AND x.monto = 5000000.00 AND x.plazo = 36);

-- Usuarios de prueba (claves solo para desarrollo):
--   admin    Admin-2026-bbb
--   aruiz    Aruiz-2026-bbb
--   jmedina  Jmedina-2026-bbb
--   lpaz     Lpaz-2026-bbb
INSERT IGNORE INTO usuario (nombre_usuario, clave_hash, rol, empleado_id) VALUES
  ('admin', 'pbkdf2$120000$vT8P7Oam8I1QNCq9ZIfJtQ==$3aTVIZE+Zs1YKmnTwQXVRmdKT0YP/OwSoh0OCax9Fes=', 'ADMIN', NULL);

INSERT IGNORE INTO usuario (nombre_usuario, clave_hash, rol, empleado_id)
SELECT 'aruiz', 'pbkdf2$120000$4fb5LPmZaH+uoR7/dHNR8A==$mUtb//sndaSlL4bwCqGuCNP5yB3amKwNaKNcGCx8A2E=', 'ASESOR', id
FROM empleado WHERE cedula = 1010000001;

INSERT IGNORE INTO usuario (nombre_usuario, clave_hash, rol, empleado_id)
SELECT 'jmedina', 'pbkdf2$120000$qJoZRouqq0GfpjOsRjTjfQ==$eitpawLIUCdhLU8etHIH7RSl+KT6RQGiSBdcjBH1y0o=', 'ASESOR', id
FROM empleado WHERE cedula = 1010000002;

INSERT IGNORE INTO usuario (nombre_usuario, clave_hash, rol, empleado_id)
SELECT 'lpaz', 'pbkdf2$120000$nFb0yZcIFfNG0eyT2O04+w==$Lk7QA1YFq0RzM2p6rNFwANCu1Y6PBhogXAjYRQ7l3Xs=', 'DIRECTOR', id
FROM empleado WHERE cedula = 1010000003;

