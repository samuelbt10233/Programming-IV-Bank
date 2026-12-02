package web;

import datos.Rol;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

/**
 * Guia de uso de cada seccion. Solo la ve el administrador.
 */
@WebServlet("/instructivo")
public class ServletInstructivo extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!Acceso.permitir(request, response, Rol.ADMIN)) {
            return;
        }
        request.getRequestDispatcher("/WEB-INF/paginas/instructivo.jsp").forward(request, response);
    }
}
