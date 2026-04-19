package tiquetera.servicio;

import tiquetera.datos.ConexionBD;
import tiquetera.datos.EstadoTicket;
import tiquetera.datos.NivelUrgencia;
import tiquetera.datos.TicketSoporte;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class GestionTicketServicio {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public TicketSoporte crearYEnviarTicket(TicketSoporte nuevoTicket) {
        
        String fechaActual = LocalDateTime.now().format(FORMATO_FECHA);
        nuevoTicket.setFechaCreacion(fechaActual);
        
        String sql = "INSERT INTO tickets (dni, nombre_completo, telefono, asunto, descripcion_documentos, nivel_urgencia, estado, respuesta_sunat, usuario_creador, campo_a_corregir, fecha_creacion) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        Connection conexion = ConexionBD.obtenerConexion();
        
        if (conexion == null) {
            System.out.println("\n[X] No se pudo guardar el ticket.");
            return null;
        }

        try (PreparedStatement declaracion = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
             
            declaracion.setString(1, nuevoTicket.getDni());
            declaracion.setString(2, nuevoTicket.getNombreCompleto());
            declaracion.setString(3, nuevoTicket.getTelefono());
            declaracion.setString(4, nuevoTicket.getAsunto());
            declaracion.setString(5, nuevoTicket.getDescripcionDocumentos());
            declaracion.setString(6, nuevoTicket.getNivelUrgencia().name());
            declaracion.setString(7, nuevoTicket.getEstado().name());
            declaracion.setString(8, nuevoTicket.getRespuestaSunat());
            declaracion.setString(9, nuevoTicket.getUsuarioCreador());
            declaracion.setString(10, nuevoTicket.getCampoACorregir());
            declaracion.setString(11, nuevoTicket.getFechaCreacion());

            declaracion.executeUpdate();
            
            try (ResultSet llavesGeneradas = declaracion.getGeneratedKeys()) {
                if (llavesGeneradas.next()) {
                    nuevoTicket.setId(llavesGeneradas.getLong(1));
                }
            }
            
        } catch (SQLException e) {
            System.out.println("Error al guardar el ticket en la base de datos: " + e.getMessage());
        }
        
        return nuevoTicket;
    }

    public TicketSoporte corregirYReenviarTicket(Long idTicket, String columnaACorregir, String nuevoValor) {
        TicketSoporte ticketExistente = buscarPorId(idTicket);
        
        if (ticketExistente != null) {
            String sql = "UPDATE tickets SET " + columnaACorregir + " = ?, estado = ?, respuesta_sunat = ?, campo_a_corregir = ? WHERE id = ?";
            
            try (Connection conexion = ConexionBD.obtenerConexion();
                 PreparedStatement declaracion = conexion.prepareStatement(sql)) {
                 
                String nuevoMensaje = "Correccion enviada correctamente. Esperando nueva revision de SUNAT...";
                
                declaracion.setString(1, nuevoValor);
                declaracion.setString(2, EstadoTicket.ENVIADO.name());
                declaracion.setString(3, nuevoMensaje);
                declaracion.setString(4, "NINGUNO");
                declaracion.setLong(5, idTicket);
                
                declaracion.executeUpdate();
                
                ticketExistente.setEstado(EstadoTicket.ENVIADO);
                ticketExistente.setRespuestaSunat(nuevoMensaje);
                ticketExistente.setCampoACorregir("NINGUNO");
                
            } catch (SQLException e) {
                System.out.println("Error al actualizar el ticket: " + e.getMessage());
            }
        }
        return ticketExistente;
    }
    
    public TicketSoporte buscarPorId(Long idBuscado) {
        String sql = "SELECT * FROM tickets WHERE id = ?";
        TicketSoporte ticket = null;
        
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement declaracion = conexion.prepareStatement(sql)) {
             
            declaracion.setLong(1, idBuscado);
            
            try (ResultSet resultado = declaracion.executeQuery()) {
                if (resultado.next()) {
                    ticket = new TicketSoporte(
                        resultado.getLong("id"),
                        resultado.getString("dni"),
                        resultado.getString("nombre_completo"),
                        resultado.getString("telefono"),
                        resultado.getString("asunto"),
                        resultado.getString("descripcion_documentos"),
                        NivelUrgencia.valueOf(resultado.getString("nivel_urgencia")),
                        resultado.getString("usuario_creador")
                    );
                    ticket.setEstado(EstadoTicket.valueOf(resultado.getString("estado")));
                    ticket.setRespuestaSunat(resultado.getString("respuesta_sunat"));
                    ticket.setCampoACorregir(resultado.getString("campo_a_corregir"));
                    ticket.setFechaCreacion(resultado.getString("fecha_creacion"));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al buscar el ticket: " + e.getMessage());
        }
        
        return ticket;
    }
    
    public List<TicketSoporte> obtenerTicketsPorUsuario(String usuarioCreador) {
        List<TicketSoporte> listaTickets = new ArrayList<>();
        String sql = "SELECT * FROM tickets WHERE usuario_creador = ? ORDER BY id ASC";
        
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement declaracion = conexion.prepareStatement(sql)) {
             
            declaracion.setString(1, usuarioCreador);
            
            try (ResultSet resultado = declaracion.executeQuery()) {
                while (resultado.next()) {
                    TicketSoporte ticket = new TicketSoporte(
                        resultado.getLong("id"),
                        resultado.getString("dni"),
                        resultado.getString("nombre_completo"),
                        resultado.getString("telefono"),
                        resultado.getString("asunto"),
                        resultado.getString("descripcion_documentos"),
                        NivelUrgencia.valueOf(resultado.getString("nivel_urgencia")),
                        resultado.getString("usuario_creador")
                    );
                    ticket.setEstado(EstadoTicket.valueOf(resultado.getString("estado")));
                    ticket.setRespuestaSunat(resultado.getString("respuesta_sunat"));
                    ticket.setCampoACorregir(resultado.getString("campo_a_corregir"));
                    ticket.setFechaCreacion(resultado.getString("fecha_creacion"));
                    
                    listaTickets.add(ticket);
                }
            }
            
        } catch (SQLException e) {
            System.out.println("Error al obtener la lista de tickets del usuario: " + e.getMessage());
        }
        
        return listaTickets;
    }

    public List<TicketSoporte> obtenerTodosLosTickets() {
        List<TicketSoporte> listaTickets = new ArrayList<>();
        String sql = "SELECT * FROM tickets ORDER BY id ASC";
        
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement declaracion = conexion.prepareStatement(sql);
             ResultSet resultado = declaracion.executeQuery()) {
             
            while (resultado.next()) {
                    TicketSoporte ticket = new TicketSoporte(
                        resultado.getLong("id"),
                        resultado.getString("dni"),
                        resultado.getString("nombre_completo"),
                        resultado.getString("telefono"),
                        resultado.getString("asunto"),
                        resultado.getString("descripcion_documentos"),
                        NivelUrgencia.valueOf(resultado.getString("nivel_urgencia")),
                        resultado.getString("usuario_creador")
                    );
                    ticket.setEstado(EstadoTicket.valueOf(resultado.getString("estado")));
                ticket.setRespuestaSunat(resultado.getString("respuesta_sunat"));
                ticket.setCampoACorregir(resultado.getString("campo_a_corregir"));
                ticket.setFechaCreacion(resultado.getString("fecha_creacion"));
                
                listaTickets.add(ticket);
            }
            
        } catch (SQLException e) {
            System.out.println("Error al obtener la lista de tickets: " + e.getMessage());
        }
        
        return listaTickets;
    }

    public List<TicketSoporte> obtenerTicketsPorDni(String dni) {
        List<TicketSoporte> listaTickets = new ArrayList<>();
        String sql = "SELECT * FROM tickets WHERE dni = ? ORDER BY id ASC";
        
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement declaracion = conexion.prepareStatement(sql)) {
             
            declaracion.setString(1, dni);
            
            try (ResultSet resultado = declaracion.executeQuery()) {
                while (resultado.next()) {
                    TicketSoporte ticket = new TicketSoporte(
                        resultado.getLong("id"),
                        resultado.getString("dni"),
                        resultado.getString("nombre_completo"),
                        resultado.getString("telefono"),
                        resultado.getString("asunto"),
                        resultado.getString("descripcion_documentos"),
                        NivelUrgencia.valueOf(resultado.getString("nivel_urgencia")),
                        resultado.getString("usuario_creador")
                    );
                    ticket.setEstado(EstadoTicket.valueOf(resultado.getString("estado")));
                    ticket.setRespuestaSunat(resultado.getString("respuesta_sunat"));
                    ticket.setCampoACorregir(resultado.getString("campo_a_corregir"));
                    ticket.setFechaCreacion(resultado.getString("fecha_creacion"));
                    
                    listaTickets.add(ticket);
                }
            }
            
        } catch (SQLException e) {
            System.out.println("Error al buscar tickets por DNI: " + e.getMessage());
        }
        
        return listaTickets;
    }
}
