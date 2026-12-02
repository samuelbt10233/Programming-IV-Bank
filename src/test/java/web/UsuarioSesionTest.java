package web;

import datos.Rol;
import datos.Usuario;
import static org.junit.Assert.*;
import org.junit.Test;

public class UsuarioSesionTest {

    private UsuarioSesion sesion(Rol rol, String nombreUsuario, String apellido) {
        Usuario usuario = new Usuario();
        usuario.setNombreUsuario(nombreUsuario);
        usuario.setRol(rol);
        usuario.setApellido(apellido);
        return new UsuarioSesion(usuario);
    }

    @Test
    public void saludoDelAsesorConSuApellido() {
        assertEquals("asesor Ruiz", sesion(Rol.ASESOR, "aruiz", "Ruiz").getSaludo());
    }

    @Test
    public void saludoDelDirectorConSuApellido() {
        assertEquals("director Paz", sesion(Rol.DIRECTOR, "lpaz", "Paz").getSaludo());
    }

    @Test
    public void saludoDelAdministrador() {
        assertEquals("administrador", sesion(Rol.ADMIN, "admin", null).getSaludo());
    }

    @Test
    public void sinApellidoUsaElNombreDeUsuario() {
        assertEquals("asesor jmedina", sesion(Rol.ASESOR, "jmedina", null).getSaludo());
    }
}
