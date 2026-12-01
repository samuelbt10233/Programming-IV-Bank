package datos;

import java.sql.Connection;
import java.sql.SQLException;
import javax.sql.DataSource;
import org.apache.commons.dbcp2.BasicDataSource;

public class Conexion {

    // Se pueden sobrescribir con las variables de entorno CREDITOS_DB_URL, CREDITOS_DB_USER y CREDITOS_DB_PASSWORD
    private static final String JDBC_URL = valor("CREDITOS_DB_URL",
            "jdbc:mysql://localhost:3306/creditos_bbb?useSSL=false&serverTimezone=America/Bogota&allowPublicKeyRetrieval=true&characterEncoding=UTF-8");
    private static final String JDBC_USER = valor("CREDITOS_DB_USER", "root");
    private static final String JDBC_PASSWORD = valor("CREDITOS_DB_PASSWORD", "");

    private static BasicDataSource dataSource;

    private static String valor(String variable, String porDefecto) {
        String valor = System.getenv(variable);
        return valor != null ? valor : porDefecto;
    }

    public static synchronized DataSource getDataSource() {
        if (dataSource == null) {
            dataSource = new BasicDataSource();
            dataSource.setDriverClassName("com.mysql.cj.jdbc.Driver");
            dataSource.setUrl(JDBC_URL);
            dataSource.setUsername(JDBC_USER);
            dataSource.setPassword(JDBC_PASSWORD);
            dataSource.setInitialSize(5);
            dataSource.setMaxTotal(20);
        }
        return dataSource;
    }

    public static Connection getConnection() throws SQLException {
        return getDataSource().getConnection();
    }
}
