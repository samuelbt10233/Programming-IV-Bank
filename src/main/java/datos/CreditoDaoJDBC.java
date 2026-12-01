package datos;

import java.sql.*;
import java.util.*;
import negocio.*;

public class CreditoDaoJDBC {

    // El cliente se reconstruye con los ingresos y egresos guardados en el credito (los de la solicitud),
    // no con los actuales: editar al cliente no debe cambiar un credito ya decidido.
    private static final String SQL_SELECT = "SELECT cr.id AS credito_id, cr.fecha, cr.tipo, cr.monto, cr.plazo, "
            + " c.id AS cliente_id, c.cedula AS cliente_cedula, c.nombre AS cliente_nombre, c.apellido AS cliente_apellido, "
            + " cr.ingresos_cliente AS cliente_ingresos, cr.egresos_cliente AS cliente_egresos, c.antiguedad AS cliente_antiguedad, "
            + " c.vinculacion AS cliente_vinculacion, "
            + " a.id AS asesor_id, a.cedula AS asesor_cedula, a.nombre AS asesor_nombre, a.apellido AS asesor_apellido, "
            + " a.salario AS asesor_salario, a.retencion AS asesor_retencion, "
            + " d.id AS director_id, d.cedula AS director_cedula, d.nombre AS director_nombre, d.apellido AS director_apellido, "
            + " d.salario AS director_salario, d.retencion AS director_retencion "
            + " FROM credito cr "
            + " JOIN cliente c ON c.id = cr.cliente_id "
            + " JOIN empleado a ON a.id = cr.asesor_id "
            + " JOIN empleado d ON d.id = cr.director_id ";

    private static final String SQL_SELECT_ALL = SQL_SELECT + " ORDER BY cr.fecha DESC, cr.id DESC";

    private static final String SQL_SELECT_APROBADOS = SQL_SELECT + " WHERE cr.aprobado = 1 ORDER BY cr.fecha, cr.id";

    private static final String SQL_SELECT_BY_ID = SQL_SELECT + " WHERE cr.id = ?";

    private static final String SQL_SELECT_BY_ASESOR = SQL_SELECT + " WHERE cr.asesor_id = ? ORDER BY cr.fecha DESC, cr.id DESC";

    private static final String SQL_INSERT = "INSERT INTO credito(fecha, cliente_id, asesor_id, director_id, tipo, monto, plazo, tasa, cuota, aprobado, "
            + " ingresos_cliente, egresos_cliente) VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    public List<Credito> listar() {
        return consultar(SQL_SELECT_ALL);
    }

    public List<Credito> listarPorAsesor(int idAsesor) {
        List<Credito> creditos = new ArrayList<>();
        try (Connection conn = Conexion.getConnection();
                PreparedStatement stmt = conn.prepareStatement(SQL_SELECT_BY_ASESOR)) {
            stmt.setInt(1, idAsesor);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    creditos.add(mapear(rs));
                }
            }
        } catch (SQLException ex) {
            throw new DatosException("No fue posible consultar los créditos", ex);
        }
        return creditos;
    }

    // creditos que generan comision en la liquidacion de salarios
    public List<Credito> listarAprobados() {
        return consultar(SQL_SELECT_APROBADOS);
    }

    public Credito encontrar(int idCredito) {
        try (Connection conn = Conexion.getConnection();
                PreparedStatement stmt = conn.prepareStatement(SQL_SELECT_BY_ID)) {
            stmt.setInt(1, idCredito);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException ex) {
            throw new DatosException("No fue posible consultar el crédito", ex);
        }
    }

    public void insertar(Credito credito) {
        try (Connection conn = Conexion.getConnection();
                PreparedStatement stmt = conn.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setTimestamp(1, Timestamp.valueOf(credito.getFecha()));
            stmt.setInt(2, credito.getCliente().getId());
            stmt.setInt(3, credito.getAsesor().getId());
            stmt.setInt(4, credito.getDirector().getId());
            stmt.setString(5, credito.getTipoCredito().name());
            stmt.setDouble(6, credito.getMonto());
            stmt.setInt(7, credito.getPlazo());
            stmt.setDouble(8, credito.getTasa());
            stmt.setDouble(9, Math.round(credito.getCuota() * 100) / 100.0);
            stmt.setBoolean(10, credito.esAprobado());
            stmt.setDouble(11, credito.getCliente().getIngreso());
            stmt.setDouble(12, credito.getCliente().getEgresos());
            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                keys.next();
                credito.setId(keys.getInt(1));
            }
        } catch (SQLException ex) {
            throw new DatosException("No fue posible registrar el crédito", ex);
        }
    }

    private List<Credito> consultar(String sql) {
        List<Credito> creditos = new ArrayList<>();
        try (Connection conn = Conexion.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                creditos.add(mapear(rs));
            }
        } catch (SQLException ex) {
            throw new DatosException("No fue posible consultar los créditos", ex);
        }
        return creditos;
    }

    // La cuota se recalcula con las mismas reglas del dominio a partir de tipo, plazo y monto
    private Credito mapear(ResultSet rs) throws SQLException {
        Asesor asesor = (Asesor) EmpleadoDaoJDBC.mapear(rs, "asesor_", "ASESOR");
        Director director = (Director) EmpleadoDaoJDBC.mapear(rs, "director_", "DIRECTOR");
        Cliente cliente = ClienteDaoJDBC.mapear(rs, "cliente_");
        Credito credito = asesor.simularCredito(cliente, director,
                rs.getDouble("monto"), tipoCredito.valueOf(rs.getString("tipo")), rs.getInt("plazo"));
        credito.setId(rs.getInt("credito_id"));
        credito.setFecha(rs.getTimestamp("fecha").toLocalDateTime());
        return credito;
    }
}
