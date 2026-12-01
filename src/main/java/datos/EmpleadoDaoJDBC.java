package datos;

import java.sql.*;
import java.util.*;
import negocio.*;

public class EmpleadoDaoJDBC {

    private static final String SQL_SELECT = "SELECT id, cargo, cedula, nombre, apellido, salario, retencion FROM empleado ";

    private static final String SQL_SELECT_ALL = SQL_SELECT + " ORDER BY cargo DESC, nombre, apellido";

    private static final String SQL_SELECT_BY_CARGO = SQL_SELECT + " WHERE cargo = ? ORDER BY nombre, apellido";

    private static final String SQL_SELECT_BY_ID = SQL_SELECT + " WHERE id = ?";

    private static final String SQL_INSERT = "INSERT INTO empleado(cargo, cedula, nombre, apellido, salario, retencion) "
            + " VALUES(?, ?, ?, ?, ?, ?)";

    private static final String SQL_INSERT_USUARIO = "INSERT INTO usuario(nombre_usuario, clave_hash, rol, empleado_id) "
            + " VALUES(?, ?, ?, ?)";

    public List<Empleado> listar() {
        return consultar(SQL_SELECT_ALL, null);
    }

    public List<Empleado> listarAsesores() {
        return consultar(SQL_SELECT_BY_CARGO, "ASESOR");
    }

    public List<Empleado> listarDirectores() {
        return consultar(SQL_SELECT_BY_CARGO, "DIRECTOR");
    }

    public Empleado encontrar(int idEmpleado) {
        try (Connection conn = Conexion.getConnection();
                PreparedStatement stmt = conn.prepareStatement(SQL_SELECT_BY_ID)) {
            stmt.setInt(1, idEmpleado);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException ex) {
            throw new DatosException("No fue posible consultar el empleado", ex);
        }
    }

    public int insertar(Empleado empleado) {
        try (Connection conn = Conexion.getConnection();
                PreparedStatement stmt = conn.prepareStatement(SQL_INSERT)) {
            stmt.setString(1, empleado instanceof Director ? "DIRECTOR" : "ASESOR");
            stmt.setLong(2, empleado.getCedula());
            stmt.setString(3, empleado.getNombre());
            stmt.setString(4, empleado.getApellido());
            stmt.setDouble(5, empleado.getSalario());
            stmt.setDouble(6, empleado.getRetencion());
            return stmt.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException ex) {
            throw new DatosException("Ya existe un empleado con la cédula " + empleado.getCedula(), ex);
        } catch (SQLException ex) {
            throw new DatosException("No fue posible registrar el empleado", ex);
        }
    }

    /**
     * Registra el empleado y su usuario en una sola transaccion: si el usuario
     * no se puede crear, el empleado tampoco queda registrado.
     */
    public int insertar(Empleado empleado, String nombreUsuario, String claveHash) {
        String cargo = empleado instanceof Director ? "DIRECTOR" : "ASESOR";
        try (Connection conn = Conexion.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement stmt = conn.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {
                    stmt.setString(1, cargo);
                    stmt.setLong(2, empleado.getCedula());
                    stmt.setString(3, empleado.getNombre());
                    stmt.setString(4, empleado.getApellido());
                    stmt.setDouble(5, empleado.getSalario());
                    stmt.setDouble(6, empleado.getRetencion());
                    stmt.executeUpdate();
                    try (ResultSet claves = stmt.getGeneratedKeys()) {
                        if (claves.next()) {
                            empleado.setId(claves.getInt(1));
                        }
                    }
                }
                try (PreparedStatement stmt = conn.prepareStatement(SQL_INSERT_USUARIO)) {
                    stmt.setString(1, nombreUsuario);
                    stmt.setString(2, claveHash);
                    stmt.setString(3, cargo);
                    stmt.setInt(4, empleado.getId());
                    stmt.executeUpdate();
                }
                conn.commit();
                return 1;
            } catch (SQLException | RuntimeException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLIntegrityConstraintViolationException ex) {
            String detalle = ex.getMessage();
            if (detalle != null && detalle.contains("uq_usuario_nombre")) {
                throw new DatosException("Ya existe el usuario " + nombreUsuario, ex);
            }
            throw new DatosException("Ya existe un empleado con la cédula " + empleado.getCedula(), ex);
        } catch (SQLException ex) {
            throw new DatosException("No fue posible registrar el empleado", ex);
        }
    }

    private List<Empleado> consultar(String sql, String cargo) {
        List<Empleado> empleados = new ArrayList<>();
        try (Connection conn = Conexion.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            if (cargo != null) {
                stmt.setString(1, cargo);
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    empleados.add(mapear(rs));
                }
            }
        } catch (SQLException ex) {
            throw new DatosException("No fue posible consultar los empleados", ex);
        }
        return empleados;
    }

    /**
     * Crea un Asesor o un Director segun la columna de cargo. prefijo permite
     * leer columnas con alias en consultas con JOIN (por ejemplo "asesor_").
     */
    static Empleado mapear(ResultSet rs, String prefijo, String cargo) throws SQLException {
        Empleado empleado = "DIRECTOR".equals(cargo) ? new Director() : new Asesor();
        empleado.setId(rs.getInt(prefijo + "id"));
        empleado.setCedula(rs.getLong(prefijo + "cedula"));
        empleado.setNombre(rs.getString(prefijo + "nombre"));
        empleado.setApellido(rs.getString(prefijo + "apellido"));
        empleado.setSalario(rs.getDouble(prefijo + "salario"));
        empleado.setRetencion(rs.getDouble(prefijo + "retencion"));
        return empleado;
    }

    private static Empleado mapear(ResultSet rs) throws SQLException {
        return mapear(rs, "", rs.getString("cargo"));
    }
}
