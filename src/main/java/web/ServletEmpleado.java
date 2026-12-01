package web;

import datos.DatosException;
import datos.EmpleadoDaoJDBC;
import datos.Rol;
import datos.Usuario;
import datos.UsuarioDaoJDBC;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import negocio.Asesor;
import negocio.Director;
import negocio.Empleado;
import servicios.ServContrasenas;

/**
 * Datos del asesor y del director (equivale a leerEmpleado() del CLI).
 */
@WebServlet("/empleados")
public class ServletEmpleado extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!Acceso.permitir(request, response, Rol.ADMIN, Rol.DIRECTOR)) {
            return;
        }
        request.setAttribute("empleados", new EmpleadoDaoJDBC().listar());
        request.setAttribute("usuarios", new UsuarioDaoJDBC().nombresPorEmpleado());
        request.getRequestDispatcher("/WEB-INF/paginas/empleados.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!Acceso.permitir(request, response, Rol.ADMIN)) {
            return;
        }
        try {
            if ("asignarUsuario".equals(request.getParameter("accion"))) {
                asignarUsuario(request);
            } else {
                registrar(request);
            }
        } catch (IllegalArgumentException | DatosException ex) {
            Peticiones.error(request, ex.getMessage());
        }
        Peticiones.redirigir(request, response, "/empleados");
    }

    private void registrar(HttpServletRequest request) {
        Empleado empleado = "DIRECTOR".equals(request.getParameter("cargo")) ? new Director() : new Asesor();
        empleado.setCedula(Peticiones.largo(request, "cedula", "cédula"));
        empleado.setNombre(Peticiones.texto(request, "nombre", "nombre"));
        empleado.setApellido(Peticiones.texto(request, "apellido", "apellido"));
        empleado.setSalario(Peticiones.decimal(request, "salario", "salario básico"));
        empleado.setRetencion(Peticiones.decimal(request, "retencion", "retención"));
        if (empleado.getSalario() <= 0) {
            throw new IllegalArgumentException("El salario básico debe ser mayor que cero");
        }
        if (empleado.getRetencion() > empleado.getSalario()) {
            throw new IllegalArgumentException("La retención no puede superar el salario básico");
        }
        String nombreUsuario = nombreUsuario(request);
        String claveHash = claveHash(request);
        new EmpleadoDaoJDBC().insertar(empleado, nombreUsuario, claveHash);
        Peticiones.exito(request, empleado.getCargo() + " " + empleado.getNombreCompleto()
                + " registrado con el usuario " + nombreUsuario);
    }

    private void asignarUsuario(HttpServletRequest request) {
        int idEmpleado = Peticiones.entero(request, "idEmpleado", "empleado");
        String nombreUsuario = nombreUsuario(request);
        String claveHash = claveHash(request);
        Empleado empleado = new EmpleadoDaoJDBC().encontrar(idEmpleado);
        if (empleado == null) {
            throw new IllegalArgumentException("El empleado no existe");
        }
        Usuario usuario = new Usuario();
        usuario.setNombreUsuario(nombreUsuario);
        usuario.setClaveHash(claveHash);
        usuario.setRol(empleado instanceof Director ? Rol.DIRECTOR : Rol.ASESOR);
        usuario.setEmpleadoId(idEmpleado);
        new UsuarioDaoJDBC().insertar(usuario);
        Peticiones.exito(request, "Usuario " + nombreUsuario + " asignado a " + empleado.getNombreCompleto());
    }

    private String nombreUsuario(HttpServletRequest request) {
        String nombreUsuario = Peticiones.texto(request, "usuario", "usuario");
        if (nombreUsuario.length() > 40) {
            throw new IllegalArgumentException("El usuario no puede superar 40 caracteres");
        }
        return nombreUsuario;
    }

    private String claveHash(HttpServletRequest request) {
        String clave = request.getParameter("clave");
        if (clave == null || clave.length() < 8) {
            throw new IllegalArgumentException("La contraseña debe tener mínimo 8 caracteres");
        }
        if (!clave.equals(request.getParameter("clave2"))) {
            throw new IllegalArgumentException("Las contraseñas no coinciden");
        }
        return new ServContrasenas().generarHash(clave);
    }
}
