package web;

import java.io.IOException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Utilidades comunes a los servlets: lectura y validacion de parametros y
 * mensajes que sobreviven a un redirect.
 */
final class Peticiones {

    private Peticiones() {
    }

    static String texto(HttpServletRequest request, String nombre, String etiqueta) {
        String valor = request.getParameter(nombre);
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException("El campo " + etiqueta + " es obligatorio");
        }
        return valor.trim();
    }

    static int entero(HttpServletRequest request, String nombre, String etiqueta) {
        try {
            return Integer.parseInt(texto(request, nombre, etiqueta));
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("El campo " + etiqueta + " debe ser un número entero");
        }
    }

    static long largo(HttpServletRequest request, String nombre, String etiqueta) {
        try {
            long valor = Long.parseLong(texto(request, nombre, etiqueta));
            if (valor <= 0) {
                throw new IllegalArgumentException("El campo " + etiqueta + " debe ser mayor que cero");
            }
            return valor;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("El campo " + etiqueta + " debe ser un número entero");
        }
    }

    static double decimal(HttpServletRequest request, String nombre, String etiqueta) {
        try {
            double valor = Double.parseDouble(texto(request, nombre, etiqueta));
            if (Double.isNaN(valor) || Double.isInfinite(valor) || valor < 0) {
                throw new IllegalArgumentException("El campo " + etiqueta + " no puede ser negativo");
            }
            return valor;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("El campo " + etiqueta + " debe ser un número");
        }
    }

    static void exito(HttpServletRequest request, String mensaje) {
        request.getSession().setAttribute("mensajeExito", mensaje);
    }

    static void error(HttpServletRequest request, String mensaje) {
        request.getSession().setAttribute("mensajeError", mensaje);
    }

    static void redirigir(HttpServletRequest request, HttpServletResponse response, String ruta) throws IOException {
        response.sendRedirect(request.getContextPath() + ruta);
    }
}
