package web;

import datos.CreditoDaoJDBC;
import datos.EmpleadoDaoJDBC;
import datos.Rol;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import negocio.Credito;
import negocio.Empleado;
import servicios.ServLiquidacionSalario;

/**
 * Liquidacion de salarios: salario normal mas comisiones por creditos aprobados.
 */
@WebServlet("/liquidacion")
public class ServletLiquidacion extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        EmpleadoDaoJDBC empleadoDao = new EmpleadoDaoJDBC();
        List<Credito> aprobados = new CreditoDaoJDBC().listarAprobados();
        ServLiquidacionSalario servicio = new ServLiquidacionSalario();
        List<ServLiquidacionSalario.Liquidacion> liquidaciones = new ArrayList<>();
        double totalNomina = 0;
        double totalComisiones = 0;
        List<Empleado> empleados = new ArrayList<>();
        if (Acceso.tieneRol(request, Rol.ADMIN)) {
            empleados = empleadoDao.listar();
        } else {
            Integer empleadoId = Acceso.usuario(request).getEmpleadoId();
            Empleado propio = empleadoId == null ? null : empleadoDao.encontrar(empleadoId);
            if (propio != null) {
                empleados.add(propio);
            }
        }
        for (Empleado empleado : empleados) {
            ServLiquidacionSalario.Liquidacion liquidacion = servicio.liquidar(empleado, aprobados);
            liquidaciones.add(liquidacion);
            totalNomina += liquidacion.getSalarioTotal();
            totalComisiones += liquidacion.getTotalComisiones();
        }
        request.setAttribute("liquidaciones", liquidaciones);
        request.setAttribute("totalNomina", totalNomina);
        request.setAttribute("totalComisiones", totalComisiones);
        request.getRequestDispatcher("/WEB-INF/paginas/liquidacion.jsp").forward(request, response);
    }
}
