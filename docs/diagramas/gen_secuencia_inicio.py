"""Genera secuencia_inicio.svg: CU13 Ver inicio del día (GET /inicio).

Uso: python3 docs/diagramas/gen_secuencia_inicio.py docs/diagramas/secuencia_inicio.svg
Mismo estilo que los demás diagramas de secuencia (colores por paquete, flechas llenas y retornos punteados).
"""
import sys
from xml.sax.saxutils import escape

ANCHO = 1640
X0, PASO = 70, 164
AZUL, VERDE, GRIS, ROJO = ("#dae8fc", "#6c8ebf"), ("#d5e8d4", "#82b366"), ("#f5f5f5", "#666666"), ("#f8cecc", "#b85450")
PARTES = [
    ("Usuario", None),
    (":ServletInicio", ROJO),
    (":Acceso", ROJO),
    (":EmpleadoDaoJDBC", VERDE),
    (":ClienteDaoJDBC", VERDE),
    (":CreditoDaoJDBC", VERDE),
    (":UsuarioDaoJDBC", VERDE),
    (":ServResumen", AZUL),
    (":ServLiquidacionSalario", AZUL),
    (":inicio.jsp", GRIS),
]
X = {nombre: X0 + i * PASO for i, (nombre, _) in enumerate(PARTES)}

fondo, frente = [], []


def texto(x, y, t, size=12.5, anchor="start", bold=False, color="#000", capa=None):
    (capa if capa is not None else frente).append(
        f'<text x="{x:.1f}" y="{y:.1f}" font-size="{size}" text-anchor="{anchor}" '
        f'font-weight="{"bold" if bold else "normal"}" font-style="normal" fill="{color}">{escape(t)}</text>')


def etiqueta(x, y, t, anchor="middle"):
    ancho = len(t) * 6.9 + 8
    izq = x - ancho / 2 if anchor == "middle" else x - 3
    frente.append(f'<rect x="{izq:.1f}" y="{y - 12.5:.1f}" width="{ancho:.1f}" height="17.5" fill="#ffffff"/>')
    texto(x, y, t, anchor=anchor)


y = 150


def llamada(de, a, t, alto=34):
    """Mensaje síncrono de 'de' a 'a'."""
    global y
    x1, x2 = X[de], X[a]
    d = 6 if x2 > x1 else -6
    frente.append(f'<path d="M{x1 + d:.1f},{y:.1f} L{x2 - d:.1f},{y:.1f}" fill="none" stroke="#333" '
                  f'stroke-width="1.2" marker-end="url(#llena)"/>')
    etiqueta((x1 + x2) / 2, y - 6, t)
    if a not in ("Usuario", ":ServletInicio"):
        fondo.append(f'<rect x="{x2 - 6:.1f}" y="{y:.1f}" width="12" height="{alto - 12}" fill="#ffffff" '
                     f'stroke="#333" stroke-width="1.2"/>')
    y += alto


def retorno(de, a, t, alto=34):
    global y
    y -= 12
    x1, x2 = X[de], X[a]
    d = 6 if x2 > x1 else -6
    frente.append(f'<path d="M{x1 + d:.1f},{y:.1f} L{x2 - d:.1f},{y:.1f}" fill="none" stroke="#333" '
                  f'stroke-width="1.2" stroke-dasharray="6 4" marker-end="url(#abierta)"/>')
    etiqueta((x1 + x2) / 2, y - 6, t)
    y += alto


def propia(quien, t, alto=40):
    """Mensaje a sí mismo."""
    global y
    x = X[quien] + 6
    frente.append(f'<path d="M{x:.1f},{y:.1f} H{x + 36:.1f} V{y + 20:.1f} H{x + 8:.1f}" fill="none" '
                  f'stroke="#333" stroke-width="1.2" marker-end="url(#llena)"/>')
    etiqueta(x + 42, y + 14, t, anchor="start")
    y += alto


marcos = []


def abrir(tipo, guarda, x1, x2):
    global y
    marcos.append([tipo, x1, x2, y, [(y, guarda)]])
    y += 46


def separar(guarda):
    global y
    marcos[-1][4].append((y, guarda))
    y += 42


def cerrar():
    global y
    tipo, x1, x2, y0, guardas = marcos.pop()
    y += 2
    fondo.append(f'<rect x="{x1}" y="{y0}" width="{x2 - x1}" height="{y - y0}" fill="none" stroke="#444" stroke-width="1.2"/>')
    tab = len(tipo) * 9 + 26
    frente.append(f'<path d="M{x1},{y0} H{x1 + tab} V{y0 + 16} L{x1 + tab - 10},{y0 + 26} H{x1} Z" fill="#ffffff" stroke="#444"/>')
    texto(x1 + 10, y0 + 18, tipo, 14, bold=True)
    for i, (yg, g) in enumerate(guardas):
        if i:
            frente.append(f'<path d="M{x1},{yg} L{x2},{yg}" fill="none" stroke="#444" stroke-width="1.2" stroke-dasharray="6 4"/>')
        xg = x1 + (tab + 8 if i == 0 else 10)
        frente.append(f'<rect x="{xg - 3}" y="{yg + 5}" width="{len(g) * 7.2 + 6:.1f}" height="18" fill="#ffffff"/>')
        texto(xg, yg + 18, g, 13)
    y += 18


def nota(x, t_lineas):
    global y
    alto = 16 * len(t_lineas) + 14
    ancho = max(len(t) for t in t_lineas) * 6.6 + 26
    frente.append(f'<path d="M{x},{y} H{x + ancho - 12} L{x + ancho},{y + 12} V{y + alto} H{x} Z" fill="#f5f5f5" stroke="#666666"/>')
    for i, t in enumerate(t_lineas):
        texto(x + 10, y + 20 + 16 * i, t, 12)
    y += alto + 22


# ---- Flujo (ServletInicio.doGet) ----
S, A, E, C, K, U, R, L, J = (":ServletInicio", ":Acceso", ":EmpleadoDaoJDBC", ":ClienteDaoJDBC", ":CreditoDaoJDBC",
                             ":UsuarioDaoJDBC", ":ServResumen", ":ServLiquidacionSalario", ":inicio.jsp")
llamada("Usuario", S, "GET /inicio (tras iniciar sesión)")
llamada(S, A, "usuario(request)")
retorno(A, S, "u: UsuarioSesion")

abrir("alt", "[u.rol == ADMIN]", 150, 1580)
llamada(S, E, "listar()")
retorno(E, S, "empleados")
llamada(S, K, "listar()")
retorno(K, S, "creditos")
llamada(S, U, "nombresPorEmpleado()")
retorno(U, S, "usuarios")
llamada(S, C, "listar().size()")
retorno(C, S, "totalClientes")
abrir("loop", "[cada empleado]", 250, 1540)
llamada(S, L, "liquidar(e, creditos).getSalarioTotal()")
retorno(L, S, "salario (suma en totalNomina)")
cerrar()
propia(S, "creditosAprobados = creditos con esAprobado()")
propia(S, "sinUsuario = empleados sin entrada en usuarios")

separar("[u.rol == ASESOR o DIRECTOR]")
llamada(S, E, "encontrar(u.empleadoId)")
retorno(E, S, "empleado")
abrir("opt", "[empleado == null]", 160, 700)
propia(S, "session.invalidate()")
retorno(S, "Usuario", "302 → /login")
cerrar()
abrir("alt", "[ASESOR]", 250, 1540)
llamada(S, K, "listarPorAsesor(empleadoId)")
retorno(K, S, "creditos")
llamada(S, C, "listarPorAsesor(empleadoId).size()")
retorno(C, S, "misClientes")
separar("[DIRECTOR]")
llamada(S, K, "listar()")
retorno(K, S, "todos")
llamada(S, R, "participados(empleado, todos)")
retorno(R, S, "creditos donde participaEn(c)")
cerrar()
propia(S, "aprobados, rechazados = conteo con esAprobado()")
llamada(S, L, "liquidar(empleado, creditos).getTotalComisiones()")
retorno(L, S, "misComisiones")
llamada(S, R, "recientes(creditos, 5)")
retorno(R, S, "recientes (fecha desc, luego id desc)")
cerrar()

propia(S, "hoy = LocalDate.now(America/Bogota) → «Martes 1 de diciembre de 2026»")
llamada(S, J, "forward(atributos del rol, hoy)", 40)
nota(X[J] - 330, ["Título: «Hola, ${usuario.saludo}»",
                  "UsuarioSesion.getSaludo(): «asesor Ruiz»,",
                  "«director Paz» o «administrador»"])
retorno(J, "Usuario", "HTML: saludo, fecha, tarjetas y créditos recientes (o empleados sin usuario)")
FIN_SERVLET = y - 22
y += 10
nota(30, ["Cada rol ve solo lo suyo: el asesor sus créditos, el director los créditos en que participa y el administrador",
          "los totales. Los permisos de cada pantalla se validan con Acceso.permitir(...); /instructivo solo admite ADMIN."])

ALTO = int(y + 20)
cabecera = []
for nombre, colores in PARTES:
    x = X[nombre]
    if colores is None:
        cabecera += [f'<circle cx="{x}" cy="50" r="11" fill="#fff" stroke="#000" stroke-width="1.3"/>',
                     f'<path d="M{x}.0,61.0 L{x}.0,88.0" fill="none" stroke="#000" stroke-width="1.2"/>',
                     f'<path d="M{x - 20}.0,70.0 L{x + 20}.0,70.0" fill="none" stroke="#000" stroke-width="1.2"/>',
                     f'<path d="M{x - 18}.0,108.0 L{x}.0,88.0 L{x + 18}.0,108.0" fill="none" stroke="#000" stroke-width="1.2"/>']
        texto(x, 126, nombre, 13.5, "middle", True, capa=cabecera)
        cabecera.append(f'<path d="M{x}.0,132.0 L{x}.0,{ALTO - 30}.0" fill="none" stroke="#333" stroke-width="1" stroke-dasharray="6 4"/>')
    else:
        ancho = len(nombre) * 7.6 + 18
        cabecera.append(f'<rect x="{x - ancho / 2:.1f}" y="60.0" width="{ancho:.1f}" height="44.0" fill="{colores[0]}" '
                        f'stroke="{colores[1]}" stroke-width="1.2"/>')
        texto(x, 87, nombre, 13.5, "middle", capa=cabecera)
        cabecera.append(f'<path d="M{x}.0,104.0 L{x}.0,{ALTO - 30}.0" fill="none" stroke="{colores[1]}" stroke-width="1" stroke-dasharray="6 4"/>')
# barra de activación del servlet durante toda la petición
fondo.insert(0, f'<rect x="{X[S] - 6}" y="150" width="12" height="{FIN_SERVLET - 150}" fill="#ffffff" stroke="#333" stroke-width="1.2"/>')

titulo = []
texto(20, 32, "Secuencia · CU13 Ver inicio del día (GET /inicio)", 16, bold=True, capa=titulo)

with open(sys.argv[1], "w", encoding="utf-8") as f:
    f.write(f'<svg xmlns="http://www.w3.org/2000/svg" width="{ANCHO}" height="{ALTO}" viewBox="0 0 {ANCHO} {ALTO}" '
            f'font-family="Helvetica, Arial, \'Liberation Sans\', sans-serif">\n<defs>\n'
            '  <marker id="abierta" viewBox="0 0 12 12" refX="11" refY="6" markerWidth="12" markerHeight="12" '
            'orient="auto-start-reverse" markerUnits="userSpaceOnUse">\n'
            '    <path d="M1,1 L11,6 L1,11" fill="none" stroke="#333" stroke-width="1.3"/></marker>\n'
            '  <marker id="llena" viewBox="0 0 12 12" refX="11" refY="6" markerWidth="11" markerHeight="11" '
            'orient="auto-start-reverse" markerUnits="userSpaceOnUse">\n'
            '    <path d="M0,1 L11,6 L0,11 z" fill="#333"/></marker>\n</defs>\n'
            '<rect width="100%" height="100%" fill="#ffffff"/>\n'
            f'<rect x="4.0" y="4.0" width="{ANCHO - 8}.0" height="{ALTO - 8}.0" fill="#ffffff" stroke="#333" stroke-width="1.2"/>\n')
    f.write("\n".join(titulo + cabecera + fondo + frente))
    f.write("\n</svg>\n")
