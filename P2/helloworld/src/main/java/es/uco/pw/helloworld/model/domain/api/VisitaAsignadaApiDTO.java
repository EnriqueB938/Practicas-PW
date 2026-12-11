package es.uco.pw.helloworld.model.domain.api;

/**
 * Objeto de transferencia de datos (DTO) que representa una visita escolar
 * asignada a un monitor específico.
 */
public class VisitaAsignadaApiDTO {

    private Long id;
    private Long solicitudId;
    private String codigoCentro;
    private String nombreCentro;
    private Integer numeroEstudiantes;
    private String nivelEducativo;
    private Long monitorId;
    private String nombreMonitor;
    private String diaAsignado;
    private String estado;

    /**
     * Constructor por defecto requerido para la serialización y deserialización JSON.
     */
    public VisitaAsignadaApiDTO() {
    }

    /** @return Identificador único de la asignación de visita. */
    public Long getId() {
        return id;
    }

    /** @param id Identificador único de la asignación de visita. */
    public void setId(Long id) {
        this.id = id;
    }

    /** @return Identificador de la solicitud de visita asociada. */
    public Long getSolicitudId() {
        return solicitudId;
    }

    /** @param solicitudId Identificador de la solicitud de visita asociada. */
    public void setSolicitudId(Long solicitudId) {
        this.solicitudId = solicitudId;
    }

    /** @return Código del centro educativo visitante. */
    public String getCodigoCentro() {
        return codigoCentro;
    }

    /** @param codigoCentro Código del centro educativo visitante. */
    public void setCodigoCentro(String codigoCentro) {
        this.codigoCentro = codigoCentro;
    }

    /** @return Nombre del centro educativo visitante. */
    public String getNombreCentro() {
        return nombreCentro;
    }

    /** @param nombreCentro Nombre del centro educativo visitante. */
    public void setNombreCentro(String nombreCentro) {
        this.nombreCentro = nombreCentro;
    }

    /** @return Número de estudiantes del grupo visitante. */
    public Integer getNumeroEstudiantes() {
        return numeroEstudiantes;
    }

    /** @param numeroEstudiantes Número de estudiantes del grupo visitante. */
    public void setNumeroEstudiantes(Integer numeroEstudiantes) {
        this.numeroEstudiantes = numeroEstudiantes;
    }

    /** @return Nivel educativo del grupo visitante. */
    public String getNivelEducativo() {
        return nivelEducativo;
    }

    /** @param nivelEducativo Nivel educativo del grupo visitante. */
    public void setNivelEducativo(String nivelEducativo) {
        this.nivelEducativo = nivelEducativo;
    }

    /** @return Identificador del monitor responsable. */
    public Long getMonitorId() {
        return monitorId;
    }

    /** @param monitorId Identificador del monitor responsable. */
    public void setMonitorId(Long monitorId) {
        this.monitorId = monitorId;
    }

    /** @return Nombre completo del monitor responsable. */
    public String getNombreMonitor() {
        return nombreMonitor;
    }

    /** @param nombreMonitor Nombre completo del monitor responsable. */
    public void setNombreMonitor(String nombreMonitor) {
        this.nombreMonitor = nombreMonitor;
    }

    /** @return Día de la semana asignado para la visita. */
    public String getDiaAsignado() {
        return diaAsignado;
    }

    /** @param diaAsignado Día de la semana asignado para la visita. */
    public void setDiaAsignado(String diaAsignado) {
        this.diaAsignado = diaAsignado;
    }

    /** @return Estado de la visita asignada (ACTIVA, FINALIZADA). */
    public String getEstado() {
        return estado;
    }

    /** @param estado Estado de la visita asignada. */
    public void setEstado(String estado) {
        this.estado = estado;
    }

    @Override
    public String toString() {
        return "VisitaAsignadaApiDTO [id=" + id + ", solicitudId=" + solicitudId + ", codigoCentro=" + codigoCentro
                + ", nombreCentro=" + nombreCentro + ", numeroEstudiantes=" + numeroEstudiantes
                + ", nivelEducativo=" + nivelEducativo + ", monitorId=" + monitorId
                + ", nombreMonitor=" + nombreMonitor + ", diaAsignado=" + diaAsignado + ", estado=" + estado + "]";
    }
}