package tiquetera.datos;

public class UsuarioLogueado {

    private String nombreUsuario;
    private String rol;

    public UsuarioLogueado() {}

    public UsuarioLogueado(String nombreUsuario, String rol) {
        this.nombreUsuario = nombreUsuario;
        this.rol = rol;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public String getRol() {
        return rol;
    }

    public boolean esUsuarioNormal() {
        return "USUARIO".equals(this.rol);
    }

    public boolean esSoporte() {
        return "SOPORTE".equals(this.rol);
    }
}
