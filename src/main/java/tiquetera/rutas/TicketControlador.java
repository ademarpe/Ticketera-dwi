package tiquetera.rutas;

import tiquetera.peticiones.CorregirTicketRequest;
import tiquetera.peticiones.CrearTicketRequest;
import tiquetera.peticiones.EvaluarTicketRequest;
import tiquetera.datos.NivelUrgencia;
import tiquetera.datos.TicketSoporte;
import tiquetera.servicio.GestionTicketServicio;
import tiquetera.servicio.RevisionSunatServicio;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.List;

@Path("/tickets")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class TicketControlador {

    private GestionTicketServicio gestionTicketServicio = new GestionTicketServicio();
    private RevisionSunatServicio revisionSunatServicio = new RevisionSunatServicio();

    @GET
    @Path("/mis-tickets")
    public Response obtenerMisTickets(@QueryParam("usuario") String usuarioCreador) {
        if (usuarioCreador == null || usuarioCreador.trim().isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST)
                           .entity("{\"error\": \"Debe enviar el parámetro usuario\"}").build();
        }
        
        List<TicketSoporte> tickets = gestionTicketServicio.obtenerTicketsPorUsuario(usuarioCreador);
        
        return Response.ok(tickets).build();
    }

    @POST
    @Path("/crear")
    public Response crearTicket(CrearTicketRequest req) {
        
        String dni = req.dni.trim();
        if (!dni.matches("\\d{8}")) {
            return Response.status(Response.Status.BAD_REQUEST).entity("{\"error\": \"DNI invalido\"}").build();
        }

        String telefono = req.telefono.trim();
        if (!telefono.matches("^9\\d{8}")) {
            return Response.status(Response.Status.BAD_REQUEST).entity("{\"error\": \"Telefono invalido\"}").build();
        }
        
        String nombreFinal = capitalizarPalabras(req.nombreCompleto.trim());
        String asuntoFinal = req.asunto.trim().toUpperCase();
        String docsFinal = req.descripcionDocumentos.trim().toUpperCase();
        
        try {
            NivelUrgencia urgencia = NivelUrgencia.valueOf(req.urgencia.trim().toUpperCase());
            
            TicketSoporte nuevo = new TicketSoporte(null, dni, nombreFinal, telefono, asuntoFinal, docsFinal, urgencia, req.usuarioCreador);
            TicketSoporte guardado = gestionTicketServicio.crearYEnviarTicket(nuevo);
            
            if (guardado != null) {
                return Response.ok(guardado).build();
            } else {
                return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity("{\"error\": \"Error de Base de Datos\"}").build();
            }
            
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST).entity("{\"error\": \"Urgencia invalida\"}").build();
        }
    }

    @POST
    @Path("/corregir")
    public Response corregirTicket(CorregirTicketRequest req) {
        
        String campoMalo = req.campoACorregir.trim().toLowerCase();
        String nuevoValor = req.nuevoValor.trim();
        
        if (campoMalo.equals("telefono") && !nuevoValor.matches("^9\\d{8}")) {
            return Response.status(Response.Status.BAD_REQUEST).entity("{\"error\": \"Telefono invalido\"}").build();
        } else if (campoMalo.equals("dni") && !nuevoValor.matches("\\d{8}")) {
            return Response.status(Response.Status.BAD_REQUEST).entity("{\"error\": \"DNI invalido\"}").build();
        } else {
            if (campoMalo.equals("nombre_completo")) {
                nuevoValor = capitalizarPalabras(nuevoValor);
            } else if (campoMalo.equals("asunto") || campoMalo.equals("descripcion_documentos")) {
                nuevoValor = nuevoValor.toUpperCase();
            }
        }
        
        TicketSoporte corregido = gestionTicketServicio.corregirYReenviarTicket(req.idTicket, campoMalo, nuevoValor);
        
        if (corregido != null) {
            return Response.ok(corregido).build();
        } else {
            return Response.status(Response.Status.NOT_FOUND).entity("{\"error\": \"Ticket no encontrado\"}").build();
        }
    }

    @GET
    @Path("/todos")
    public Response obtenerTodosLosTickets() {
        List<TicketSoporte> tickets = gestionTicketServicio.obtenerTodosLosTickets();
        return Response.ok(tickets).build();
    }

    @GET
    @Path("/buscar-dni")
    public Response buscarTicketsPorDni(@QueryParam("dni") String dni) {
        if (dni == null || dni.trim().isEmpty() || !dni.matches("\\d{8}")) {
            return Response.status(Response.Status.BAD_REQUEST)
                           .entity("{\"error\": \"Debe enviar un DNI válido de 8 dígitos\"}").build();
        }
        
        List<TicketSoporte> tickets = gestionTicketServicio.obtenerTicketsPorDni(dni.trim());
        return Response.ok(tickets).build();
    }

    @POST
    @Path("/evaluar")
    public Response evaluarTicket(EvaluarTicketRequest req) {
        
        String accion = req.accion.trim().toUpperCase();
        
        if (accion.equals("APROBAR")) {
            revisionSunatServicio.aprobarTicket(req.idTicket, req.mensaje);
            return Response.ok("{\"mensaje\": \"Ticket Aprobado exitosamente\"}").build();
            
        } else if (accion.equals("RECHAZAR")) {
            if (req.campoMalo == null || req.campoMalo.trim().isEmpty()) {
                return Response.status(Response.Status.BAD_REQUEST).entity("{\"error\": \"Debe enviar el campo a corregir\"}").build();
            }
            revisionSunatServicio.observarTicket(req.idTicket, req.mensaje, req.campoMalo.trim().toLowerCase());
            return Response.ok("{\"mensaje\": \"Ticket Rechazado y devuelto\"}").build();
            
        } else {
            return Response.status(Response.Status.BAD_REQUEST).entity("{\"error\": \"Acción no valida\"}").build();
        }
    }

    private static String capitalizarPalabras(String texto) {
        if (texto == null || texto.isEmpty()) return "";
        String[] palabras = texto.toLowerCase().split("\\s+");
        StringBuilder resultado = new StringBuilder();
        for (String palabra : palabras) {
            if (!palabra.isEmpty()) {
                resultado.append(Character.toUpperCase(palabra.charAt(0)))
                         .append(palabra.substring(1)).append(" ");
            }
        }
        return resultado.toString().trim();
    }
}
