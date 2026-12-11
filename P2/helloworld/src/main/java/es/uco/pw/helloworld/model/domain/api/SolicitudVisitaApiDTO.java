package es.uco.pw.helloworld.model.domain.api;

import java.util.ArrayList;
import java.util.List;

/**
 * Objeto de transferencia de datos (DTO) que representa una solicitud de visita escolar
 * junto con sus días preferibles y, en caso de estar asignada, los datos del monitor.
 */
public class SolicitudVisitaApiDTO {

    private Long id;
    private String codigoCentro;
    private String nombreCentro;
    private Integer numeroEstudiantes;
    private String nivelEducativo;
    private String estado;
    private List<String> diasPreferibles;
    private Long monitorId;
    private String nombreMonitor;
    private String diaAsignado;

    /**
     * Constructor por defecto que inicializa la lista de días preferibles vacía.
     */
    public SolicitudVisitaApiDTO() {
        this.diasPreferibles = new ArrayList<>();
    }

    /**
     * Constructor para crear una nueva solicitud de visita desde el cliente REST.
     *
     * @param codigoCentro      Código del centro educativo registrado que solicita la visita.
     * @param numeroEstudiantes Número de alumnos asistentes.
     * @param nivelEducativo    Nivel educativo del grupo (ej. PRIMARIA, ESO).
     * @param diasPreferibles   Lista de días de la semana preferidos (LUNES a VIERNES).
     */
    public SolicitudVisitaApiDTO(String codigoCentro, Integer numeroEstudiantes,
            String nivelEducativo, List<String> diasPreferibles) {
        this.codigoCentro = codigoCentro;
        this.numeroEstudiantes = numeroEstudiantes;
        this.nivelEducativo = nivelEducativo;
        this.diasPreferibles = diasPreferibles != null ? diasPreferibles : new ArrayList<>();
    }

    /** @return Identificador único de la solicitud. */
    public Long getId() {
        return id;
    }

    /** @param id Identificador único de la solicitud. */
    public void setId(Long id) {
        this.id = id;
    }

    /** @return Código del centro educativo solicitante. */
    public String getCodigoCentro() {
        return codigoCentro;
    }

    /** @param codigoCentro Código del centro educativo solicitante. */
    public void setCodigoCentro(String codigoCentro) {
        this.codigoCentro = codigoCentro;
    }

    /** @return Nombre del centro educativo solicitante. */
    public String getNombreCentro() {
        return nombreCentro;
    }

    /** @param nombreCentro Nombre del centro educativo solicitante. */
    public void setNombreCentro(String nombreCentro) {
        this.nombreCentro = nombreCentro;
    }

    /** @return Número de estudiantes previstos para la visita. */
    public Integer getNumeroEstudiantes() {
        return numeroEstudiantes;
    }

    /** @param numeroEstudiantes Número de estudiantes previstos para la visita. */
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

    /** @return Estado actual de la solicitud (PENDIENTE, ACEPTADA, etc.). */
    public String getEstado() {
        return estado;
    }

    /** @param estado Estado actual de la solicitud. */
    public void setEstado(String estado) {
        this.estado = estado;
    }

    /** @return Lista de días preferibles seleccionados por el centro. */
    public List<String> getDiasPreferibles() {
        return diasPreferibles;
    }

    /** @param diasPreferibles Lista de días preferibles seleccionados por el centro. */
    public void setDiasPreferibles(List<String> diasPreferibles) {
        this.diasPreferibles = diasPreferibles;
    }

    /** @return Identificador del monitor asignado, o null si aún no tiene. */
    public Long getMonitorId() {
        return monitorId;
    }

    /** @param monitorId Identificador del monitor asignado. */
    public void setMonitorId(Long monitorId) {
        this.monitorId = monitorId;
    }

    /** @return Nombre completo del monitor asignado, o null si no está asignada. */
    public String getNombreMonitor() {
        return nombreMonitor;
    }

    /** @param nombreMonitor Nombre completo del monitor asignado. */
    public void setNombreMonitor(String nombreMonitor) {
        this.nombreMonitor = nombreMonitor;
    }

    /** @return Día de la semana finalmente asignado a la visita. */
    public String getDiaAsignado() {
        return diaAsignado;
    }

    /** @param diaAsignado Día de la semana finalmente asignado a la visita. */
    public void setDiaAsignado(String diaAsignado) {
        this.diaAsignado = diaAsignado;
    }

    @Override
    public String toString() {
        return "SolicitudVisitaApiDTO [id=" + id + ", codigoCentro=" + codigoCentro + ", nombreCentro=" + nombreCentro
                + ", numeroEstudiantes=" + numeroEstudiantes + ", nivelEducativo=" + nivelEducativo
                + ", estado=" + estado + ", diasPreferibles=" + diasPreferibles
                + ", monitorId=" + monitorId + ", nombreMonitor=" + nombreMonitor + ", diaAsignado=" + diaAsignado + "]";
    }
}