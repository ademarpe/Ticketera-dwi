package tiquetera.rutas;

import tiquetera.peticiones.LoginRequest;
import tiquetera.peticiones.RegistroRequest;
import tiquetera.datos.UsuarioLogueado;
import tiquetera.servicio.AutenticacionServicio;

import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

@Path("/auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AuthControlador {

    private AutenticacionServicio authServicio = new AutenticacionServicio();

    @POST
    @Path("/login")
    public Response login(LoginRequest req) {
        
        String user = req.usuario.trim().toLowerCase();
        
        UsuarioLogueado usuario = authServicio.iniciarSesion(user, req.password);
        
        if (usuario != null) {
            return Response.ok(usuario).build();
        } else {
            return Response.status(Response.Status.UNAUTHORIZED)
                           .entity("{\"error\": \"Credenciales incorrectas o cuenta en revisión\"}")
                           .build();
        }
    }

    @POST
    @Path("/registro")
    public Response registro(RegistroRequest req) {
        
        String user = req.usuario.trim().toLowerCase();
        String rol = req.rol.trim().toUpperCase();
        
        if (!rol.equals("USUARIO") && !rol.equals("SOPORTE")) {
            return Response.status(Response.Status.BAD_REQUEST)
                           .entity("{\"error\": \"El rol debe ser USUARIO o SOPORTE\"}")
                           .build();
        }
        
        boolean exito = authServicio.registrarUsuario(user, req.password, rol);
        
        if (exito) {
            return Response.ok("{\"mensaje\": \"Registro exitoso. Espera la aprobacion de un administrador.\"}").build();
        } else {
            return Response.status(Response.Status.BAD_REQUEST)
                           .entity("{\"error\": \"El usuario ya existe o hubo un error.\"}")
                           .build();
        }
    }
}
