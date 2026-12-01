-- OPCIONAL. Con XAMPP la aplicacion funciona con root sin clave y este script no hace falta.
-- Crea un usuario propio para la aplicacion con solo los permisos que necesita.
-- Funciona en MariaDB (XAMPP) y en MySQL 8. Cambie la clave antes de ejecutarlo y no la
-- guarde en el proyecto: se escribe al iniciar la aplicacion (lanzador o CREDITOS_DB_PASSWORD).

CREATE USER IF NOT EXISTS 'creditos_app'@'localhost' IDENTIFIED BY 'CAMBIE_ESTA_CLAVE';

GRANT SELECT, INSERT, UPDATE, DELETE ON creditos_bbb.* TO 'creditos_app'@'localhost';
