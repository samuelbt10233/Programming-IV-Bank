package web;

import datos.*;
import java.io.IOException;
import java.time.LocalDateTime;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import negocio.*;
import servicios.ServLiquidacionSalario;

/**
 * Solicitud de credito: simula, decide la aprobacion con la regla del 35 % y
 * muestra la tabla de amortizacion y las comisiones.
 */
@WebServlet("/creditos")
public class ServletCredito extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if ("ver".equals(request.getParameter("accion"))) {
            this.verCredito(request, response);
        } else {
            this.listarCreditos(request, response);
        }
    }

    private void listarCreditos(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        EmpleadoDaoJDBC empleadoDao = new EmpleadoDaoJDBC();
        if (Acceso.esAsesor(request)) {
            int empleadoId = Acceso.usuario(request).getEmpleadoId();
            request.setAttribute("creditos", new CreditoDaoJDBC().listarPorAsesor(empleadoId));
            request.setAttribute("clientes", new ClienteDaoJDBC().listarPorAsesor(empleadoId));
        } else {
            request.setAttribute("creditos", new CreditoDaoJDBC().listar());
        }
        request.setAttribute("directores", empleadoDao.listarDirectores());
        request.setAttribute("tipos", tipoCredito.values());
        request.getRequestDispatcher("/WEB-INF/paginas/creditos.jsp").forward(request, response);
    }

    private void verCredito(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Credito credito;
        try {
            credito = new CreditoDaoJDBC().encontrar(Peticiones.entero(request, "idCredito", "crédito"));
        } catch (IllegalArgumentException ex) {
            credito = null;
        }
        if (credito == null) {
            Peticiones.error(request, "El crédito solicitado no existe");
            Peticiones.redirigir(request, response, "/creditos");
            return;
        }
        if (Acceso.esAsesor(request) && !Acceso.esPropio(request, credito.getAsesor())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        ServLiquidacionSalario servicio = new ServLiquidacionSalario();
        request.setAttribute("credito", credito);
        request.setAttribute("comisionAsesor", credito.getAsesor().calcularComision(credito));
        request.setAttribute("comisionDirector", credito.getDirector().calcularComision(credito));
        request.setAttribute("salarioAsesor", servicio.liquidar(credito.getAsesor(), credito));
        request.setAttribute("salarioDirector", servicio.liquidar(credito.getDirector(), credito));
        request.getRequestDispatcher("/WEB-INF/paginas/detalleCredito.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!Acceso.permitir(request, response, Rol.ASESOR)) {
            return;
        }
        try {
            Credito credito = this.simularCredito(request);
            new CreditoDaoJDBC().insertar(credito);
            Peticiones.redirigir(request, response, "/creditos?accion=ver&idCredito=" + credito.getId());
        } catch (IllegalArgumentException | DatosException ex) {
            Peticiones.error(request, ex.getMessage());
            Peticiones.redirigir(request, response, "/creditos");
        } catch (AccesoDenegadoException ex) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
        }
    }

    /** El cliente solicitado pertenece a otro asesor. */
    private static class AccesoDenegadoException extends RuntimeException {
    }

    private Credito simularCredito(HttpServletRequest request) {
        EmpleadoDaoJDBC empleadoDao = new EmpleadoDaoJDBC();
        Cliente cliente = new ClienteDaoJDBC().encontrar(Peticiones.entero(request, "idCliente", "cliente"));
        Integer empleadoId = Acceso.usuario(request).getEmpleadoId();
        Empleado asesor = empleadoId == null ? null : empleadoDao.encontrar(empleadoId);
        Empleado director = empleadoDao.encontrar(Peticiones.entero(request, "idDirector", "director"));
        if (cliente == null) {
            throw new IllegalArgumentException("Seleccione un cliente válido");
        }
        if (cliente.getAsesor() == null || empleadoId == null || cliente.getAsesor().getId() != empleadoId) {
            throw new AccesoDenegadoException();
        }
        if (!(asesor instanceof Asesor) || !(director instanceof Director)) {
            throw new IllegalArgumentException("Seleccione un asesor y un director válidos");
        }
        tipoCredito tipo;
        try {
            tipo = tipoCredito.valueOf(Peticiones.texto(request, "tipo", "tipo de crédito"));
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Seleccione un tipo de crédito válido");
        }
        Credito credito = ((Asesor) asesor).simularCredito(
                cliente,
                (Director) director,
                Peticiones.decimal(request, "monto", "monto"),
                tipo,
                Peticiones.entero(request, "plazo", "plazo"));
        credito.setFecha(LocalDateTime.now());
        return credito;
    }
}
