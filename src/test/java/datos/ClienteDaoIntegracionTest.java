package datos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import negocio.Asesor;
import negocio.Cliente;
import negocio.Credito;
import negocio.Director;
import negocio.Empleado;
import negocio.Vinculacion;
import negocio.tipoCredito;
import org.junit.Assume;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Prueba CRUD contra MySQL real. Se activa con -Dcreditos.db.integration=true
 * despues de cargar sql/creditos_bbb.sql.
 */
public class ClienteDaoIntegracionTest {

    @Test
    public void crudClienteYRestriccionPorCredito() throws Exception {
        Assume.assumeTrue("Use -Dcreditos.db.integration=true para habilitar MySQL",
                Boolean.getBoolean("creditos.db.integration"));

        long base = 9000000000000L + (System.currentTimeMillis() % 10000000000L);
        long cedulaAsesor = base;
        long cedulaDirector = base + 1;
        long cedulaCliente = base + 2;
        EmpleadoDaoJDBC empleadoDao = new EmpleadoDaoJDBC();
        ClienteDaoJDBC clienteDao = new ClienteDaoJDBC();
        Integer idCliente = null;
        Integer idAsesor = null;
        Integer idDirector = null;

        try {
            Asesor asesor = new Asesor();
            asesor.setCedula(cedulaAsesor);
            asesor.setNombre("Prueba CRUD");
            asesor.setApellido("Asesor");
            asesor.setSalario(2500000);
            asesor.setRetencion(100000);
            empleadoDao.insertar(asesor);

            Director director = new Director();
            director.setCedula(cedulaDirector);
            director.setNombre("Prueba CRUD");
            director.setApellido("Director");
            director.setSalario(5000000);
            director.setRetencion(200000);
            empleadoDao.insertar(director);

            idAsesor = idPorCedula(empleadoDao.listar(), cedulaAsesor);
            idDirector = idPorCedula(empleadoDao.listar(), cedulaDirector);
            asesor.setId(idAsesor);

            Cliente cliente = new Cliente("Cliente", "Inicial", cedulaCliente,
                    8000000, 2000000, Vinculacion.EMPLEADO);
            cliente.setAntiguedad(5);
            cliente.setAsesor(asesor);
            clienteDao.insertar(cliente);

            Cliente guardado = porCedula(clienteDao.listar(), cedulaCliente);
            assertNotNull("Create/Read debe recuperar el cliente", guardado);
            idCliente = guardado.getId();
            assertEquals("Cliente Inicial", guardado.getNombreCompleto());

            guardado.setNombre("Cliente actualizado");
            guardado.setIngreso(9000000);
            assertEquals(1, clienteDao.actualizar(guardado));
            Cliente actualizado = clienteDao.encontrar(idCliente);
            assertEquals("Cliente actualizado", actualizado.getNombre());
            assertEquals(9000000, actualizado.getIngreso(), 0.01);

            director.setId(idDirector);
            CreditoDaoJDBC creditoDao = new CreditoDaoJDBC();
            Credito credito = asesor.simularCredito(actualizado, director, 5000000,
                    tipoCredito.LIBREINVERSION, 36);
            credito.setFecha(LocalDateTime.now());
            creditoDao.insertar(credito);
            assertTrue(credito.esAprobado());

            // Editar al cliente no debe cambiar un credito ya decidido
            actualizado.setIngreso(1000000);
            actualizado.setEgresos(800000);
            assertEquals(1, clienteDao.actualizar(actualizado));
            Credito leido = creditoDao.encontrar(credito.getId());
            assertTrue("El credito conserva su aprobacion", leido.esAprobado());
            assertEquals(9000000, leido.getCliente().getIngreso(), 0.01);
            assertEquals(75000, asesor.calcularComision(leido), 0.01);

            try {
                clienteDao.eliminar(idCliente);
                fail("La base debe impedir borrar un cliente con credito");
            } catch (DatosException ex) {
                assertTrue(ex.getMessage().contains("créditos asociados"));
            }
            borrarCreditosDeCliente(idCliente);

            assertEquals(1, clienteDao.eliminar(idCliente));
            assertNull("Delete debe quitar el cliente", clienteDao.encontrar(idCliente));
        } finally {
            if (idCliente != null) {
                borrarCreditosDeCliente(idCliente);
                clienteDao.eliminar(idCliente);
            }
            eliminarEmpleado(cedulaAsesor);
            eliminarEmpleado(cedulaDirector);
        }
    }

    @Test
    public void clienteConAsesorInexistenteNoSeReportaComoCedulaRepetida() {
        Assume.assumeTrue("Use -Dcreditos.db.integration=true para habilitar MySQL",
                Boolean.getBoolean("creditos.db.integration"));

        Asesor inexistente = new Asesor();
        inexistente.setId(Integer.MAX_VALUE);
        Cliente cliente = new Cliente("Cliente", "Huerfano", 9100000000000L + (System.currentTimeMillis() % 10000000000L),
                5000000, 1000000, Vinculacion.EMPLEADO);
        cliente.setAsesor(inexistente);
        try {
            new ClienteDaoJDBC().insertar(cliente);
            fail("La base debe rechazar un asesor que no existe");
        } catch (DatosException ex) {
            assertEquals("El asesor asignado al cliente ya no existe", ex.getMessage());
        }
    }

    private static int idPorCedula(List<Empleado> empleados, long cedula) {
        for (Empleado empleado : empleados) {
            if (empleado.getCedula() == cedula) {
                return empleado.getId();
            }
        }
        throw new AssertionError("No se encontró empleado de prueba");
    }

    private static Cliente porCedula(List<Cliente> clientes, long cedula) {
        for (Cliente cliente : clientes) {
            if (cliente.getCedula() == cedula) {
                return cliente;
            }
        }
        return null;
    }

    private static void borrarCreditosDeCliente(int clienteId) throws SQLException {
        try (Connection conn = Conexion.getConnection();
                PreparedStatement stmt = conn.prepareStatement("DELETE FROM credito WHERE cliente_id = ?")) {
            stmt.setInt(1, clienteId);
            stmt.executeUpdate();
        }
    }

    private static void eliminarEmpleado(long cedula) throws SQLException {
        try (Connection conn = Conexion.getConnection();
                PreparedStatement stmt = conn.prepareStatement("DELETE FROM empleado WHERE cedula = ?")) {
            stmt.setLong(1, cedula);
            stmt.executeUpdate();
        }
    }
}
