# Inicio por rol e instructivo – plan de implementación

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Objetivo:** que cada rol vea un inicio de trabajo diario y que el administrador tenga la página
`/instructivo` con la explicación de cada sección.

**Arquitectura:**

- Un servicio puro, `servicios.ServResumen`, filtra y ordena los créditos. Se prueba con JUnit.
- `ServletInicio` arma los datos de cada rol y `inicio.jsp` muestra un bloque por rol.
- `ServletInstructivo` responde solo al ADMIN, usando `Acceso.permitir`.

**Tecnologías:** Java 8 (target), Servlets 4, JSP+JSTL, Bootstrap 4, JUnit 4, Maven, y Tomcat 9 local
(pestaña "Tomcat creditosBBB"). Maven se descarga al scratchpad, con verificación sha512.

**Diseño:** `docs/diseno-inicio-por-rol.md`

## Restricciones globales

- No cambian las reglas de negocio, los DAO, el esquema ni los permisos existentes.
- `/instructivo` responde 403 a ASESOR y DIRECTOR (con `Acceso.permitir(request, response, Rol.ADMIN)`).
- El asesor solo ve sus clientes y créditos (`listarPorAsesor`). El director ve los créditos en los
  que `participaEn` es verdadero.
- Se mantiene el aviso operativo de `creditos.jsp` y los mensajes de resultado de `detalleCredito.jsp`.
- Estilo: Bootstrap 4 y el cabecero actual. Los textos van en español.
- Las 15 pruebas unitarias actuales siguen en verde.

## Puntos a revisar

1. **Asesor sin clientes ni créditos** (por ejemplo, uno recién creado). El inicio carga y muestra
   "Aún no tiene créditos" en lugar de una tabla vacía rota. Prueba: tarea 2, paso 4.
2. **Créditos con `fecha` nula** al ordenar los recientes. No debe lanzar NPE; esos créditos van al
   final. Prueba: tarea 1, `recientesConFechaNulaVanAlFinal`.
3. **Director sin créditos.** Comisión $0 y la tabla vacía con mensaje. Prueba: tarea 1,
   `participadosSinCoincidencias`, y tarea 2, paso 4.
4. **Admin con todos los empleados con usuario.** La lista de empleados sin usuario muestra "Todos los
   empleados tienen usuario". Prueba: tarea 2, paso 4.
5. **Asesor que intenta abrir `/instructivo` escribiendo la URL.** Debe recibir 403. Prueba: tarea 3,
   paso 3.

---

### Tarea 1: `ServResumen`

**Archivos:**

- Crear `src/main/java/servicios/ServResumen.java` y `src/test/java/servicios/ServResumenTest.java`.

**Interfaces que produce:**

- `List<Credito> participados(Empleado empleado, List<Credito> creditos)`: los créditos con
  `empleado.participaEn(c)`, en el mismo orden.
- `List<Credito> recientes(List<Credito> creditos, int cantidad)`: ordenados por `fecha` descendente.
  Los de fecha nula van al final y, como desempate, va primero el `id` mayor. Devuelve como máximo
  `cantidad` créditos y nunca modifica la lista original.

- [ ] **Paso 1: pruebas.** En `ServResumenTest` se arman los créditos con
  `new Asesor(1).simularCredito(cliente, new Director(2), ...)` y `setFecha`/`setId` (si no existe
  `setId`, se usa el desempate solo con la fecha).
  - `participadosFiltraPorDirector`: con 3 créditos, 2 del director 2 y 1 del director 3,
    `participados(new Director(2), lista).size() == 2`.
  - `participadosSinCoincidencias`: `participados(new Director(9), lista)` está vacío.
  - `recientesOrdenaYLimita`: con fechas 1, 3 y 2 de diciembre y `cantidad` 2, el resultado tiene las
    fechas 3 y 2 de diciembre, en ese orden, y la lista original no cambia.
  - `recientesConFechaNulaVanAlFinal`: el crédito con fecha nula queda último y no hay NPE.
- [ ] **Paso 2:** `mvn -q test -Dtest=ServResumenTest`. Esperado: falla de compilación porque
  `ServResumen` no existe.
- [ ] **Paso 3:** implementar con streams y `Comparator.comparing(Credito::getFecha,
  Comparator.nullsFirst(...)).reversed()` o algo equivalente que deje los nulos al final.
- [ ] **Paso 4:** `mvn -q test`. Esperado: 19 pruebas, 0 fallas (15 actuales más 4 nuevas; las 2 de
  integración se omiten).
- [ ] **Paso 5:** commit "ServResumen: créditos por participante y recientes".

### Tarea 2: inicio por rol y limpieza

**Archivos:**

- Modificar `web/ServletInicio.java`, `paginas/inicio.jsp` y `paginas/liquidacion.jsp` (quitar el
  párrafo de las líneas 7 a 10).

**Interfaces que consume:** `ServResumen` (tarea 1),
`ServLiquidacionSalario.liquidar(Empleado, List<Credito>).getTotalComisiones()` y
`UsuarioDaoJDBC.nombresPorEmpleado()`.

**Atributos que recibe `inicio.jsp`:**

- **Asesor:** `misClientes` (int), `misCreditos` (int), `misAprobados` (long), `misComisiones`
  (double) y `recientes` (`List<Credito>`, 5).
- **Director:** `creditosDirigidos` (int), `aprobados` (long), `rechazados` (long), `misComisiones` y
  `recientes`.
- **Admin:** `totalEmpleados`, `totalClientes`, `totalCreditos`, `creditosAprobados`, `totalNomina`
  (la suma de `getSalarioTotal()` de todos) y `sinUsuario` (`List<Empleado>`).

- [ ] **Paso 1:** en `ServletInicio`, una rama por rol. El empleado del asesor o director sale de
  `EmpleadoDaoJDBC.encontrar(empleadoId)`.
- [ ] **Paso 2:** en `inicio.jsp`, el título es "Hola, <nombre>" y hay un `c:choose` por rol, como
  dice el diseño.
  - Se quitan "Paso 1…4", el párrafo `lead` y la tabla de tipos.
  - La tabla de recientes tiene las columnas fecha, cliente, tipo, monto, estado (badge
    aprobado/rechazado) y un enlace a `creditos?accion=ver&idCredito=`.
  - El admin tiene una tarjeta "Instructivo" que enlaza a `/instructivo`.
- [ ] **Paso 3:** `mvn -q package`, copiar el WAR al Tomcat local y esperar el redeploy.
- [ ] **Paso 4:** probar con curl contra `localhost:8080/creditosBBB-web`, usando las claves de
  `sql/datos_prueba.sql` sin imprimirlas.
  - `aruiz` ve "Nuevo crédito" y 1 crédito reciente.
  - `jmedina` ve "Aún no tiene créditos".
  - `lpaz` ve su comisión de $125.000.
  - `admin` ve la nómina y "Todos los empleados tienen usuario".
  - Ninguno ve "Paso 1".
  - Liquidación ya no muestra el párrafo explicativo.
- [ ] **Paso 5:** commit "Inicio propio para cada rol".

### Tarea 3: instructivo del administrador

**Archivos:**

- Crear `web/ServletInstructivo.java` (`@WebServlet("/instructivo")`) y `paginas/instructivo.jsp`.
- Modificar `comunes/cabecero.jsp` (enlace en el menú solo si el rol es `ADMIN`) y el README (tabla
  de pantallas y estructura).

- [ ] **Paso 1:** en `doGet`, `if (!Acceso.permitir(request, response, Rol.ADMIN)) return;` y luego
  hacer forward a la JSP.
- [ ] **Paso 2:** `instructivo.jsp`:
  - Índice con anclas.
  - Secciones Inicio, Empleados, Clientes, Créditos (solicitud y detalle) y Liquidación. Cada una
    dice qué hace, quién la usa y los pasos para usarla.
  - "Reglas": el 35 %, la tabla de tipos de crédito (la que salió del inicio), la fórmula de la cuota
    y las comisiones.
  - "Permisos por rol": la tabla del README.
- [ ] **Paso 3:** en el Tomcat local, `admin` recibe 200 en `/instructivo` y ve el enlace en el
  menú; `aruiz` y `lpaz` reciben 403 y no ven el enlace.
- [ ] **Paso 4:** `mvn -q test`, 19 en verde. Commit "Instructivo del administrador".

### Tarea 4: despliegue

- [ ] **Paso 1:** `git push`. Railway vuelve a desplegar. Esperar a que el deploy quede en SUCCESS.
- [ ] **Paso 2:** en `https://bank.sbarragan.dev`, con las claves de
  `Third Cut/credenciales-railway.txt`, repetir las comprobaciones de la tarea 2, paso 4 (el asesor
  aruiz y el director lpaz) y de la tarea 3, paso 3.
