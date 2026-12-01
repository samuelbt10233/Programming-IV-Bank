# Despliegue en Railway – plan de implementación

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Objetivo:** publicar creditosBBB-web en Railway con la base MySQL de Railway, desplegando desde
`samuelbt10233/Programming-IV-Bank`.

**Arquitectura:** el `Dockerfile` en dos etapas compila el WAR con Maven y lo corre en Tomcat 9 como
ROOT. Railway tiene dos servicios en el proyecto `creditos-bbb`: MySQL y la app (desde GitHub). La
app lee `CREDITOS_DB_*` desde variables que referencian a MySQL.

**Tecnologías:** Docker (maven:3.9-eclipse-temurin-17 y tomcat:9.0-jre17-temurin), Railway (conector
MCP de la cuenta del usuario), git y gh, y el cliente `mysql` de XAMPP.

**Diseño:** `docs/diseno-despliegue-railway.md`

## Restricciones globales

- La raíz del repo es el contenido de `creditosBBB-web`. No se suben `target/`, `*.war` ni `*.zip`.
- No se cambia código Java ni JSP.
- Ninguna contraseña de la versión publicada se escribe en el repo ni en mensajes. Van solo a
  `Third Cut/credenciales-railway.txt`, fuera del repo.
- Variables del servicio app, textuales:
  - `CREDITOS_DB_URL=jdbc:mysql://${{MySQL.MYSQLHOST}}:${{MySQL.MYSQLPORT}}/creditos_bbb?useSSL=false&serverTimezone=America/Bogota&allowPublicKeyRetrieval=true&characterEncoding=UTF-8`
  - `CREDITOS_DB_USER=${{MySQL.MYSQLUSER}}`
  - `CREDITOS_DB_PASSWORD=${{MySQL.MYSQLPASSWORD}}`
  - `TZ=America/Bogota`
- El acceso TCP público a MySQL existe solo durante la carga de datos.
- No se modifican los otros proyectos de Railway del usuario ni su base local de XAMPP.

## Puntos a revisar con cuidado

1. **Tomcat no usa `$PORT`.** Si escucha en 8080 y Railway asigna otro puerto, la URL da 502.
   Prueba: tarea 3, paso 4 (la URL pública responde 200 en `/login`).
2. **La app arranca antes de que exista `creditos_bbb`.** Esperado: el pool de conexiones se crea
   recién en la primera consulta, así que tras cargar la base responde sin redeploy. Prueba: tarea 4,
   paso 5.
3. **Las claves de `datos_prueba.sql` abren la versión publicada.** Esperado: no. Prueba: tarea 4,
   paso 5.
4. **Las fechas salen en UTC.** Esperado: la hora de Colombia. Prueba: tarea 4, paso 6.
5. **La base sigue expuesta.** Esperado: sin TCP proxy al terminar. Prueba: tarea 4, paso 7.

---

### Tarea 1: Dockerfile, .gitignore y README

**Archivos:**

- Crear `Dockerfile`.
- Crear `.dockerignore` (`target/`, `.git/`, `docs/`, `distribucion/`, `*.zip`).
- Crear `.gitignore` (`target/`, `*.war`, `*.zip`, `.idea/`, `.vscode/`).
- Modificar `README.md`: nueva sección "Despliegue en Railway".

- [ ] **Paso 1: escribir el `Dockerfile`.**
  - **Etapa `build`:** `FROM maven:3.9-eclipse-temurin-17`, copia `pom.xml` y `src/`, y ejecuta
    `mvn -B package`.
  - **Etapa final:** `FROM tomcat:9.0-jre17-temurin`.
    - `rm -rf /usr/local/tomcat/webapps/*` y copia el WAR como `webapps/ROOT.war`.
    - El `CMD` en shell form hace tres cosas:
      - `sed` para cambiar `port="8080"` por `port="${PORT:-8080}"`;
      - `sed` para cambiar `<Server port="8005"` por `<Server port="-1"`;
      - `exec catalina.sh run`.
    - `EXPOSE 8080`.
- [ ] **Paso 2: comprobar el build.** Si `docker` existe en el equipo, ejecutar
  `docker build -t creditos-bbb .` y `docker run -e PORT=9090 -p 9090:9090`: `/login` debe responder
  302 o 200 (sin base, el login igual se muestra). Si no hay docker, la verificación pasa a la
  tarea 3, paso 3.
- [ ] **Paso 3: README.**
  - Servicios y variables, copiadas de las restricciones globales.
  - Cómo cargar la base: TCP proxy temporal, ejecutar los dos scripts y luego cambiar las claves.
  - Que las credenciales de Railway no están en el repo.

### Tarea 2: Repo en GitHub

- [ ] **Paso 1:** en `creditosBBB-web`, ejecutar `git init -b main`, `git add -A` y revisar
  `git status`: no debe haber `target/` ni ZIP.
- [ ] **Paso 2:** buscar secretos antes del commit. `grep` en el árbol del índice: solo puede
  aparecer `credenciales-railway` como mención en el README y en los docs, nunca un valor.
- [ ] **Paso 3:** commit "Créditos BBB web: login por rol y despliegue en Railway", con el
  Co-Authored-By indicado.
- [ ] **Paso 4:** `git remote add origin https://github.com/samuelbt10233/Programming-IV-Bank.git` y
  `git push -u origin main`. `gh repo view` debe mostrar el README.

### Tarea 3: Proyecto en Railway

- [ ] **Paso 1:** crear el proyecto `creditos-bbb` y desplegar en él la plantilla oficial de MySQL.
  El servicio debe llamarse `MySQL` (si se llama distinto, ajustar las referencias `${{...}}`).
- [ ] **Paso 2:**
  - Crear el servicio `app` desde el repo `samuelbt10233/Programming-IV-Bank`, rama `main`.
  - Fijar las 4 variables de las restricciones globales.
  - Generar el dominio público.
- [ ] **Paso 3:** esperar el deploy. El build debe terminar con éxito y los logs deben mostrar
  `Server startup in` y el despliegue de `ROOT.war`. Si falla, revisar el diagnóstico del deploy.
- [ ] **Paso 4:** `curl` a `https://<dominio>/login` debe dar 200.

### Tarea 4: Base de datos y credenciales

- [ ] **Paso 1:** crear un TCP proxy en el servicio MySQL (puerto 3306) y leer el host y el puerto
  públicos y las credenciales de las variables del servicio, sin imprimir la contraseña.
- [ ] **Paso 2:** ejecutar `sql/creditos_bbb.sql` y `sql/datos_prueba.sql` con
  `/opt/lampp/bin/mysql --no-defaults` contra el proxy. Debe quedar
  `empleado/cliente/credito/usuario = 3/2/1/4`.
- [ ] **Paso 3: generar las contraseñas nuevas.**
  - 4 contraseñas aleatorias de 16 caracteres con `secrets`.
  - Sus hashes salen de `ServContrasenas.generarHash` (compilar con Maven o usar `javac` contra
    `src/main/java`).
  - Ejecutar `UPDATE usuario SET clave_hash=? WHERE nombre_usuario=?` en la base de Railway.
- [ ] **Paso 4:** escribir `Third Cut/credenciales-railway.txt` con la URL, los usuarios y las
  claves. Permisos 600.
- [ ] **Paso 5: probar las claves.**
  - `curl` POST `/login` con `admin` y la clave nueva: 302 a `/inicio`, y la página muestra
    "Administrador".
  - Con la clave de `datos_prueba.sql`: "Usuario o contraseña incorrectos".
- [ ] **Paso 6: probar la hora.**
  - Como `aruiz`, solicitar un crédito de libre inversión de 5.000.000 a 36 meses para su cliente de
    prueba. La cuota debe ser $302.172.
  - `fecha` en la base debe estar a ±2 minutos de la hora de Colombia.
  - Borrar ese crédito.
- [ ] **Paso 7:** eliminar el TCP proxy. La lista de proxies del servicio MySQL debe quedar vacía.
