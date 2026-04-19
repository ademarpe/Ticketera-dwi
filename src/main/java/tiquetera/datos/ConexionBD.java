package tiquetera.datos;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

    private static final String URL = "jdbc:postgresql://localhost:5432/tiquetera_db";
    private static final String USUARIO = "postgres";
    private static final String CONTRASENA = "4557";

    public static Connection obtenerConexion() {
        Connection conexion = null;

        try {
            Class.forName("org.postgresql.Driver");

            conexion = DriverManager.getConnection(URL, USUARIO, CONTRASENA);

        } catch (ClassNotFoundException e) {
            System.out.println("Driver PostgreSQL incorrecto");

        } catch (SQLException e) {
            System.out.println("Error al conectar a la base de datos.");
        }

        return conexion;
    }
}
