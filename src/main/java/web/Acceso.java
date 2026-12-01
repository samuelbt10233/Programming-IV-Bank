package web;

import datos.Rol;
import java.io.IOException;
import negocio.Empleado;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * Consulta de la sesion y validacion de roles que usan los servlets.
 */
final class Acceso {

    static final String ATRIBUTO = "usuario";

    private Acceso() {
    }

    static UsuarioSesion usuario(HttpServletRequest request) {
        HttpSession sesion = request.getSession(false);
        return sesion == null ? null : (UsuarioSesion) sesion.getAttribute(ATRIBUTO);
    }

    static boolean tieneRol(HttpServletRequest request, Rol... roles) {
        UsuarioSesion usuario = usuario(request);
        if (usuario == null) {
            return false;
        }
        for (Rol rol : roles) {
            if (usuario.getRol() == rol) {
                return true;
            }
        }
        return false;
    }

    static boolean permitir(HttpServletRequest request, HttpServletResponse response, Rol... roles)
            throws IOException {
        if (tieneRol(request, roles)) {
            return true;
        }
        response.sendError(HttpServletResponse.SC_FORBIDDEN);
        return false;
    }

    static boolean esAsesor(HttpServletRequest request) {
        return tieneRol(request, Rol.ASESOR);
    }

    /** Indica si el asesor dado es el empleado de la sesion actual. */
    static boolean esPropio(HttpServletRequest request, Empleado asesor) {
        UsuarioSesion usuario = usuario(request);
        Integer empleadoId = usuario == null ? null : usuario.getEmpleadoId();
        return empleadoId != null && asesor != null && asesor.getId() == empleadoId;
    }
}
