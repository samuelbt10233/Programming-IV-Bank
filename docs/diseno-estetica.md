# Diseño: nueva estética y saludo con rol

Fecha: 2026-12-01 · Estado: propuesto

## Por qué

En la presentación, la app debe verse minimalista, moderna y formal, en lugar de una plantilla
genérica de Bootstrap. La referencia son las plantillas de Microsoft Teams en Figma: una experiencia
simple, fácil de usar y agradable a la vista. Además, el saludo debe decir el rol.

## Objetivos

- Saludo "Hola, *rol* *apellido*" (p. ej., "Hola, director Paz"). El administrador ve "Hola, administrador".
- Estructura con riel lateral de íconos y una barra superior delgada con el nombre, el rol y "Cerrar sesión".
- Estilo A (claro índigo):
  - fondo `#f5f6f8`, riel `#ebedf2` y superficies blancas;
  - acento índigo `#4650b8`, con el ítem activo del riel blanco y una barra índigo a la izquierda;
  - sombras suaves en lugar de bordes.
- Tipografía **IBM Plex Sans** (Google Fonts) en toda la app. Números tabulares en cifras y tablas.
- Redondeo bajo: 6 px en tarjetas y tablas, 4 px en botones y campos, 3 px en etiquetas de estado.
- Login rediseñado: tarjeta centrada sobre fondo gris claro, con el logo, el título y los campos.
- Estados como etiquetas suaves: verde "Aprobado" y rojo "No aprobado".

## No objetivos

- Cambiar las reglas, los datos, los permisos o los servlets (salvo el saludo).
- Cambiar de framework: se queda Bootstrap 4.3.1 y se agrega una hoja propia.
- Modo oscuro.

## Anti-objetivos

- Que una pantalla actual deje de funcionar o pierda información: formularios, tablas, mensajes de
  éxito y error, o el detalle con la amortización.
- Que en el celular el menú quede inutilizable o la página tenga scroll horizontal.
- Copiar la marca de Teams (logo, nombre, colores exactos): solo se toma la estructura y la sensación.

## Enfoques

- A. Retocar colores y tipografía sobre la barra superior. Se descartó porque la estructura seguiría
  siendo la de una plantilla.
- **B. Estructura tipo Teams con riel lateral (elegido).**
- C. Cambiar a Bootstrap 5 o Tailwind. Se descartó por el riesgo de romper vistas y porque no aporta
  más que B.

## Diseño

- **`webapp/css/app.css` (nuevo):** variables de color, tipografía, riel, barra superior, tarjetas,
  tablas, botones, etiquetas, formularios y login. Se carga después de Bootstrap y sobreescribe sus
  clases (`.card`, `.table`, `.btn-primary`, `.badge` y `.form-control`) para que las páginas cambien
  sin reescribirlas.
- **`comunes/cabecero.jsp`:**
  - Abre el layout: riel con ícono y texto por sección, según el rol; Instructivo solo para el admin.
  - Barra superior con el nombre del usuario, la etiqueta del rol y "Cerrar sesión".
  - Abre el `<main>` del contenido.
  - Sin sesión (login), muestra solo el contenido centrado.
- **`comunes/piePagina.jsp`:** cierra el layout. El pie azul actual se reemplaza por una línea discreta.
- **Celular (menos de 768 px):** el riel pasa a ser una barra inferior fija con los mismos íconos.
- **Saludo:**
  - `UsuarioSesion` expone `getApellido()`, que se agrega a `Usuario` y a la consulta de
    `UsuarioDaoJDBC`, igual que `nombreCompleto`.
  - `inicio.jsp` muestra "Hola, asesor Ruiz" o "Hola, director Paz".
  - Sin apellido, se usa el nombre de usuario.
- **Páginas:** se ajustan clases donde haga falta (por ejemplo, de `bg-info` a encabezados neutros
  en las tarjetas de formularios) para mantener la coherencia. La lógica JSP no cambia.
- **Pruebas:** las 19 unitarias siguen en verde; se agrega una para el apellido si toca la capa de
  datos. Se revisan en el navegador local las 8 pantallas, con los tres roles, en escritorio y en
  celular. Al final, push y verificación en `bank.sbarragan.dev`.

## A criterio de quien construya

Íconos exactos (Font Awesome, ya cargado), espaciados finos y textos menores.
