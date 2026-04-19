package tiquetera.datos;

public class TicketSoporte {

    private Long id;
    private String dni;
    private String nombreCompleto;
    private String telefono;
    private String asunto;
    private String descripcionDocumentos;

    private NivelUrgencia nivelUrgencia;
    private EstadoTicket estado;

    private String respuestaSunat;
    private String usuarioCreador;
    private String campoACorregir;
    private String fechaCreacion;

    public TicketSoporte() {}

    public TicketSoporte(Long id, String dni, String nombreCompleto,
                         String telefono, String asunto, String descripcionDocumentos,
                         NivelUrgencia nivelUrgencia, String usuarioCreador) {
        this.id = id;
        this.dni = dni;
        this.nombreCompleto = nombreCompleto;
        this.telefono = telefono;
        this.asunto = asunto;
        this.descripcionDocumentos = descripcionDocumentos;
        this.nivelUrgencia = nivelUrgencia;

        this.estado = EstadoTicket.ENVIADO;
        this.respuestaSunat = "Esperando revisión de soporte";
        this.usuarioCreador = usuarioCreador;
        this.campoACorregir = "NINGUNO";
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDni() {
        return dni;
    }

    public void setDni(String dni) {
        this.dni = dni;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getAsunto() {
        return asunto;
    }

    public void setAsunto(String asunto) {
        this.asunto = asunto;
    }

    public String getDescripcionDocumentos() {
        return descripcionDocumentos;
    }

    public void setDescripcionDocumentos(String descripcionDocumentos) {
        this.descripcionDocumentos = descripcionDocumentos;
    }

    public NivelUrgencia getNivelUrgencia() {
        return nivelUrgencia;
    }

    public void setNivelUrgencia(NivelUrgencia nivelUrgencia) {
        this.nivelUrgencia = nivelUrgencia;
    }

    public EstadoTicket getEstado() {
        return estado;
    }

    public void setEstado(EstadoTicket estado) {
        this.estado = estado;
    }

    public String getRespuestaSunat() {
        return respuestaSunat;
    }

    public void setRespuestaSunat(String respuestaSunat) {
        this.respuestaSunat = respuestaSunat;
    }

    public String getUsuarioCreador() {
        return usuarioCreador;
    }

    public void setUsuarioCreador(String usuarioCreador) {
        this.usuarioCreador = usuarioCreador;
    }

    public String getCampoACorregir() {
        return campoACorregir;
    }

    public void setCampoACorregir(String campoACorregir) {
        this.campoACorregir = campoACorregir;
    }

    public String getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(String fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }
}
