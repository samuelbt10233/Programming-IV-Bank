"""Genera docs/diagramas/modelo_entidad_relacion.svg a partir del esquema de sql/creditos_bbb.sql."""
import sys
from xml.sax.saxutils import escape

HDR, ROW = 38, 32
KEYW, NAMEW = 58, 160
FONT = "Helvetica, Arial, 'Liberation Sans', sans-serif"

TABLAS = {
    "empleado": (40, 60, 700, [
        ("PK", "id", "INT UNSIGNED NOT NULL AUTO_INCREMENT"),
        ("", "cargo", "ENUM('ASESOR','DIRECTOR') NOT NULL"),
        ("UK", "cedula", "BIGINT UNSIGNED NOT NULL"),
        ("", "nombre", "VARCHAR(80) NOT NULL"),
        ("", "apellido", "VARCHAR(80) NOT NULL"),
        ("", "salario", "DECIMAL(15,2) NOT NULL"),
        ("", "retencion", "DECIMAL(15,2) NOT NULL DEFAULT 0"),
    ]),
    "cliente": (880, 60, 680, [
        ("PK", "id", "INT UNSIGNED NOT NULL AUTO_INCREMENT"),
        ("UK", "cedula", "BIGINT UNSIGNED NOT NULL"),
        ("", "nombre", "VARCHAR(80) NOT NULL"),
        ("", "apellido", "VARCHAR(80) NOT NULL"),
        ("", "ingresos", "DECIMAL(15,2) NOT NULL"),
        ("", "egresos", "DECIMAL(15,2) NOT NULL"),
        ("", "antiguedad", "INT UNSIGNED NOT NULL DEFAULT 0"),
        ("", "vinculacion", "ENUM('EMPLEADO','INDEPENDIENTE','PENSIONADO')"),
        ("FK", "asesor_id", "INT UNSIGNED NULL"),
    ]),
    "credito": (880, 460, 680, [
        ("PK", "id", "INT UNSIGNED NOT NULL AUTO_INCREMENT"),
        ("", "fecha", "DATETIME NOT NULL"),
        ("FK", "cliente_id", "INT UNSIGNED NOT NULL"),
        ("FK", "asesor_id", "INT UNSIGNED NOT NULL"),
        ("FK", "director_id", "INT UNSIGNED NOT NULL"),
        ("", "tipo", "ENUM('VEHICULO','VIVIENDA','LIBREINVERSION')"),
        ("", "monto", "DECIMAL(15,2) NOT NULL"),
        ("", "plazo", "INT UNSIGNED NOT NULL"),
        ("", "tasa", "DECIMAL(8,6) NOT NULL"),
        ("", "cuota", "DECIMAL(15,2) NOT NULL"),
        ("", "aprobado", "TINYINT(1) NOT NULL"),
        ("", "ingresos_cliente", "DECIMAL(15,2) NOT NULL"),
        ("", "egresos_cliente", "DECIMAL(15,2) NOT NULL"),
    ]),
    "usuario": (40, 460, 585, [
        ("PK", "id", "INT UNSIGNED NOT NULL AUTO_INCREMENT"),
        ("UK", "nombre_usuario", "VARCHAR(40) NOT NULL"),
        ("", "clave_hash", "VARCHAR(200) NOT NULL"),
        ("", "rol", "ENUM('ADMIN','ASESOR','DIRECTOR')"),
        ("FK, UK", "empleado_id", "INT UNSIGNED NULL"),
    ]),
}

NUEVAS = {("credito", "ingresos_cliente"), ("credito", "egresos_cliente")}

out = []
add = out.append


def fila_y(tabla, col):
    x, y, w, cols = TABLAS[tabla]
    i = [c[1] for c in cols].index(col)
    return y + HDR + ROW * i + ROW / 2


def borde(tabla):
    x, y, w, cols = TABLAS[tabla]
    return x, y, x + w, y + HDR + ROW * len(cols)


def tabla(nombre):
    x, y, w, cols = TABLAS[nombre]
    h = HDR + ROW * len(cols)
    nueva = nombre == "usuario"
    head = "#dae8fc" if nueva else "#f5f5f5"
    stroke = "#6c8ebf" if nueva else "#333"
    add(f'<rect x="{x}" y="{y}" width="{w}" height="{h}" rx="6" fill="#fff" stroke="{stroke}" stroke-width="1.6"/>')
    add(f'<path d="M{x},{y + HDR} V{y + 6} Q{x},{y} {x + 6},{y} H{x + w - 6} Q{x + w},{y} {x + w},{y + 6} V{y + HDR} Z" fill="{head}" stroke="{stroke}" stroke-width="1.6"/>')
    add(f'<text x="{x + w / 2}" y="{y + 25}" font-size="17" font-weight="bold" text-anchor="middle">{nombre}</text>')
    add(f'<line x1="{x + KEYW}" y1="{y + HDR}" x2="{x + KEYW}" y2="{y + h}" stroke="#999" stroke-width="1"/>')
    add(f'<line x1="{x + KEYW + NAMEW}" y1="{y + HDR}" x2="{x + KEYW + NAMEW}" y2="{y + h}" stroke="#999" stroke-width="1"/>')
    for i, (k, n, t) in enumerate(cols):
        cy = y + HDR + ROW * i
        if (nombre, n) in NUEVAS:
            add(f'<rect x="{x + 1}" y="{cy}" width="{w - 2}" height="{ROW}" fill="#d5e8d4"/>')
        if i:
            add(f'<line x1="{x}" y1="{cy}" x2="{x + w}" y2="{cy}" stroke="#e0e0e0" stroke-width="1"/>')
        peso = ' font-weight="bold"' if k.startswith("PK") else ""
        add(f'<text x="{x + KEYW / 2}" y="{cy + 21}" font-size="13" text-anchor="middle" fill="#555">{k}</text>')
        add(f'<text x="{x + KEYW + 10}" y="{cy + 21}" font-size="15"{peso}>{escape(n)}</text>')
        add(f'<text x="{x + KEYW + NAMEW + 10}" y="{cy + 21}" font-size="15" fill="#333">{escape(t)}</text>')
    add(f'<rect x="{x}" y="{y}" width="{w}" height="{h}" rx="6" fill="none" stroke="{stroke}" stroke-width="1.6"/>')


def marca(px, py, dx, dy, tipo):
    """Notación pata de gallo en el extremo (px, py); (dx, dy) apunta hacia afuera de la tabla."""
    nx, ny = -dy, dx

    def barra(d):
        cx, cy = px + dx * d, py + dy * d
        add(f'<line x1="{cx + nx * 9}" y1="{cy + ny * 9}" x2="{cx - nx * 9}" y2="{cy - ny * 9}" stroke="#222" stroke-width="1.8"/>')

    def circulo(d):
        add(f'<circle cx="{px + dx * d}" cy="{py + dy * d}" r="7" fill="#fff" stroke="#222" stroke-width="1.8"/>')

    if tipo == "uno":
        barra(9); barra(15)
    elif tipo == "cero_uno":
        barra(9); circulo(24)
    elif tipo == "cero_muchos":
        tx, ty = px + dx * 16, py + dy * 16
        for s in (-1, 0, 1):
            add(f'<line x1="{tx}" y1="{ty}" x2="{px + nx * 10 * s}" y2="{py + ny * 10 * s}" stroke="#222" stroke-width="1.8"/>')
        circulo(25)


def linea(puntos):
    d = " ".join(f"{'M' if i == 0 else 'L'}{x},{y}" for i, (x, y) in enumerate(puntos))
    add(f'<path d="{d}" fill="none" stroke="#222" stroke-width="1.8"/>')


def etiqueta(x, y, texto, anchor="middle"):
    add(f'<text x="{x}" y="{y}" font-size="14" font-style="italic" text-anchor="{anchor}" fill="#333" '
        f'paint-order="stroke" stroke="#fff" stroke-width="5">{escape(texto)}</text>')


W, H = 1690, 980
add(f'<svg xmlns="http://www.w3.org/2000/svg" width="{W}" height="{H}" viewBox="0 0 {W} {H}" font-family="{FONT}">')
add(f'<rect width="100%" height="100%" fill="#fff"/>')
add('<text x="40" y="36" font-size="20" font-weight="bold">Modelo entidad-relación · creditos_bbb</text>')

# Relaciones (se dibujan antes que las tablas)
ex0, ey0, ex1, ey1 = borde("empleado")
cx0, cy0, cx1, cy1 = borde("cliente")
rx0, ry0, rx1, ry1 = borde("credito")
ux0, uy0, ux1, uy1 = borde("usuario")

# empleado (0..1) atiende a cliente (0..N) por cliente.asesor_id (NULL permitido)
y_emp = fila_y("empleado", "id")
y_cli = fila_y("cliente", "asesor_id")
linea([(ex1, y_emp), (810, y_emp), (810, y_cli), (cx0, y_cli)])
marca(ex1, y_emp, 1, 0, "cero_uno")
marca(cx0, y_cli, -1, 0, "cero_muchos")
etiqueta(822, (y_emp + y_cli) / 2, "atiende", "start")

# cliente (1) solicita credito (0..N) por credito.cliente_id
y_c = fila_y("cliente", "id")
y_r = fila_y("credito", "cliente_id")
linea([(cx1, y_c), (1600, y_c), (1600, y_r), (rx1, y_r)])
marca(cx1, y_c, 1, 0, "uno")
marca(rx1, y_r, 1, 0, "cero_muchos")
etiqueta(1610, (y_c + y_r) / 2 + 60, "solicita", "start")

# empleado (1) como asesor y como director de credito (0..N)
for xv, col, rol in ((650, "asesor_id", "asesor"), (700, "director_id", "director")):
    yr = fila_y("credito", col)
    linea([(xv, ey1), (xv, yr), (rx0, yr)])
    marca(xv, ey1, 0, 1, "uno")
    marca(rx0, yr, -1, 0, "cero_muchos")
    etiqueta(790, yr - 8, rol)

# empleado (0..1) ↔ usuario (0..1) por usuario.empleado_id UNIQUE NULL (admin sin empleado)
linea([(200, ey1), (200, uy0)])
marca(200, ey1, 0, 1, "cero_uno")
marca(200, uy0, 0, -1, "cero_uno")
etiqueta(212, (ey1 + uy0) / 2 + 5, "inicia sesión como", "start")

for t in ("empleado", "cliente", "credito", "usuario"):
    tabla(t)

# Leyenda
lx, ly = 40, uy1 + 50
add(f'<rect x="{lx}" y="{ly - 18}" width="22" height="16" fill="#dae8fc" stroke="#6c8ebf"/>')
add(f'<text x="{lx + 30}" y="{ly - 5}" font-size="14">tabla nueva (login por rol)</text>')
add(f'<rect x="{lx + 250}" y="{ly - 18}" width="22" height="16" fill="#d5e8d4"/>')
add(f'<text x="{lx + 280}" y="{ly - 5}" font-size="14">columnas nuevas (datos del cliente al solicitar)</text>')
add(f'<text x="{lx}" y="{ly + 24}" font-size="14" fill="#333">PK clave primaria · FK clave foránea · UK única.  '
    f'Notación pata de gallo: ‖ uno, ○| cero o uno, ○&lt; cero o muchos.</text>')
add(f'<text x="{lx}" y="{ly + 48}" font-size="14" fill="#333">El administrador es el único usuario sin empleado (empleado_id NULL).</text>')

add("</svg>")
open(sys.argv[1], "w", encoding="utf-8").write("\n".join(out))
