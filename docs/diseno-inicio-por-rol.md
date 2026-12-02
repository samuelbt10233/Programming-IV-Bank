# Diseño: inicio por rol e instructivo del administrador

Fecha: 2026-12-01 · Estado: propuesto

## Por qué

En la presentación, cada usuario que entra debe ver la aplicación como en su trabajo diario, no
como una explicación del proyecto. Hoy el inicio es igual para todos ("Paso 1…4", la regla del 35 %
y la tabla de tipos), y Créditos y Liquidación abren con párrafos didácticos. La explicación no se
pierde: pasa a una página **Instructivo** que solo ve el administrador.

## Objetivos

- Un inicio propio para cada rol, con sus datos y sus acciones frecuentes.
- Quitar los textos didácticos de las pantallas de trabajo.
- Página `/instructivo`, solo para el ADMIN, con una sección por pantalla.

## No objetivos

- Cambiar reglas de negocio, cálculos, permisos, DAO o el esquema de la base.
- Rediseñar el estilo visual (se sigue con Bootstrap 4 y el cabecero actual).

## Anti-objetivos

- Que un asesor o director pueda abrir `/instructivo` (debe responder 403, como el resto).
- Que algún rol vea datos que hoy no puede ver (p. ej., un asesor viendo créditos ajenos o el salario
  de otro empleado).
- Perder información de ayuda que hoy es necesaria para operar, como el aviso de que faltan clientes o
  director para solicitar un crédito.

## Enfoques

- A. Solo limpiar el inicio y los textos. Se descartó porque el inicio quedaría genérico.
- **B. Un inicio por rol más el Instructivo (elegido por el usuario).**

## Diseño

**Inicio (`ServletInicio` + `inicio.jsp`, un bloque por rol):**

- **Asesor:** saludo con su nombre.
  - Botones "Nuevo crédito" y "Nuevo cliente".
  - Tarjetas: mis clientes, mis créditos (aprobados de total) y mis comisiones acumuladas.
  - Tabla con sus 5 créditos más recientes: fecha, cliente, tipo, monto y estado, con enlace al detalle.
- **Director:**
  - Tarjetas: créditos en los que es director (aprobados y rechazados) y su comisión acumulada.
  - Tabla con los 5 créditos más recientes en los que es director.
  - Acceso a Créditos y a Liquidación.
- **Administrador:**
  - Tarjetas: empleados, clientes, créditos y nómina total (salarios más comisiones).
  - Lista de empleados sin usuario, con enlace a Empleados.
  - Tarjeta destacada "Instructivo".

Las comisiones salen de `ServLiquidacionSalario.liquidar(empleado, creditos)`, igual que en
Liquidación. Los créditos del director se toman de `listar()`, filtrados por su `director.id`.

**Pantallas de trabajo:**

- Se quita el párrafo explicativo de `liquidacion.jsp`.
- Se mantienen el aviso operativo de `creditos.jsp` (faltan clientes o director) y los mensajes de
  resultado del detalle (aprobado, rechazado y plazo adecuado), porque son parte del trabajo.

**Instructivo (`ServletInstructivo` en `/instructivo`, `instructivo.jsp`, solo ADMIN):**

- Enlace "Instructivo" en el menú, visible solo para el admin.
- Índice al principio y una sección por pantalla: Inicio, Empleados, Clientes, Créditos (solicitud y
  detalle) y Liquidación. Cada sección dice qué hace la pantalla, quién la usa y cómo, y las reglas que
  aplica.
- Al final, la tabla de permisos por rol (la del README) y las reglas generales:
  - regla del 35 %;
  - tabla de tipos de crédito;
  - fórmula de la cuota;
  - comisiones.

**Pruebas:** 403 en `/instructivo` para asesor y director, y 200 para el admin. Ver cada inicio con
los datos de prueba. La suite actual (15 unitarias) debe seguir en verde.

**Despliegue:** commit y push a `main`; Railway vuelve a desplegar solo. Luego se verifica en
`bank.sbarragan.dev` con los tres roles.

## A criterio de quien construya

Textos exactos del instructivo, iconos y distribución de tarjetas, siempre que respete el estilo actual.
