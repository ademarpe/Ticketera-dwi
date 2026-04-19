package tiquetera.servicio;

import tiquetera.datos.ConexionBD;
import tiquetera.datos.UsuarioLogueado;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AutenticacionServicio {

    public UsuarioLogueado iniciarSesion(String nombreUsuario, String contrasena) {
        
        String sql = "SELECT rol, estado_acceso FROM usuarios WHERE username = ? AND password = ?";
        
        try (Connection conexion = ConexionBD.obtenerConexion()) {
            
            if (conexion == null) {
                System.out.println("[X] Error: No hay conexion a la base de datos.");
                return null;
            }
            
            try (PreparedStatement declaracion = conexion.prepareStatement(sql)) {
                declaracion.setString(1, nombreUsuario);
                declaracion.setString(2, contrasena);
                
                try (ResultSet resultado = declaracion.executeQuery()) {
                    
                    if (resultado.next()) {
                        
                        String estadoAcceso = resultado.getString("estado_acceso");
                        String rol = resultado.getString("rol");
                        
                        if (estadoAcceso.equals("EN_REVISION")) {
                            System.out.println("\n[!] Tu cuenta esta en revisión.");
                            return null;
                        } else if (estadoAcceso.equals("RECHAZADO")) {
                            System.out.println("\n[X] Tu permiso de acceso ha sido denegado.");
                            return null;
                        }
                        
                        return new UsuarioLogueado(nombreUsuario, rol);
                    } else {
                        System.out.println("\n[X] Credenciales incorrectas o usuario no existe.");
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al validar el usuario en BD: " + e.getMessage());
        }
        
        return null;
    }

    public boolean registrarUsuario(String nombreUsuario, String contrasena, String rolDeseado) {
        
        if (existeUsuario(nombreUsuario)) {
            System.out.println("\n[X] El nombre de usuario '" + nombreUsuario + "' ya esta en uso.");
            return false;
        }
        
        String sql = "INSERT INTO usuarios (username, password, rol, estado_acceso) VALUES (?, ?, ?, ?)";
        
        try (Connection conexion = ConexionBD.obtenerConexion()) {
            if (conexion == null) return false;
            
            try (PreparedStatement declaracion = conexion.prepareStatement(sql)) {
                declaracion.setString(1, nombreUsuario);
                declaracion.setString(2, contrasena);
                declaracion.setString(3, rolDeseado);
                
                declaracion.setString(4, "EN_REVISION");
                
                int filasAfectadas = declaracion.executeUpdate();
                return filasAfectadas > 0;
            }
        } catch (SQLException e) {
            System.out.println("Error al registrar el usuario en BD: " + e.getMessage());
            return false;
        }
    }
    
    private boolean existeUsuario(String nombreUsuario) {
        String sql = "SELECT 1 FROM usuarios WHERE username = ?";
        
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement declaracion = conexion.prepareStatement(sql)) {
             
            declaracion.setString(1, nombreUsuario);
            
            try (ResultSet resultado = declaracion.executeQuery()) {
                return resultado.next();
            }
        } catch (SQLException e) {
            return true;
        }
    }
}
