package cl.cineencasa.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {
    // Cambia el usuario y la clave por los de tu MySQL.
    private static final String URL =
            "jdbc:mysql://localhost:3306/cine_en_casa?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USUARIO = "root";
    private static final String CLAVE = "Nachito66";

    private ConexionBD() { }

    public static Connection getConexion() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }
}
