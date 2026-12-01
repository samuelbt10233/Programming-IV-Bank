-- Ejecutar UNA sola vez en una base creditos_bbb creada antes de agregar el inicio de sesion.
-- Una base nueva creada con creditos_bbb.sql ya trae la tabla usuario.
--
-- Crea la tabla usuario y el administrador. Los empleados existentes reciben su usuario desde
-- la pantalla Empleados ("Asignar usuario").
--
-- La clave inicial del administrador es la documentada en sql/datos_prueba.sql (cambiarla en produccion).

USE creditos_bbb;

CREATE TABLE IF NOT EXISTS usuario (
  id INT UNSIGNED NOT NULL AUTO_INCREMENT,
  nombre_usuario VARCHAR(40) NOT NULL,
  clave_hash VARCHAR(200) NOT NULL,
  rol ENUM('ADMIN','ASESOR','DIRECTOR') NOT NULL,
  empleado_id INT UNSIGNED NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uq_usuario_nombre (nombre_usuario),
  UNIQUE KEY uq_usuario_empleado (empleado_id),
  CONSTRAINT fk_usuario_empleado FOREIGN KEY (empleado_id) REFERENCES empleado(id)
    ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB;

INSERT IGNORE INTO usuario (nombre_usuario, clave_hash, rol, empleado_id) VALUES
  ('admin', 'pbkdf2$120000$vT8P7Oam8I1QNCq9ZIfJtQ==$3aTVIZE+Zs1YKmnTwQXVRmdKT0YP/OwSoh0OCax9Fes=', 'ADMIN', NULL);
