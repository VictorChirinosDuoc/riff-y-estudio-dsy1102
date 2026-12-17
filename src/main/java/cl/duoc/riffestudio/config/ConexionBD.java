package cl.duoc.riffestudio.config;

import cl.duoc.riffestudio.exception.PersistenciaException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class ConexionBD {
    private static final String URL =
            "jdbc:mysql://localhost:3306/riff_estudio?useSSL=false&serverTimezone=America/Santiago&allowPublicKeyRetrieval=true";
    private static final String USUARIO = "root";
    private static final String CONTRASENA = "Vmcv16089@";


    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private ConexionBD() {
    }

    public static Connection obtenerConexion() throws PersistenciaException {
        try {
            Connection conn = DriverManager.getConnection(URL, USUARIO, CONTRASENA);
            if (conn == null || conn.isClosed()) {
                throw new PersistenciaException("No fue posible establecer una conexión activa con MySQL.");
            }
            return conn;
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible conectarse a la base de datos MySQL.", e);
        }
    }

    public static void cerrarConexion(Connection conn) {
        if (conn != null) {
            try {
                if (!conn.isClosed()) {
                    conn.close();
                }
            } catch (SQLException ignored) {
            }
        }
    }
}
