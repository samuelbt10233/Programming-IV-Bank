package datos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;
import negocio.Asesor;
import negocio.Empleado;
import org.junit.Assume;
import org.junit.Test;
import servicios.ServContrasenas;
import static org.junit.Assert.*;

/**
 * Usuarios contra MySQL real. Se activa con -Dcreditos.db.integration=true.
 * Solo crea filas temporales y las borra al terminar.
 */
public class UsuarioDaoIntegracionTest {

    @Test
    public void registraEmpleadoConUsuarioYRevierteSiElUsuarioSeRepite() throws Exception {
        Assume.assumeTrue("Use -Dcreditos.db.integration=true para habilitar MySQL",
                Boolean.getBoolean("creditos.db.integration"));

        long base = 9000000000000L + (System.currentTimeMillis() % 10000000000L);
        long cedula1 = base;
        long cedula2 = base + 1;
        String nombreUsuario = "prueba_" + base;
        EmpleadoDaoJDBC empleadoDao = new EmpleadoDaoJDBC();
        UsuarioDaoJDBC usuarioDao = new UsuarioDaoJDBC();
        ServContrasenas contrasenas = new ServContrasenas();
        String clave = "Clave-" + base;
        String hash = contrasenas.generarHash(clave);

        try {
            Asesor asesor = nuevoAsesor(cedula1);
            empleadoDao.insertar(asesor, nombreUsuario, hash);
            assertTrue("insertar debe asignar el id", asesor.getId() > 0);

            Usuario usuario = usuarioDao.encontrarPorNombre(nombreUsuario);
            assertNotNull(usuario);
            assertEquals(Rol.ASESOR, usuario.getRol());
            assertEquals(Integer.valueOf(asesor.getId()), usuario.getEmpleadoId());
            assertEquals("Prueba Usuario", usuario.getNombreCompleto());
            assertEquals("Usuario", usuario.getApellido());
            assertTrue(contrasenas.verificar(clave, usuario.getClaveHash()));
            assertEquals(nombreUsuario, usuarioDao.nombresPorEmpleado().get(asesor.getId()));
            assertNull(usuarioDao.encontrarPorNombre("no_existe_" + base));

            Usuario admin = usuarioDao.encontrarPorNombre("admin");
            assertNotNull(admin);
            assertEquals(Rol.ADMIN, admin.getRol());
            assertNull(admin.getEmpleadoId());
            assertEquals("Administrador", admin.getNombreCompleto());

            try {
                empleadoDao.insertar(nuevoAsesor(cedula2), nombreUsuario, hash);
                fail("El nombre de usuario repetido debe fallar");
            } catch (DatosException ex) {
                assertEquals("Ya existe el usuario " + nombreUsuario, ex.getMessage());
            }
            assertFalse("El empleado no debe quedar si el usuario falla",
                    existeCedula(empleadoDao.listar(), cedula2));

            Usuario repetido = new Usuario();
            repetido.setNombreUsuario(nombreUsuario + "_b");
            repetido.setClaveHash(hash);
            repetido.setRol(Rol.ASESOR);
            repetido.setEmpleadoId(asesor.getId());
            try {
                usuarioDao.insertar(repetido);
                fail("Un empleado no puede tener dos usuarios");
            } catch (DatosException ex) {
                assertEquals("El empleado ya tiene usuario", ex.getMessage());
            }

            assertTrue(new ClienteDaoJDBC().listarPorAsesor(asesor.getId()).isEmpty());
            assertTrue(new CreditoDaoJDBC().listarPorAsesor(asesor.getId()).isEmpty());
        } finally {
            eliminarEmpleado(cedula1);
            eliminarEmpleado(cedula2);
        }
    }

    private static Asesor nuevoAsesor(long cedula) {
        Asesor asesor = new Asesor();
        asesor.setCedula(cedula);
        asesor.setNombre("Prueba");
        asesor.setApellido("Usuario");
        asesor.setSalario(2500000);
        asesor.setRetencion(100000);
        return asesor;
    }

    private static boolean existeCedula(List<Empleado> empleados, long cedula) {
        for (Empleado empleado : empleados) {
            if (empleado.getCedula() == cedula) {
                return true;
            }
        }
        return false;
    }

    private static void eliminarEmpleado(long cedula) throws SQLException {
        try (Connection conn = Conexion.getConnection();
                PreparedStatement stmt = conn.prepareStatement("DELETE FROM empleado WHERE cedula = ?")) {
            stmt.setLong(1, cedula);
            stmt.executeUpdate();
        }
    }
}
