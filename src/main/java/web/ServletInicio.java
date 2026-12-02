package web;

import datos.*;
import java.io.IOException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import negocio.Credito;
import negocio.Empleado;
import servicios.ServLiquidacionSalario;
import servicios.ServResumen;

/**
 * Pagina de inicio con el trabajo diario de cada rol.
 */
@WebServlet("/inicio")
public class ServletInicio extends HttpServlet {

    private static final int RECIENTES = 5;
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("EEEE d 'de' MMMM 'de' yyyy", new Locale("es", "CO"));
    private static final ZoneId ZONA = ZoneId.of("America/Bogota");

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        UsuarioSesion usuario = Acceso.usuario(request);
        CreditoDaoJDBC creditoDao = new CreditoDaoJDBC();
        ServResumen resumen = new ServResumen();
        ServLiquidacionSalario liquidacion = new ServLiquidacionSalario();

        if (usuario.getRol() == Rol.ADMIN) {
            List<Empleado> empleados = new EmpleadoDaoJDBC().listar();
            List<Credito> creditos = creditoDao.listar();
            Map<Integer, String> usuarios = new UsuarioDaoJDBC().nombresPorEmpleado();
            request.setAttribute("totalEmpleados", empleados.size());
            request.setAttribute("totalClientes", new ClienteDaoJDBC().listar().size());
            request.setAttribute("totalCreditos", creditos.size());
            request.setAttribute("creditosAprobados", creditos.stream().filter(Credito::esAprobado).count());
            request.setAttribute("totalNomina", empleados.stream()
                    .mapToDouble(e -> liquidacion.liquidar(e, creditos).getSalarioTotal()).sum());
            request.setAttribute("sinUsuario", empleados.stream()
                    .filter(e -> !usuarios.containsKey(e.getId())).collect(Collectors.toList()));
        } else {
            Empleado empleado = usuario.getEmpleadoId() == null ? null : new EmpleadoDaoJDBC().encontrar(usuario.getEmpleadoId());
            if (empleado == null) {
                // El usuario ya no tiene empleado (p. ej., se borro en la base): se cierra la sesion
                request.getSession().invalidate();
                Peticiones.redirigir(request, response, "/login");
                return;
            }
            int empleadoId = empleado.getId();
            List<Credito> creditos = usuario.getRol() == Rol.ASESOR
                    ? creditoDao.listarPorAsesor(empleadoId)
                    : resumen.participados(empleado, creditoDao.listar());
            long aprobados = creditos.stream().filter(Credito::esAprobado).count();
            if (usuario.getRol() == Rol.ASESOR) {
                request.setAttribute("misClientes", new ClienteDaoJDBC().listarPorAsesor(empleadoId).size());
            }
            request.setAttribute("misCreditos", creditos.size());
            request.setAttribute("aprobados", aprobados);
            request.setAttribute("rechazados", creditos.size() - aprobados);
            request.setAttribute("misComisiones", liquidacion.liquidar(empleado, creditos).getTotalComisiones());
            request.setAttribute("recientes", resumen.recientes(creditos, RECIENTES));
        }
        String hoy = LocalDate.now(ZONA).format(FECHA);
        request.setAttribute("hoy", Character.toUpperCase(hoy.charAt(0)) + hoy.substring(1));
        request.getRequestDispatcher("/WEB-INF/paginas/inicio.jsp").forward(request, response);
    }
}
