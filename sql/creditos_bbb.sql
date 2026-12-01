-- Base de datos de creditosBBB-web (MySQL 8.x / MariaDB 10.4+)

CREATE DATABASE IF NOT EXISTS creditos_bbb
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE creditos_bbb;

-- Asesores y directores (Persona -> Empleado -> Asesor / Director)
CREATE TABLE IF NOT EXISTS empleado (
  id INT UNSIGNED NOT NULL AUTO_INCREMENT,
  cargo ENUM('ASESOR','DIRECTOR') NOT NULL,
  cedula BIGINT UNSIGNED NOT NULL,
  nombre VARCHAR(80) NOT NULL,
  apellido VARCHAR(80) NOT NULL,
  salario DECIMAL(15,2) NOT NULL,
  retencion DECIMAL(15,2) NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  UNIQUE KEY uq_empleado_cedula (cedula),
  CONSTRAINT ck_empleado_valores CHECK (salario > 0 AND retencion >= 0)
) ENGINE=InnoDB;

-- Clientes registrados por un asesor (Persona -> Cliente)
CREATE TABLE IF NOT EXISTS cliente (
  id INT UNSIGNED NOT NULL AUTO_INCREMENT,
  cedula BIGINT UNSIGNED NOT NULL,
  nombre VARCHAR(80) NOT NULL,
  apellido VARCHAR(80) NOT NULL,
  ingresos DECIMAL(15,2) NOT NULL,
  egresos DECIMAL(15,2) NOT NULL,
  antiguedad INT UNSIGNED NOT NULL DEFAULT 0,
  vinculacion ENUM('EMPLEADO','INDEPENDIENTE','PENSIONADO') NOT NULL,
  asesor_id INT UNSIGNED NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uq_cliente_cedula (cedula),
  CONSTRAINT fk_cliente_asesor FOREIGN KEY (asesor_id) REFERENCES empleado(id)
    ON UPDATE CASCADE ON DELETE SET NULL,
  CONSTRAINT ck_cliente_valores CHECK (ingresos >= 0 AND egresos >= 0)
) ENGINE=InnoDB;

-- Creditos simulados. "aprobado" guarda la decision automatica (regla del 35 %).
-- ingresos_cliente y egresos_cliente conservan los datos con los que se evaluo,
-- para que editar despues al cliente no cambie un credito ya decidido.
CREATE TABLE IF NOT EXISTS credito (
  id INT UNSIGNED NOT NULL AUTO_INCREMENT,
  fecha DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  cliente_id INT UNSIGNED NOT NULL,
  asesor_id INT UNSIGNED NOT NULL,
  director_id INT UNSIGNED NOT NULL,
  tipo ENUM('VEHICULO','VIVIENDA','LIBREINVERSION') NOT NULL,
  monto DECIMAL(15,2) NOT NULL,
  plazo INT UNSIGNED NOT NULL,
  tasa DECIMAL(8,6) NOT NULL,
  cuota DECIMAL(15,2) NOT NULL,
  aprobado TINYINT(1) NOT NULL,
  ingresos_cliente DECIMAL(15,2) NOT NULL,
  egresos_cliente DECIMAL(15,2) NOT NULL,
  PRIMARY KEY (id),
  KEY idx_credito_cliente (cliente_id),
  KEY idx_credito_asesor (asesor_id),
  KEY idx_credito_director (director_id),
  CONSTRAINT fk_credito_cliente FOREIGN KEY (cliente_id) REFERENCES cliente(id)
    ON UPDATE CASCADE ON DELETE RESTRICT,
  CONSTRAINT fk_credito_asesor FOREIGN KEY (asesor_id) REFERENCES empleado(id)
    ON UPDATE CASCADE ON DELETE RESTRICT,
  CONSTRAINT fk_credito_director FOREIGN KEY (director_id) REFERENCES empleado(id)
    ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

-- Usuarios del sistema. La clave se guarda como hash PBKDF2 (pbkdf2$iteraciones$sal$hash).
-- "empleado_id" es NULL para el administrador; asesores y directores apuntan a su empleado.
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
