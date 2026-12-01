# Login por rol – plan de implementación

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Objetivo:** que cada usuario inicie sesión y que su rol (ADMIN, ASESOR o DIRECTOR) limite lo que ve y
puede hacer en creditosBBB-web.

**Arquitectura:**

- Tabla `usuario` con su DAO.
- `ServletLogin` para entrar y salir.
- `FiltroAutenticacion` en `/*` para exigir sesión.
- Clase `web.Acceso`, que cada servlet usa para validar el rol y el dueño antes de leer o escribir.
- Contraseñas con PBKDF2 del JDK.

**Tecnologías:** Java 8 (target), Servlets 4, JSP + JSTL, JDBC (DBCP2) sobre MariaDB/MySQL de XAMPP,
JUnit 4.13.2, Maven y Bootstrap 4.

**Diseño:** `docs/diseno-login.md`

**Sin git:** el proyecto no es un repositorio. En lugar de commits, cada tarea termina compilando y
corriendo las pruebas.

Comandos (`$T` = `scratchpad/tools`):

- `MVN`: `JAVA_HOME=/usr/lib/jvm/java-21-openjdk $T/apache-maven-3.9.9/bin/mvn -B -q -Dmaven.repo.local=$T/m2`
- `DB`: `/opt/lampp/bin/mysql --no-defaults -h127.0.0.1 -P3306 -uroot creditos_bbb`

## Restricciones globales

- Las contraseñas nunca se guardan en claro ni van escritas en el código Java. Formato almacenado:
  `pbkdf2$<iteraciones>$<salBase64>$<hashBase64>`, con PBKDF2WithHmacSHA256, 120000 iteraciones, sal de
  16 bytes y hash de 256 bits.
- Toda restricción se valida en el servidor, en GET y en POST. Ocultar enlaces es solo cosmético.
- Si un rol no tiene permiso: `response.sendError(403)` y la página `error.jsp`.
- Si el usuario o la contraseña fallan, el mensaje es siempre "Usuario o contraseña incorrectos".
- No se cambia la lógica del paquete `negocio`.
- El código sigue el estilo actual: DAO con `try`-with-resources, `DatosException` y mensajes flash en
  `Peticiones`.
- Compatible con Java 8: sin `var` ni `List.of`.

## Puntos a revisar con cuidado

1. **Un asesor cambia el `idCliente` o el `idCredito` en la URL o en el formulario** y apunta a un
   cliente o crédito de otro asesor. Esperado: 403, sin cambios en la base. Pruebas: tarea 5,
   paso 6, y tarea 6, paso 4.
2. **Una sesión vencida envía un POST.** Esperado: redirige a `/login` sin procesar nada.
   Prueba: tarea 3, paso 5.
3. **Ya existe el nombre de usuario al registrar un empleado.** Esperado: mensaje "Ya existe el usuario
   X" y el empleado tampoco se crea, porque es una sola transacción. Prueba: tarea 2, paso 1.
4. **Las bases creadas antes de esta versión no tienen la tabla `usuario`.** Esperado: la migración 02
   crea la tabla y el administrador. Los empleados existentes reciben usuario desde "Asignar usuario".
   Prueba: tarea 1, paso 6, y tarea 4, paso 5.
5. **Un empleado cambia de sesión, o el administrador entra en el mismo navegador.** Esperado: el login
   invalida la sesión anterior y crea un id de sesión nuevo. Prueba: tarea 3, paso 5.

---

### Tarea 1: Contraseñas y esquema

**Archivos:**

- Crear `src/main/java/servicios/ServContrasenas.java`.
- Crear `src/test/java/servicios/ServContrasenasTest.java`.
- Modificar `sql/creditos_bbb.sql` (tabla `usuario` al final).
- Modificar `sql/datos_prueba.sql` (usuarios de prueba).
- Crear `sql/migracion_02_usuarios.sql`.

**Interfaces que produce:**

- `public String generarHash(String clave)`
- `public boolean verificar(String clave, String hashGuardado)`: devuelve `false` si el formato es
  inválido; no lanza excepción.

- [ ] **Paso 1: escribir la prueba que falla**

```java
@Test public void verificaLaClaveCorrecta() {
    ServContrasenas s = new ServContrasenas();
    String h = s.generarHash("clave-prueba");
    assertTrue(h.startsWith("pbkdf2$120000$"));
    assertTrue(s.verificar("clave-prueba", h));
}
@Test public void rechazaClaveErradaYFormatoInvalido() {
    ServContrasenas s = new ServContrasenas();
    String h = s.generarHash("clave-prueba");
    assertFalse(s.verificar("otra", h));
    assertFalse(s.verificar("clave-prueba", "texto-plano"));
    assertFalse(s.verificar("clave-prueba", null));
}
@Test public void cadaHashUsaSalDistinta() {
    ServContrasenas s = new ServContrasenas();
    assertNotEquals(s.generarHash("igual"), s.generarHash("igual"));
}
```

- [ ] **Paso 2:** `MVN test -Dtest=ServContrasenasTest` falla porque la clase no existe.
- [ ] **Paso 3: implementar `ServContrasenas`.**
  - Usar `SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")`, `SecureRandom` y `Base64`.
  - Comparar con `MessageDigest.isEqual`.
  - En `verificar`, capturar cualquier excepción de formato y devolver `false`.
- [ ] **Paso 4:** `MVN test` pasa con 15 pruebas (12 + 3) y la de integración omitida.
- [ ] **Paso 5: escribir el SQL.**

Tabla `usuario`:

```sql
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
```

`datos_prueba.sql` agrega:

- `admin` (ADMIN, sin empleado);
- `aruiz` (ASESOR, cédula 1010000001);
- `jmedina` (ASESOR, 1010000002);
- `lpaz` (DIRECTOR, 1010000003).

Detalles:

- Se usa `INSERT IGNORE ... SELECT ... FROM empleado WHERE cedula = ...`.
- Las contraseñas de prueba se escriben solo en el comentario del script. Sus hashes se generan con
  `ServContrasenas` desde `jshell --class-path target/classes`.

`migracion_02_usuarios.sql`:

- Repite el `CREATE TABLE` y solo el usuario `admin`.
- Lleva un comentario que dice que los empleados existentes reciben usuario desde la pantalla
  Empleados ("Asignar usuario").

- [ ] **Paso 6: probar los scripts.**
  - Cargar `creditos_bbb.sql` y `datos_prueba.sql` en una base temporal `creditos_bbb_tmp`: debe dar
    4 usuarios.
  - Aplicar `migracion_02` a una copia del esquema anterior y verificar que la tabla existe.
  - Borrar la base temporal.
  - Respaldar la base real (`mysqldump` al scratchpad) y aplicarle `migracion_02`.

### Tarea 2: Acceso a datos de usuarios

**Archivos:**

- Crear `src/main/java/datos/Rol.java` (enum `ADMIN, ASESOR, DIRECTOR`).
- Crear `src/main/java/datos/Usuario.java`: POJO con `id`, `nombreUsuario`, `claveHash`, `rol`,
  `Integer empleadoId` y `nombreCompleto`.
- Crear `src/main/java/datos/UsuarioDaoJDBC.java`.
- Modificar `src/main/java/datos/EmpleadoDaoJDBC.java`.
- Modificar `src/main/java/datos/ClienteDaoJDBC.java`.
- Modificar `src/main/java/datos/CreditoDaoJDBC.java`.
- Crear `src/test/java/datos/UsuarioDaoIntegracionTest.java`.

**Interfaces que produce:**

- En `UsuarioDaoJDBC`:
  - `Usuario encontrarPorNombre(String nombreUsuario)`: devuelve `null` si no existe.
    `nombreCompleto` sale del `LEFT JOIN` con `empleado`; para el admin es "Administrador".
  - `int insertar(Usuario usuario)`: un empleado que ya tiene usuario da
    `DatosException("El empleado ya tiene usuario")`.
  - `Map<Integer, String> nombresPorEmpleado()`: relaciona `empleado_id` con `nombre_usuario`.
- En `EmpleadoDaoJDBC`:
  - `int insertar(Empleado empleado, String nombreUsuario, String claveHash)`: una sola conexión con
    `setAutoCommit(false)`. Inserta el empleado (con `RETURN_GENERATED_KEYS` y `empleado.setId`) y
    luego el usuario con rol igual al cargo. Hace commit, o rollback si algo falla.
  - Mensajes de error:
    - "Ya existe un empleado con la cédula N";
    - "Ya existe el usuario X". Para distinguirlo, revisar si el mensaje de la
      `SQLIntegrityConstraintViolationException` contiene `uq_usuario_nombre`.
- `ClienteDaoJDBC.listarPorAsesor(int idAsesor)`.
- `CreditoDaoJDBC.listarPorAsesor(int idAsesor)`.

- [ ] **Paso 1: escribir la prueba de integración.**
  - Usa el mismo `Assume` que `ClienteDaoIntegracionTest`.
  - Registra un asesor temporal con `insertar(emp, "prueba_<base>", hash)`.
  - `encontrarPorNombre` devuelve rol `ASESOR`, `empleadoId == emp.getId()` y un hash que
    `ServContrasenas.verificar` acepta.
  - Registrar otro empleado con el mismo nombre de usuario lanza `DatosException` con el mensaje
    "Ya existe el usuario prueba_<base>". Además, `empleadoDao.listar()` no contiene esa segunda
    cédula, lo que prueba el rollback.
  - `listarPorAsesor` de cliente y de crédito devuelven listas vacías para ese asesor nuevo.
  - Limpieza: `DELETE FROM empleado WHERE cedula IN (...)`; el usuario se borra en cascada.
- [ ] **Paso 2:** `MVN -Dcreditos.db.integration=true test` falla porque faltan los métodos.
- [ ] **Paso 3:** implementar las clases y métodos de "Interfaces que produce".
- [ ] **Paso 4:** `MVN -Dcreditos.db.integration=true test` pasa todo: 15 pruebas unitarias y 2 de
  integración.

### Tarea 3: Login, logout y filtro

**Archivos:**

- Crear `src/main/java/web/UsuarioSesion.java`: `Serializable`, sin hash. Getters `getId()`,
  `getNombreUsuario()`, `getRol()` (devuelve `Rol`), `getEmpleadoId()` (devuelve `Integer`) y
  `getNombreCompleto()`.
- Crear `src/main/java/web/Acceso.java`.
- Crear `src/main/java/web/ServletLogin.java`.
- Crear `src/main/java/web/FiltroAutenticacion.java`.
- Crear `src/main/webapp/WEB-INF/paginas/login.jsp`.
- Modificar `src/main/webapp/WEB-INF/web.xml`: agregar `<error-page>` para el 403.
- Modificar `src/main/webapp/WEB-INF/paginas/error.jsp`: título "Acceso denegado" cuando el código
  es 403.
- Modificar `src/main/webapp/WEB-INF/paginas/comunes/cabecero.jsp`.

**Interfaces que produce:**

- `Acceso.ATRIBUTO = "usuario"`: atributo de sesión.
- `static UsuarioSesion usuario(HttpServletRequest)`
- `static boolean tieneRol(HttpServletRequest, Rol... roles)`
- `static boolean permitir(HttpServletRequest, HttpServletResponse, Rol... roles) throws IOException`:
  si el usuario no tiene el rol, hace `sendError(403)` y devuelve `false`.
- `static boolean esAsesor(HttpServletRequest)`
- Rutas:
  - `GET /login`: formulario. Si ya hay sesión, redirige a `/inicio`.
  - `POST /login`: parámetros `usuario` y `clave`.
  - `POST /logout`.

Comportamiento:

- **`POST /login` con datos correctos:**
  - Invalida la sesión anterior, crea una nueva y guarda `UsuarioSesion`.
  - Redirige a `/inicio` (PRG).
- **`POST /login` con datos incorrectos:** muestra de nuevo el formulario con el mensaje genérico y
  conserva el usuario escrito.
- **`POST /logout`:** invalida la sesión y redirige a `/login`.
- **`FiltroAutenticacion` (`@WebFilter("/*")`):**
  - Deja pasar la ruta `/login`.
  - Sin sesión o sin el atributo `usuario`, redirige a `/login`.
  - Agrega `Cache-Control: no-store` para que el botón Atrás no muestre páginas después de cerrar
    sesión.
- **`cabecero.jsp`:**
  - Los enlaces se muestran según el rol:
    - Empleados: ADMIN y DIRECTOR.
    - Clientes y Créditos: todos.
    - Liquidación: todos.
  - A la derecha: nombre, rol en un badge y un formulario POST con el botón "Cerrar sesión".
  - En la página de login (sin sesión) la barra no muestra enlaces.

- [ ] **Paso 1:** implementar las clases y JSP de esta tarea. `login.jsp` es una tarjeta centrada de
  Bootstrap con usuario, contraseña y el botón "Ingresar", incluida con `cabecero` y `piePagina`.
- [ ] **Paso 2:** `MVN clean package`, copiar el WAR a Tomcat (`webapps/`) y esperar el redespliegue.
- [ ] **Paso 3:** `curl` a `/clientes` sin cookie da 302 hacia `/login`.
- [ ] **Paso 4:** en el navegador, entrar con `admin`: llega a Inicio y ve su nombre y "Cerrar sesión".
- [ ] **Paso 5: revisar sesiones.**
  - `JSESSIONID` cambia después del login (comparar `document.cookie` o la respuesta de `curl -c`).
  - Después de cerrar sesión, un `curl -X POST /clientes` con la cookie vieja da 302 a `/login`, y la
    base no cambia.
  - Datos incorrectos muestran "Usuario o contraseña incorrectos".

### Tarea 4: Empleados (solo el administrador escribe)

**Archivos:**

- Modificar `src/main/java/web/ServletEmpleado.java`.
- Modificar `src/main/webapp/WEB-INF/paginas/empleados.jsp`.

**Usa:** `Acceso.permitir`, `EmpleadoDaoJDBC.insertar(Empleado, String, String)`,
`UsuarioDaoJDBC.insertar` y `UsuarioDaoJDBC.nombresPorEmpleado()`.

Comportamiento:

- **GET:** permitido para ADMIN y DIRECTOR. Agrega el atributo `usuarios` (el mapa) para la nueva
  columna "Usuario" de la tabla.
- **POST:** solo ADMIN.
  - Sin `accion`: registra el empleado con `usuario` y `clave`. La clave debe tener mínimo 8 caracteres
    y se repite en el campo `clave2`, que debe coincidir.
  - `accion=asignarUsuario` con `idEmpleado`, `usuario` y `clave`: crea el usuario de un empleado
    existente que no tiene. El rol sale del cargo.
- **JSP:** el formulario de registro y los botones "Asignar usuario" solo se muestran al ADMIN.
  "Asignar usuario" abre un formulario pequeño que se despliega en la fila (`<details>`).

- [ ] **Paso 1:** implementar.
- [ ] **Paso 2:** compilar y desplegar como en la tarea 3, paso 2.
- [ ] **Paso 3:** como ADMIN, registrar un asesor temporal con su usuario y luego entrar con ese
  usuario.
- [ ] **Paso 4:**
  - Como DIRECTOR, `/empleados` muestra la tabla sin formulario.
  - Un `curl -X POST /empleados` con la cookie del director da 403.
  - Como ASESOR, `GET /empleados` da 403.
- [ ] **Paso 5:** en la base real (ya migrada), asignar usuario a un empleado que no tenga y confirmar
  que puede entrar.

### Tarea 5: Clientes (cada asesor, los suyos)

**Archivos:**

- Modificar `src/main/java/web/ServletCliente.java`.
- Modificar `src/main/webapp/WEB-INF/paginas/clientes.jsp`.
- Modificar `src/main/webapp/WEB-INF/paginas/editarCliente.jsp`.

**Usa:** `Acceso` y `ClienteDaoJDBC.listarPorAsesor`.

Comportamiento:

- **GET listar:**
  - ASESOR: `listarPorAsesor(empleadoId)`.
  - ADMIN y DIRECTOR: `listar()`.
- **`GET accion=editar` y todos los POST:** solo ASESOR, y además el cliente debe ser suyo
  (`cliente.getAsesor().getId() == empleadoId`). Si no es suyo, 403.
- **POST insertar o actualizar:** `idAsesor` se ignora y se toma de la sesión.
- **JSP:**
  - Se quita el `<select>` de asesor de los dos formularios.
  - El formulario de creación y los botones Editar/Eliminar solo se muestran al ASESOR.
  - Para ADMIN y DIRECTOR la tabla ocupa todo el ancho (`col-12`).

- [ ] **Paso 1:** implementar.
- [ ] **Paso 2:** compilar y desplegar.
- [ ] **Paso 3:** `aruiz` ve solo sus clientes. `jmedina` no ve los de `aruiz`.
- [ ] **Paso 4:** `aruiz` crea un cliente. En la base queda `asesor_id` = id de `aruiz`.
- [ ] **Paso 5:** el DIRECTOR ve todos los clientes, sin formulario ni botones.
- [ ] **Paso 6:** con la cookie de `jmedina`, `GET /clientes?accion=editar&idCliente=<cliente de aruiz>`
  y el POST `accion=eliminar` con ese id dan 403, y el cliente sigue en la base.

### Tarea 6: Créditos, liquidación e inicio

**Archivos:**

- Modificar `src/main/java/web/ServletCredito.java`.
- Modificar `src/main/java/web/ServletLiquidacion.java`.
- Modificar `src/main/java/web/ServletInicio.java`.
- Modificar `src/main/webapp/WEB-INF/paginas/creditos.jsp`.
- Modificar `src/main/webapp/WEB-INF/paginas/inicio.jsp`.
- Modificar `src/main/webapp/WEB-INF/paginas/liquidacion.jsp` solo si hace falta un texto por rol.

**Usa:** `Acceso`, `CreditoDaoJDBC.listarPorAsesor` y `ClienteDaoJDBC.listarPorAsesor`.

Comportamiento:

- **Créditos:**
  - Listar: ASESOR solo los suyos; ADMIN y DIRECTOR todos.
  - `accion=ver`: el ASESOR solo los suyos (si no, 403).
  - POST: solo ASESOR. El asesor sale de la sesión, el `idAsesor` del formulario se ignora y el
    cliente debe ser suyo (si no, 403). El formulario lista solo sus clientes y quita el select de
    asesor; el de director se queda.
- **Liquidación:**
  - ADMIN: todos los empleados, como hoy.
  - ASESOR y DIRECTOR: solo su propio empleado. Los totales se calculan sobre esa lista.
- **Inicio:**
  - ASESOR: totales de sus clientes y sus créditos.
  - ADMIN y DIRECTOR: todo.
  - La tarjeta de Empleados se oculta al ASESOR.

- [ ] **Paso 1:** implementar.
- [ ] **Paso 2:** compilar y desplegar.
- [ ] **Paso 3:** `aruiz` solicita un crédito de libre inversión de 5.000.000 a 36 meses para su
  cliente. Debe quedar con la cuota $302.172 y el asesor `aruiz`.
- [ ] **Paso 4:**
  - Con la cookie de `jmedina`: `?accion=ver&idCredito=<crédito de aruiz>` da 403.
  - Un POST con `idCliente` de un cliente de `aruiz` da 403 y no crea crédito (contar las filas antes
    y después).
- [ ] **Paso 5:** cada rol ve en Liquidación lo que le corresponde: ADMIN todas las filas; `lpaz` y
  `aruiz`, solo la suya.
- [ ] **Paso 6:** borrar los datos temporales creados en las pruebas manuales; los datos del usuario
  no se tocan.

### Tarea 7: Documentación y entrega

**Archivos:**

- Modificar `README.md`:
  - Sección "Usuarios y roles": la tabla de permisos.
  - Las contraseñas de prueba se remiten a `sql/datos_prueba.sql`.
  - Mencionar `migracion_02` y "Asignar usuario".
- Modificar `docs/arquitectura.html`:
  - Capa web: `ServletLogin`, `FiltroAutenticacion` y `Acceso`.
  - Tabla `usuario` en el modelo de datos.
  - Pantalla de login.
  - El chip de número de pruebas.
- Modificar `docs/diagramas/casos_de_uso.svg` y `.png`: actor Administrador, caso "Iniciar sesión"
  (incluido por los demás) y "Gestionar empleados" asociado al Administrador.
- Modificar `docs/diagramas/clases.svg` y `.png`: paquete de seguridad con `Usuario`, `Rol`,
  `UsuarioDaoJDBC`, `ServContrasenas` y `UsuarioSesion`.
- Modificar `docs/diseno-login.md`: estado "implementado" y la nota de "Asignar usuario".

- [ ] **Paso 1:** actualizar los documentos y volver a generar los PNG a 1.5x (`rsvg-convert` o el
  navegador).
- [ ] **Paso 2:** `MVN -Dcreditos.db.integration=true clean package` pasa todas las pruebas.
- [ ] **Paso 3:** volver a publicar el artifact del HTML informativo y regenerar
  `creditosBBB-web-avance.zip` y `creditosBBB-web-para-otro-PC.zip` con el WAR nuevo.
