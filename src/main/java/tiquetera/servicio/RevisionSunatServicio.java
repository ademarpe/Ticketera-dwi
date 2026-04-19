package tiquetera.servicio;

import tiquetera.datos.ConexionBD;
import tiquetera.datos.EstadoTicket;
import tiquetera.datos.TicketSoporte;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class RevisionSunatServicio {

    private GestionTicketServicio gestionTicketServicio = new GestionTicketServicio();

    public void observarTicket(Long idTicket, String mensajeObservacion, String campoMalo) {
        
        TicketSoporte ticket = gestionTicketServicio.buscarPorId(idTicket);
        
        if (ticket != null) {
            String sql = "UPDATE tickets SET estado = ?, respuesta_sunat = ?, campo_a_corregir = ? WHERE id = ?";
            
            try (Connection conexion = ConexionBD.obtenerConexion();
                 PreparedStatement declaracion = conexion.prepareStatement(sql)) {
                 
                String mensajeFinal = "SUNAT INFORMA: " + mensajeObservacion;
                
                declaracion.setString(1, EstadoTicket.REQUIERE_MODIFICACION.name());
                declaracion.setString(2, mensajeFinal);
                declaracion.setString(3, campoMalo);
                declaracion.setLong(4, idTicket);
                
                declaracion.executeUpdate();
                
            } catch (SQLException e) {
                System.out.println("Error al observar el ticket en BD: " + e.getMessage());
            }
        }
    }

    public void aprobarTicket(Long idTicket, String mensajeAprobacion) {
        
        TicketSoporte ticket = gestionTicketServicio.buscarPorId(idTicket);
        
        if (ticket != null) {
            String sql = "UPDATE tickets SET estado = ?, respuesta_sunat = ? WHERE id = ?";
            
            try (Connection conexion = ConexionBD.obtenerConexion();
                 PreparedStatement declaracion = conexion.prepareStatement(sql)) {
                 
                String mensajeFinal = "SUNAT INFORMA: " + mensajeAprobacion;
                
                declaracion.setString(1, EstadoTicket.SATISFACTORIO.name());
                declaracion.setString(2, mensajeFinal);
                declaracion.setLong(3, idTicket);
                
                declaracion.executeUpdate();
                
            } catch (SQLException e) {
                System.out.println("Error al aprobar el ticket en BD: " + e.getMessage());
            }
        }
    }
}
