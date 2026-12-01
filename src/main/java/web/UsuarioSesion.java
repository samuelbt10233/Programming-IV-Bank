package web;

import datos.Rol;
import datos.Usuario;
import java.io.Serializable;

/**
 * Datos del usuario autenticado que se guardan en la sesion. Nunca incluye la clave.
 */
public class UsuarioSesion implements Serializable {

    private static final long serialVersionUID = 1L;

    private final int id;
    private final String nombreUsuario;
    private final Rol rol;
    private final Integer empleadoId;
    private final String nombreCompleto;

    public UsuarioSesion(Usuario usuario) {
        this.id = usuario.getId();
        this.nombreUsuario = usuario.getNombreUsuario();
        this.rol = usuario.getRol();
        this.empleadoId = usuario.getEmpleadoId();
        this.nombreCompleto = usuario.getNombreCompleto();
    }

    public int getId() {
        return id;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public Rol getRol() {
        return rol;
    }

    public Integer getEmpleadoId() {
        return empleadoId;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }
}
