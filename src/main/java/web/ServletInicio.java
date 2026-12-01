package web;

import datos.*;
import java.io.IOException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import negocio.Credito;

/**
 * Pagina de inicio con el resumen de cada paso del proceso.
 */
@WebServlet("/inicio")
public class ServletInicio extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        boolean asesor = Acceso.esAsesor(request);
        Integer empleadoId = Acceso.usuario(request).getEmpleadoId();
        CreditoDaoJDBC creditoDao = new CreditoDaoJDBC();
        ClienteDaoJDBC clienteDao = new ClienteDaoJDBC();
        List<Credito> creditos = asesor ? creditoDao.listarPorAsesor(empleadoId) : creditoDao.listar();
        long aprobados = creditos.stream().filter(Credito::esAprobado).count();
        if (!asesor) {
            request.setAttribute("totalEmpleados", new EmpleadoDaoJDBC().listar().size());
        }
        request.setAttribute("totalClientes", (asesor ? clienteDao.listarPorAsesor(empleadoId) : clienteDao.listar()).size());
        request.setAttribute("totalCreditos", creditos.size());
        request.setAttribute("creditosAprobados", aprobados);
        request.getRequestDispatcher("/WEB-INF/paginas/inicio.jsp").forward(request, response);
    }
}
