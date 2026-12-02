package datos;

import java.sql.*;
import java.util.*;

public class UsuarioDaoJDBC {

    private static final String SQL_SELECT_BY_NOMBRE = "SELECT u.id, u.nombre_usuario, u.clave_hash, u.rol, u.empleado_id, "
            + " e.nombre, e.apellido FROM usuario u LEFT JOIN empleado e ON e.id = u.empleado_id "
            + " WHERE u.nombre_usuario = ?";

    private static final String SQL_INSERT = "INSERT INTO usuario(nombre_usuario, clave_hash, rol, empleado_id) "
            + " VALUES(?, ?, ?, ?)";

    private static final String SQL_SELECT_NOMBRES = "SELECT empleado_id, nombre_usuario FROM usuario "
            + " WHERE empleado_id IS NOT NULL";

    public Usuario encontrarPorNombre(String nombreUsuario) {
        try (Connection conn = Conexion.getConnection();
                PreparedStatement stmt = conn.prepareStatement(SQL_SELECT_BY_NOMBRE)) {
            stmt.setString(1, nombreUsuario);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException ex) {
            throw new DatosException("No fue posible consultar el usuario", ex);
        }
    }

    public int insertar(Usuario usuario) {
        try (Connection conn = Conexion.getConnection();
                PreparedStatement stmt = conn.prepareStatement(SQL_INSERT)) {
            stmt.setString(1, usuario.getNombreUsuario());
            stmt.setString(2, usuario.getClaveHash());
            stmt.setString(3, usuario.getRol().name());
            if (usuario.getEmpleadoId() == null) {
                stmt.setNull(4, Types.INTEGER);
            } else {
                stmt.setInt(4, usuario.getEmpleadoId());
            }
            return stmt.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException ex) {
            String detalle = ex.getMessage();
            if (detalle != null && detalle.contains("uq_usuario_empleado")) {
                throw new DatosException("El empleado ya tiene usuario", ex);
            }
            throw new DatosException("Ya existe el usuario " + usuario.getNombreUsuario(), ex);
        } catch (SQLException ex) {
            throw new DatosException("No fue posible registrar el usuario", ex);
        }
    }

    /** Relaciona el id de cada empleado con su nombre de usuario. */
    public Map<Integer, String> nombresPorEmpleado() {
        Map<Integer, String> nombres = new HashMap<>();
        try (Connection conn = Conexion.getConnection();
                PreparedStatement stmt = conn.prepareStatement(SQL_SELECT_NOMBRES);
                ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                nombres.put(rs.getInt("empleado_id"), rs.getString("nombre_usuario"));
            }
        } catch (SQLException ex) {
            throw new DatosException("No fue posible consultar los usuarios", ex);
        }
        return nombres;
    }

    private static Usuario mapear(ResultSet rs) throws SQLException {
        Usuario usuario = new Usuario();
        usuario.setId(rs.getInt("id"));
        usuario.setNombreUsuario(rs.getString("nombre_usuario"));
        usuario.setClaveHash(rs.getString("clave_hash"));
        usuario.setRol(Rol.valueOf(rs.getString("rol")));
        int empleadoId = rs.getInt("empleado_id");
        if (rs.wasNull()) {
            usuario.setEmpleadoId(null);
            usuario.setNombreCompleto("Administrador");
        } else {
            usuario.setEmpleadoId(empleadoId);
            usuario.setNombreCompleto(rs.getString("nombre") + " " + rs.getString("apellido"));
            usuario.setApellido(rs.getString("apellido"));
        }
        return usuario;
    }
}
