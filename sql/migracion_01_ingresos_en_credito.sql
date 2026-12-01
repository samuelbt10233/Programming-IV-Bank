-- Ejecutar UNA sola vez en una base creditos_bbb creada antes de agregar la edicion de clientes.
-- Una base nueva creada con creditos_bbb.sql ya trae estas columnas y no necesita este script.
--
-- Guarda en cada credito los ingresos y egresos con los que se evaluo. Para los creditos
-- existentes se copian los valores actuales del cliente, que son los de la solicitud
-- mientras el cliente no se haya editado.

USE creditos_bbb;

ALTER TABLE credito
  ADD COLUMN ingresos_cliente DECIMAL(15,2) NULL AFTER aprobado,
  ADD COLUMN egresos_cliente DECIMAL(15,2) NULL AFTER ingresos_cliente;

UPDATE credito cr
JOIN cliente c ON c.id = cr.cliente_id
SET cr.ingresos_cliente = c.ingresos,
    cr.egresos_cliente = c.egresos
WHERE cr.ingresos_cliente IS NULL;

ALTER TABLE credito
  MODIFY ingresos_cliente DECIMAL(15,2) NOT NULL,
  MODIFY egresos_cliente DECIMAL(15,2) NOT NULL;
