package datos;

import java.sql.*;
import java.util.*;
import negocio.*;

public class ClienteDaoJDBC {

    private static final String SQL_SELECT = "SELECT c.id, c.cedula, c.nombre, c.apellido, c.ingresos, c.egresos, "
            + " c.antiguedad, c.vinculacion, "
            + " a.id AS asesor_id, a.cedula AS asesor_cedula, a.nombre AS asesor_nombre, a.apellido AS asesor_apellido, "
            + " a.salario AS asesor_salario, a.retencion AS asesor_retencion "
            + " FROM cliente c LEFT JOIN empleado a ON a.id = c.asesor_id ";

    private static final String SQL_SELECT_ALL = SQL_SELECT + " ORDER BY c.nombre, c.apellido";

    private static final String SQL_SELECT_BY_ID = SQL_SELECT + " WHERE c.id = ?";

    private static final String SQL_SELECT_BY_ASESOR = SQL_SELECT + " WHERE c.asesor_id = ? ORDER BY c.nombre, c.apellido";

    private static final String SQL_INSERT = "INSERT INTO cliente(cedula, nombre, apellido, ingresos, egresos, antiguedad, vinculacion, asesor_id) "
            + " VALUES(?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_UPDATE = "UPDATE cliente SET cedula=?, nombre=?, apellido=?, ingresos=?, egresos=?, "
            + "antiguedad=?, vinculacion=?, asesor_id=? WHERE id=?";

    private static final String SQL_DELETE = "DELETE FROM cliente WHERE id=?";

    public List<Cliente> listarPorAsesor(int idAsesor) {
        List<Cliente> clientes = new ArrayList<>();
        try (Connection conn = Conexion.getConnection();
                PreparedStatement stmt = conn.prepareStatement(SQL_SELECT_BY_ASESOR)) {
            stmt.setInt(1, idAsesor);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    clientes.add(mapear(rs, ""));
                }
            }
        } catch (SQLException ex) {
            throw new DatosException("No fue posible consultar los clientes", ex);
        }
        return clientes;
    }

    public List<Cliente> listar() {
        List<Cliente> clientes = new ArrayList<>();
        try (Connection conn = Conexion.getConnection();
                PreparedStatement stmt = conn.prepareStatement(SQL_SELECT_ALL);
                ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                clientes.add(mapear(rs, ""));
            }
        } catch (SQLException ex) {
            throw new DatosException("No fue posible consultar los clientes", ex);
        }
        return clientes;
    }

    public Cliente encontrar(int idCliente) {
        try (Connection conn = Conexion.getConnection();
                PreparedStatement stmt = conn.prepareStatement(SQL_SELECT_BY_ID)) {
            stmt.setInt(1, idCliente);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? mapear(rs, "") : null;
            }
        } catch (SQLException ex) {
            throw new DatosException("No fue posible consultar el cliente", ex);
        }
    }

    public int insertar(Cliente cliente) {
        try (Connection conn = Conexion.getConnection();
                PreparedStatement stmt = conn.prepareStatement(SQL_INSERT)) {
            stmt.setLong(1, cliente.getCedula());
            stmt.setString(2, cliente.getNombre());
            stmt.setString(3, cliente.getApellido());
            stmt.setDouble(4, cliente.getIngreso());
            stmt.setDouble(5, cliente.getEgresos());
            stmt.setInt(6, cliente.getAntiguedad());
            stmt.setString(7, cliente.getVinculacion().name());
            if (cliente.getAsesor() != null) {
                stmt.setInt(8, cliente.getAsesor().getId());
            } else {
                stmt.setNull(8, Types.INTEGER);
            }
            return stmt.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException ex) {
            throw restriccionVioladaAlGuardar(cliente, ex);
        } catch (SQLException ex) {
            throw new DatosException("No fue posible registrar el cliente", ex);
        }
    }

    public int actualizar(Cliente cliente) {
        try (Connection conn = Conexion.getConnection();
                PreparedStatement stmt = conn.prepareStatement(SQL_UPDATE)) {
            stmt.setLong(1, cliente.getCedula());
            stmt.setString(2, cliente.getNombre());
            stmt.setString(3, cliente.getApellido());
            stmt.setDouble(4, cliente.getIngreso());
            stmt.setDouble(5, cliente.getEgresos());
            stmt.setInt(6, cliente.getAntiguedad());
            stmt.setString(7, cliente.getVinculacion().name());
            if (cliente.getAsesor() == null) {
                stmt.setNull(8, Types.INTEGER);
            } else {
                stmt.setInt(8, cliente.getAsesor().getId());
            }
            stmt.setInt(9, cliente.getId());
            return stmt.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException ex) {
            throw restriccionVioladaAlGuardar(cliente, ex);
        } catch (SQLException ex) {
            throw new DatosException("No fue posible actualizar el cliente", ex);
        }
    }

    /**
     * Distingue la cédula repetida (error 1062 de MySQL) del asesor que ya no existe (llave foránea).
     */
    private static DatosException restriccionVioladaAlGuardar(Cliente cliente, SQLIntegrityConstraintViolationException ex) {
        if (ex.getErrorCode() == 1062) {
            return new DatosException("Ya existe un cliente con la cédula " + cliente.getCedula(), ex);
        }
        return new DatosException("El asesor asignado al cliente ya no existe", ex);
    }

    public int eliminar(int idCliente) {
        try (Connection conn = Conexion.getConnection();
                PreparedStatement stmt = conn.prepareStatement(SQL_DELETE)) {
            stmt.setInt(1, idCliente);
            return stmt.executeUpdate();
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1451) {
                throw new DatosException("No se puede eliminar este cliente porque tiene créditos asociados", ex);
            }
            throw new DatosException("No fue posible eliminar el cliente", ex);
        }
    }

    /**
     * prefijo permite leer el cliente desde la consulta de creditos, donde sus
     * columnas tienen alias "cliente_".
     */
    static Cliente mapear(ResultSet rs, String prefijo) throws SQLException {
        Cliente cliente = new Cliente(
                rs.getString(prefijo + "nombre"),
                rs.getString(prefijo + "apellido"),
                rs.getLong(prefijo + "cedula"),
                rs.getDouble(prefijo + "ingresos"),
                rs.getDouble(prefijo + "egresos"),
                Vinculacion.valueOf(rs.getString(prefijo + "vinculacion")));
        cliente.setId(rs.getInt(prefijo + "id"));
        cliente.setAntiguedad(rs.getInt(prefijo + "antiguedad"));
        if (prefijo.isEmpty() && rs.getObject("asesor_id") != null) {
            cliente.setAsesor((Asesor) EmpleadoDaoJDBC.mapear(rs, "asesor_", "ASESOR"));
        }
        return cliente;
    }
}
