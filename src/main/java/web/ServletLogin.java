package web;

import datos.Usuario;
import datos.UsuarioDaoJDBC;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import servicios.ServContrasenas;

/**
 * Inicio y cierre de sesion.
 */
@WebServlet(urlPatterns = {"/login", "/logout"})
public class ServletLogin extends HttpServlet {

    private static final String PAGINA_LOGIN = "/WEB-INF/paginas/login.jsp";
    private static final String MENSAJE_INVALIDO = "Usuario o contraseña incorrectos";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if ("/logout".equals(request.getServletPath())) {
            Peticiones.redirigir(request, response, Acceso.usuario(request) != null ? "/inicio" : "/login");
            return;
        }
        if (Acceso.usuario(request) != null) {
            Peticiones.redirigir(request, response, "/inicio");
            return;
        }
        request.getRequestDispatcher(PAGINA_LOGIN).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if ("/logout".equals(request.getServletPath())) {
            HttpSession sesion = request.getSession(false);
            if (sesion != null) {
                sesion.invalidate();
            }
            Peticiones.redirigir(request, response, "/login");
            return;
        }
        String nombre = request.getParameter("usuario");
        String clave = request.getParameter("clave");
        Usuario usuario = null;
        if (nombre != null && !nombre.trim().isEmpty() && clave != null) {
            usuario = new UsuarioDaoJDBC().encontrarPorNombre(nombre.trim());
        }
        if (usuario == null || !new ServContrasenas().verificar(clave, usuario.getClaveHash())) {
            request.setAttribute("errorLogin", MENSAJE_INVALIDO);
            request.setAttribute("usuarioEscrito", nombre);
            request.getRequestDispatcher(PAGINA_LOGIN).forward(request, response);
            return;
        }
        // Sesion nueva para evitar la fijacion de sesion y no heredar datos de otro usuario.
        HttpSession anterior = request.getSession(false);
        if (anterior != null) {
            anterior.invalidate();
        }
        request.getSession(true).setAttribute(Acceso.ATRIBUTO, new UsuarioSesion(usuario));
        Peticiones.redirigir(request, response, "/inicio");
    }
}
