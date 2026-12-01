package web;

import datos.ClienteDaoJDBC;
import datos.DatosException;
import datos.Rol;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import negocio.Asesor;
import negocio.Cliente;
import negocio.Vinculacion;

/** Registro, consulta, actualizacion y eliminacion de clientes. */
@WebServlet("/clientes")
public class ServletCliente extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if ("editar".equals(request.getParameter("accion"))) {
            if (!Acceso.permitir(request, response, Rol.ASESOR)) {
                return;
            }
            editar(request, response);
            return;
        }
        listar(request, response);
    }

    private void listar(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        ClienteDaoJDBC clienteDao = new ClienteDaoJDBC();
        request.setAttribute("clientes", Acceso.esAsesor(request)
                ? clienteDao.listarPorAsesor(Acceso.usuario(request).getEmpleadoId())
                : clienteDao.listar());
        request.setAttribute("vinculaciones", Vinculacion.values());
        request.getRequestDispatcher("/WEB-INF/paginas/clientes.jsp").forward(request, response);
    }

    private void editar(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Cliente cliente;
        try {
            cliente = new ClienteDaoJDBC().encontrar(Peticiones.entero(request, "idCliente", "cliente"));
        } catch (IllegalArgumentException ex) {
            cliente = null;
        }
        if (cliente == null) {
            Peticiones.error(request, "El cliente solicitado no existe");
            Peticiones.redirigir(request, response, "/clientes");
            return;
        }
        if (!Acceso.esPropio(request, cliente.getAsesor())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        request.setAttribute("cliente", cliente);
        request.setAttribute("vinculaciones", Vinculacion.values());
        request.getRequestDispatcher("/WEB-INF/paginas/editarCliente.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!Acceso.permitir(request, response, Rol.ASESOR)) {
            return;
        }
        ClienteDaoJDBC clienteDao = new ClienteDaoJDBC();
        String accion = request.getParameter("accion");
        try {
            if ("actualizar".equals(accion)) {
                int id = Peticiones.entero(request, "idCliente", "cliente");
                Cliente existente = clienteDao.encontrar(id);
                if (existente == null) {
                    throw new IllegalArgumentException("El cliente que intenta actualizar ya no existe");
                }
                if (!Acceso.esPropio(request, existente.getAsesor())) {
                    response.sendError(HttpServletResponse.SC_FORBIDDEN);
                    return;
                }
                Cliente cliente = leerCliente(request);
                cliente.setId(id);
                clienteDao.actualizar(cliente);
                Peticiones.exito(request, "Cliente actualizado correctamente");
            } else if ("eliminar".equals(accion)) {
                int id = Peticiones.entero(request, "idCliente", "cliente");
                Cliente existente = clienteDao.encontrar(id);
                if (existente == null) {
                    throw new IllegalArgumentException("El cliente que intenta eliminar no existe");
                }
                if (!Acceso.esPropio(request, existente.getAsesor())) {
                    response.sendError(HttpServletResponse.SC_FORBIDDEN);
                    return;
                }
                clienteDao.eliminar(id);
                Peticiones.exito(request, "Cliente eliminado correctamente");
            } else {
                Cliente cliente = leerCliente(request);
                cliente.getAsesor().registrarCliente(cliente);
                clienteDao.insertar(cliente);
                Peticiones.exito(request, "Cliente " + cliente.getNombreCompleto() + " registrado correctamente");
            }
        } catch (IllegalArgumentException | DatosException ex) {
            Peticiones.error(request, ex.getMessage());
        }
        Peticiones.redirigir(request, response, "/clientes");
    }

    private Cliente leerCliente(HttpServletRequest request) {
        Asesor asesor = new Asesor();
        asesor.setId(Acceso.usuario(request).getEmpleadoId());
        Vinculacion vinculacion;
        try {
            vinculacion = Vinculacion.valueOf(Peticiones.texto(request, "vinculacion", "vinculación"));
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Seleccione una vinculación válida");
        }
        Cliente cliente = new Cliente(
                Peticiones.texto(request, "nombre", "nombre"),
                Peticiones.texto(request, "apellido", "apellido"),
                Peticiones.largo(request, "cedula", "cédula"),
                Peticiones.decimal(request, "ingreso", "ingreso"),
                Peticiones.decimal(request, "egreso", "egreso"),
                vinculacion);
        int antiguedad = Peticiones.entero(request, "antiguedad", "antigüedad");
        if (antiguedad < 0) {
            throw new IllegalArgumentException("La antigüedad no puede ser negativa");
        }
        cliente.setAntiguedad(antiguedad);
        cliente.setAsesor(asesor);
        return cliente;
    }
}
