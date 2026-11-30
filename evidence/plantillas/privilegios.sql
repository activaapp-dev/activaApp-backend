-- Plantilla — usuarios y privilegios (NO ejecutar tal cual en producción)
-- Ejecución real: evidence/privilegios_activaapp_db.txt
-- Base: activaapp_db. La app necesita DML; Flyway necesita DDL.

CREATE USER IF NOT EXISTS 'activaapp_app'@'%' IDENTIFIED BY '***';
GRANT SELECT, INSERT, UPDATE, DELETE ON activaapp_db.* TO 'activaapp_app'@'%';

CREATE USER IF NOT EXISTS 'activaapp_migrator'@'%' IDENTIFIED BY '***';
GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, DROP, INDEX, REFERENCES
  ON activaapp_db.* TO 'activaapp_migrator'@'%';

FLUSH PRIVILEGES;

-- Evidencia a guardar en evidence/privilegios.txt
SHOW GRANTS FOR 'activaapp_app'@'%';
SHOW GRANTS FOR 'activaapp_migrator'@'%';
SELECT CURRENT_USER(), DATABASE();

-- Pruebas negativas: ambas deben fallar con error de permisos
-- mysql -u activaapp_app -p -e 'DROP TABLE activaapp_db.usuarios;'
-- mysql -u activaapp_app -p -e 'ALTER TABLE activaapp_db.usuarios ADD COLUMN x INT;'
