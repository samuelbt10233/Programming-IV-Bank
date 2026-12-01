# Diseño: despliegue de creditosBBB-web en Railway

Fecha: 2026-12-01 · Estado: propuesto

## Por qué

La aplicación debe quedar publicada en internet para la presentación. Tanto la aplicación como la
base MySQL deben correr en Railway, sin otro proveedor. El código sale del repo público
`samuelbt10233/Programming-IV-Bank`, que hoy está vacío.

## Objetivos

- Una URL pública de Railway donde la aplicación funcione igual que en local, con login por rol.
- Que cada `git push` a `main` vuelva a desplegar la aplicación.
- La base MySQL de Railway con el esquema y los datos de demostración: 3 empleados, 2 clientes,
  1 crédito y los 4 usuarios.

## No objetivos

- Dominio propio, CI con pruebas de integración en la nube y respaldos programados.
- Cambiar el código Java o las pantallas.

## Anti-objetivos

Si pasa algo de esto, el despliegue no cumple aunque "funcione":

- Que las contraseñas de la versión publicada estén en el repo público (en texto o en un hash de
  una clave débil conocida).
- Que la base de Railway quede expuesta a internet después de cargarla.
- Que las fechas de los créditos salgan corridas 5 horas (el contenedor usa UTC; Colombia es UTC-5).

## Enfoques considerados

- **A. `Dockerfile` en el repo (elegido).**
  - Railway compila el WAR con Maven y lo corre en Tomcat 9, el mismo servidor que en local.
  - Se despliega solo con cada push.
  - No toca el código Java.
- B. Detección automática de Railway. Se descartó porque compila con Maven pero no sabe ejecutar un
  WAR. Habría que embeber Tomcat y cambiar el `pom.xml`.
- C. Subir el WAR compilado desde el equipo. Se descartó porque no queda conectado a GitHub y cada
  cambio exige compilar y subir a mano.

## Diseño

**Repo.**

- La raíz del repo es el contenido de `creditosBBB-web`: `pom.xml`, `src/`, `sql/`, `docs/`,
  `distribucion/` y el README.
- Nuevo `.gitignore`: `target/`, `*.war`, `*.zip`, `.idea/` y `.vscode/`.
- Primer commit en `main` y push a `https://github.com/samuelbt10233/Programming-IV-Bank`.

**Dockerfile** (en la raíz). Tiene dos etapas:

1. `maven:3.9-eclipse-temurin-17` ejecuta `mvn -B package`. Corren las pruebas unitarias; la de
   integración se omite, como en local.
2. `tomcat:9.0-jre17-temurin`:
   - Borra las aplicaciones de ejemplo y copia el WAR como `webapps/ROOT.war`, para que la app
     quede en la raíz de la URL.
   - Al arrancar, reemplaza el puerto 8080 de `conf/server.xml` por `$PORT`, el que asigna Railway
     (8080 si no existe), deshabilita el puerto de apagado (`-1`) y ejecuta `catalina.sh run`.

**Railway** (lo creo con la conexión a tu cuenta). Proyecto nuevo `creditos-bbb` con dos servicios:

- **MySQL**: plantilla oficial de Railway.
- **app**: conectado al repo de GitHub, rama `main`. Variables:
  - `CREDITOS_DB_URL` = `jdbc:mysql://${{MySQL.MYSQLHOST}}:${{MySQL.MYSQLPORT}}/creditos_bbb?useSSL=false&serverTimezone=America/Bogota&allowPublicKeyRetrieval=true&characterEncoding=UTF-8`
  - `CREDITOS_DB_USER` = `${{MySQL.MYSQLUSER}}`
  - `CREDITOS_DB_PASSWORD` = `${{MySQL.MYSQLPASSWORD}}`
  - `TZ` = `America/Bogota`, para que `LocalDateTime.now()` guarde la hora de Colombia.

  El servicio usa la red privada de Railway hacia MySQL y tiene un dominio público generado
  (`*.up.railway.app`).

**Carga de la base.**

- Se abre un acceso TCP temporal a MySQL y se ejecutan `sql/creditos_bbb.sql` y
  `sql/datos_prueba.sql`.
- Luego se reemplazan los hashes de los 4 usuarios por los de contraseñas nuevas, aleatorias y
  fuertes, generadas aquí con `ServContrasenas`.
- Al terminar se elimina el acceso TCP, y la base queda accesible solo desde la red privada de
  Railway.

**Credenciales.**

- Las contraseñas de Railway se guardan en `Third Cut/credenciales-railway.txt`, fuera de la
  carpeta del repo, y nunca se suben.
- Las de `datos_prueba.sql` siguen siendo para uso local y no abren la versión publicada.

**README.** Nueva sección "Despliegue en Railway": servicios, variables, cómo cargar la base y
dónde están las credenciales (fuera del repo).

**Verificación.**

- El build de Railway termina bien.
- La URL pública muestra el login.
- Se puede entrar con `admin` usando la clave nueva, y no con la de `datos_prueba.sql`.
- Al solicitar un crédito de prueba, la fecha sale en hora de Colombia. Ese crédito se borra
  después.
- MySQL no tiene acceso TCP público.

## A criterio de quien construya

Nombre exacto del servicio de la app, flags de Maven y logs de Tomcat.
