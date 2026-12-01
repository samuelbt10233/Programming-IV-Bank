# Diseño: login por rol en creditosBBB-web

Fecha: 2026-12-01 · Estado: implementado

## Por qué

Hoy cualquiera que abre la aplicación entra a todo. Se quiere que cada usuario inicie sesión y que su
**rol** (Administrador, Asesor o Director) decida qué ve y qué puede hacer.

## Objetivos

Permisos acordados:

| Pantalla | Administrador | Asesor | Director |
|---|---|---|---|
| Empleados | registrar y crear su usuario | — | solo ver |
| Clientes | ver todos | crear, editar y eliminar **los suyos** | ver todos |
| Solicitar crédito | — | sí; él queda como asesor | — |
| Ver créditos | todos | los suyos | todos |
| Liquidación | la de cualquiera | solo la propia | solo la propia |

- Al entrar, cada rol llega al inicio con los totales que le corresponden. La barra solo muestra las
  pantallas permitidas, el nombre del usuario, su rol y "Cerrar sesión".
- La sesión vence a los 30 minutos sin uso (ya configurado en `web.xml`).

## No objetivos

- Registro libre de usuarios, recuperación de contraseña por correo y "recordarme".
- Bloqueo por intentos fallidos o captcha. Es un proyecto de curso que corre en localhost.
- Cambiar la lógica de negocio del CLI (paquete `negocio`).

## Anti-objetivos

Si pasa algo de esto, el login no cumple aunque "funcione":

- Contraseñas guardadas tal cual en la base o escritas en el código.
- Restringir solo ocultando enlaces. Toda restricción se valida también en el servidor (GET y POST).
- Que un asesor pueda ver o modificar clientes o créditos de otro asesor cambiando un `id` en la URL.

## Enfoques considerados

- **A. Tabla `usuario` + `ServletLogin` + `FiltroAutenticacion` (elegido).** Sigue el patrón del
  proyecto (DAO, servlet, JSP y filtro) y funciona igual en Tomcat y en GlassFish. El administrador no
  necesita ser empleado.
- B. Columnas de usuario en `empleado`. Se descartó porque el administrador tendría que ser un empleado
  falso y aparecería en las liquidaciones.
- C. Seguridad del contenedor (`security-constraint` y realm). Se descartó porque la configuración es
  distinta en Tomcat y en GlassFish, obliga a cambiar el lanzador y no resuelve el "solo lo suyo".

## Diseño

**Base de datos.** Nueva tabla `usuario`:

| Columna | Definición |
|---|---|
| `id` | PK |
| `nombre_usuario` | VARCHAR(40), único |
| `clave_hash` | VARCHAR(200) |
| `rol` | ENUM('ADMIN','ASESOR','DIRECTOR') |
| `empleado_id` | FK única a `empleado`, ON DELETE CASCADE |

`empleado_id` va vacío solo para el administrador. Que el rol coincida con el cargo del empleado se
valida en el código.

Scripts:

- `creditos_bbb.sql` crea la tabla.
- `datos_prueba.sql` crea un administrador y un usuario por cada empleado de prueba. Las contraseñas de
  prueba se documentan solo en ese archivo.
- `migracion_02_usuarios.sql` hace lo mismo sobre bases ya existentes.

**Contraseñas.** Se usa PBKDF2WithHmacSHA256 del JDK, con sal aleatoria de 16 bytes y 120 000
iteraciones. Se guarda como `pbkdf2$iteraciones$sal$hash` (Base64) y se compara en tiempo constante.
Clase `servicios.ServContrasenas`.

**Capa de datos.** `UsuarioDaoJDBC`: `encontrarPorNombre`, `insertar` y `nombresPorEmpleado`.
Se usa para la acción "Asignar usuario", con la que el administrador da usuario a los empleados que
ya existían antes de la migración. Además se
agregan consultas filtradas por asesor:

- en `ClienteDaoJDBC`: `listarPorAsesor`;
- en `CreditoDaoJDBC`: `listarPorAsesor`.

**Web.**

- `ServletLogin`:
  - `/login`: GET muestra el formulario y POST valida.
  - `/logout`: solo POST.
  - Al validar: invalida la sesión anterior, crea una nueva y guarda un `UsuarioSesion` (id, nombre,
    rol, empleadoId y nombre completo).
  - Los datos incorrectos dan un mensaje genérico ("Usuario o contraseña incorrectos").
- `FiltroAutenticacion`, en `/*`: deja pasar `/login` y manda al login a quien no tenga sesión.
- `web.Acceso` (nueva): `requerirRol(...)` y comprobación de dueño. Si fallan, responde 403 con la
  página de error, que se amplía para el 403.
- Cambios por pantalla:
  - **Empleados:** el formulario del administrador agrega usuario y contraseña. Un mismo INSERT de
    empleado y usuario en una transacción.
  - **Clientes:** el asesor no escoge asesor (es él mismo). Editar y eliminar validan que el cliente
    sea suyo.
  - **Créditos:** el asesor solo ve sus clientes en el formulario y su asesor sale de la sesión. El
    detalle valida el dueño.
  - **Liquidación:** asesor y director quedan fijos en su propio id.
  - **Inicio:** los totales se filtran por rol.

**Pruebas.**

- Unitarias de `ServContrasenas`: genera y valida, rechaza una clave errada y la sal es distinta en
  cada hash.
- La prueba de integración se amplía con `UsuarioDaoJDBC`.
- Prueba manual en el navegador con los tres roles, incluido cambiar ids en la URL.

**Documentación.**

- README: usuarios de prueba (remitiendo al script) y migración.
- `arquitectura.html`.
- Diagrama de casos de uso: actor Administrador y "Iniciar sesión".
- Diagrama de clases: clases nuevas.

## A criterio de quien construya

Nombres exactos de las JSP, diseño visual de la pantalla de login (Bootstrap, en la línea de las
demás) y textos de los mensajes.
