# Créditos BBB – versión web

Migración a web de la aplicación de consola `creditosBBB` del segundo corte: **mismo concepto y
misma funcionalidad**, ahora con Servlets + JSP + JSTL y persistencia en MySQL mediante DAO JDBC.
Incluye el CRUD de clientes aportado por el equipo.

## Funcionalidad

| Módulo | Qué hace |
|---|---|
| Empleados | Registro de asesores y directores (salario básico y retención). |
| Clientes | Crear, consultar, editar y eliminar clientes (ingresos, egresos, antigüedad y vinculación; el asesor del cliente es quien inicia sesión). Un cliente con créditos no se puede eliminar. |
| Créditos | El asesor simula el crédito (tipo, monto, plazo). Aprobación automática: superávit ≥ 35 % de los ingresos y cuota ≤ 35 % de los ingresos. Si se aprueba: tabla de amortización, interés total, total pagado y mes en que los intereses igualan el monto. Si se rechaza por la cuota: plazo adecuado y botón para volver a simular. |
| Liquidación | Salario básico − retención + comisiones por cada crédito aprobado (porcentajes distintos para asesor y director según el tipo, por polimorfismo). |

Tipos de crédito (tasa mensual / plazo mínimo / comisión director / comisión asesor):

- Vehículo: 2 % / 60 meses / 3 % / 2 %
- Vivienda: 0,9 % / 180 meses / 4 % / 2,5 %
- Libre inversión: 5 % / 36 meses / 2,5 % / 1,5 %

Cuota fija: `R = A·i / (1 − (1+i)^−n)`

**Editar un cliente no cambia sus créditos anteriores.** Cada crédito guarda los ingresos y egresos
con los que se evaluó (`ingresos_cliente`, `egresos_cliente`) y se reconstruye con ellos. Los
cambios del cliente solo aplican a los créditos nuevos.

## Usuarios y roles

Hay que iniciar sesión (`/login`). El rol decide qué se ve y qué se puede hacer; cada permiso se valida
también en el servidor (si no corresponde, responde 403).

| Pantalla | Administrador | Asesor | Director |
|---|---|---|---|
| Empleados | registrar y crear su usuario | — | solo ver |
| Clientes | ver todos | crear, editar y eliminar los suyos | ver todos |
| Solicitar crédito | — | sí; él queda como asesor | — |
| Ver créditos | todos | los suyos | todos |
| Liquidación | la de cualquiera | solo la propia | solo la propia |
| Instructivo | sí | — | — |

Cada rol tiene su propio inicio, con su trabajo diario:

- **Asesor:** accesos a "Nuevo crédito" y "Nuevo cliente", sus clientes, sus créditos, sus comisiones y
  sus 5 créditos más recientes.
- **Director:** los créditos en los que es director, su comisión y los más recientes.
- **Administrador:** los totales, la nómina, los empleados sin usuario y el enlace al Instructivo
  (`/instructivo`), que explica cada sección, las reglas y los permisos.

Las contraseñas se guardan con PBKDF2 (nunca en claro). Los usuarios de prueba y sus contraseñas están
solo en `sql/datos_prueba.sql`. Si la base ya tenía empleados, tras `migracion_02` el administrador les da
usuario con "Asignar usuario" en la pantalla Empleados.

## Estructura

```
src/main/java/
  negocio/     Persona, Empleado (abstracta), Asesor, Director, Cliente, Credito,
               tipoCredito, Vinculacion, FilaAmortizacion   ← lógica del CLI
  servicios/   ServLiquidacionSalario, ServContrasenas (PBKDF2), ServResumen (inicio)
  datos/       Conexion (pool DBCP2), EmpleadoDaoJDBC, ClienteDaoJDBC, CreditoDaoJDBC,
               UsuarioDaoJDBC, Usuario, Rol
  web/         ServletInicio, ServletEmpleado, ServletCliente, ServletCredito,
               ServletLiquidacion, ServletLogin, ServletInstructivo, Peticiones, Acceso, UsuarioSesion,
               FiltroCodificacion (UTF-8), FiltroAutenticacion
src/main/webapp/WEB-INF/paginas/   vistas JSP (Bootstrap 4)
src/test/java/negocio/             12 pruebas JUnit que reproducen los resultados del CLI
src/test/java/servicios/           3 pruebas de ServContrasenas y 4 de ServResumen
src/test/java/datos/               2 pruebas de integración (clientes y usuarios) contra MySQL real
sql/                               esquema, datos de prueba, migraciones y usuario opcional
distribucion/                      lanzador para Windows
docs/                              arquitectura.html, diagramas UML, arquitectura y modelo ER
```

## Base de datos

Con MySQL o MariaDB (XAMPP) en el puerto 3306, ejecutar en este orden:

1. `sql/creditos_bbb.sql`: crea la base y las tablas `empleado`, `cliente`, `credito` y `usuario`.
2. `sql/datos_prueba.sql`: tres empleados, dos clientes, un crédito de ejemplo y sus usuarios (el administrador y uno por empleado). Las contraseñas de prueba están solo en el comentario de ese archivo. Si no se cargan los datos de prueba, ejecutar `sql/migracion_02_usuarios.sql` para crear el administrador.

Si la base se creó **antes** de la edición de clientes, ejecutar una sola vez
`sql/migracion_01_ingresos_en_credito.sql`. Agrega las dos columnas nuevas a `credito` y las llena
con los datos actuales de cada cliente.

Si la base se creó **antes** del inicio de sesión, ejecutar después (una sola vez)
`sql/migracion_02_usuarios.sql`: crea la tabla `usuario` y el administrador. Los empleados que ya existían
reciben usuario desde "Asignar usuario" en Empleados.

La conexión predeterminada es `localhost:3306/creditos_bbb` con `root` sin contraseña (lo normal en
XAMPP). Para otra configuración se usan variables de entorno antes de arrancar Tomcat:

```powershell
$env:CREDITOS_DB_URL = 'jdbc:mysql://localhost:3306/creditos_bbb?useSSL=false&serverTimezone=America/Bogota&allowPublicKeyRetrieval=true&characterEncoding=UTF-8'
$env:CREDITOS_DB_USER = 'root'
$env:CREDITOS_DB_PASSWORD = 'TU_CLAVE_LOCAL_DE_MYSQL'
```

`sql/usuario_aplicacion.sql` es opcional: crea un usuario `creditos_app` con permisos mínimos. No
guardes ninguna clave en el proyecto ni en el ZIP.

## Compilar y desplegar

```
mvn clean package
```

Genera `target/creditosBBB-web.war` (incluye JSTL, así que funciona en Tomcat 9 y en GlassFish 5).

- **NetBeans**: abrir la carpeta como proyecto Maven y ejecutar en GlassFish 5 o Tomcat 9.
- **Tomcat 9**: copiar el WAR a `webapps/` y arrancar con `bin/catalina.bat run` (Windows) o
  `bin/catalina.sh run` (Linux).
- **Windows sin instalar nada más que Java y XAMPP**: usar el paquete "para otro PC" con
  `Iniciar-CreditosBBB.cmd` (ver `distribucion/`). Pregunta el usuario y la clave de MySQL; con XAMPP
  basta presionar Enter en las dos preguntas.

Entrar a `http://localhost:8080/creditosBBB-web/`.

## Despliegue en Railway

La versión publicada corre en Railway, en el proyecto `creditos-bbb`, con dos servicios:

- **MySQL**: la plantilla oficial de Railway.
- **app**: se construye desde este repo con el `Dockerfile`. Maven compila el WAR y Tomcat 9 lo sirve
  como `ROOT`, en la raíz del dominio y en el puerto que asigna Railway. Cada push a `main` vuelve a
  desplegar.

Variables del servicio app:

```
CREDITOS_DB_URL=jdbc:mysql://${{MySQL.MYSQLHOST}}:${{MySQL.MYSQLPORT}}/creditos_bbb?useSSL=false&serverTimezone=America/Bogota&allowPublicKeyRetrieval=true&characterEncoding=UTF-8
CREDITOS_DB_USER=${{MySQL.MYSQLUSER}}
CREDITOS_DB_PASSWORD=${{MySQL.MYSQLPASSWORD}}
TZ=America/Bogota
```

`TZ` hace que las fechas de los créditos queden en hora de Colombia; el contenedor usa UTC por defecto.

Para cargar la base (MySQL nunca queda expuesto a internet):

1. Generar contraseñas nuevas y sus hashes con `ServContrasenas`, y armar un solo SQL con
   `sql/creditos_bbb.sql`, `sql/datos_prueba.sql` y los `UPDATE usuario SET clave_hash = ...`.
2. Crear en el proyecto un servicio temporal con la imagen `mysql:8`, política de reinicio `NEVER`,
   las variables `DB_HOST`, `DB_PORT`, `DB_USER` y `MYSQL_PWD` referenciadas a `${{MySQL.*}}` y ese SQL
   en base64 en `CARGA_SQL_B64`. Su comando de inicio decodifica el SQL y lo ejecuta con `mysql` por la
   red privada.
3. Revisar en su log los conteos (3 empleados, 2 clientes, 1 crédito y 4 usuarios) y eliminar el
   servicio temporal.

Las contraseñas de `datos_prueba.sql` son solo para uso local y no abren la versión publicada. Las de
Railway no están en este repo: las tiene el equipo.

## Pruebas

```
mvn test
```

Corre las 19 pruebas unitarias (12 de negocio, 3 de `ServContrasenas` y 4 de `ServResumen`). Las pruebas de integración usan MySQL real y se omiten por defecto; con la
base creada se activa así:

```
mvn -Dcreditos.db.integration=true test
```

Son 2 pruebas (21 en total con las unitarias), una por clase. `ClienteDaoIntegracionTest` crea un asesor, un director y un cliente temporales; registra, consulta y edita el cliente; registra un
crédito y comprueba que sigue aprobado (y con su comisión) después de editar los ingresos del cliente;
verifica que la base impide eliminar un cliente con créditos y borra sus datos al terminar. `UsuarioDaoIntegracionTest` registra un empleado con su usuario, lo busca, comprueba al administrador, que un usuario repetido falla sin dejar el empleado creado (una sola transacción) y que un empleado no puede tener dos usuarios.

## Verificación

Crédito de prueba de libre inversión por 5.000.000 a 36 meses (igual que en el CLI):
cuota $302.172, intereses $5.878.202, total $10.878.202, intereses = monto en el mes 25.
Comisión del asesor $75.000 y del director $125.000.

## Documentación

- `docs/arquitectura.html`: capas, pantallas, reglas, cálculo, liquidación, modelo de datos y diagramas UML.
- `docs/diagramas/`: casos de uso (14, con el inicio del día y el instructivo), clases (con el inicio por rol),
  secuencias (simular crédito, ver detalle y ver inicio del día) y modelo entidad-relación, en SVG y PNG.
  Dos se generan con un script:
  `python3 docs/diagramas/gen_er.py docs/diagramas/modelo_entidad_relacion.svg` y
  `python3 docs/diagramas/gen_secuencia_inicio.py docs/diagramas/secuencia_inicio.svg`.
- `docs/modelo-entidad-relacion.png`: el mismo modelo ER actualizado (las cuatro tablas, las columnas
  `ingresos_cliente` y `egresos_cliente` y la cardinalidad corregida: un asesor atiende muchos clientes).
- `docs/arquitectura.png`: exportado de Lucidchart
  (https://lucid.app/lucidchart/5dfb8d72-1c54-46e1-8bc4-753f1494f86b/edit).
  El ER original de Lucidchart (https://lucid.app/lucidchart/5f5789dd-1609-4414-87b9-395b4f1154da/edit)
  quedó desactualizado; la versión vigente es la de `docs/diagramas/`.

## Correcciones respecto al CLI

- Ya no muestra "plazo necesario" cuando el crédito fue aprobado (faltaban llaves en un `else`).
- El mensaje "intereses = monto" muestra el número del mes, no la cuota.
- El plazo adecuado ya no puede dar `NaN`: si no existe plazo posible, se informa.
- Se reemplazó `List.copyOf` (Java 10) por código compatible con Java 8.
- Las entradas no numéricas se validan en lugar de detener el programa.
