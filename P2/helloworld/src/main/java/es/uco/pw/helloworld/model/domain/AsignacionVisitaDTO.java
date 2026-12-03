package es.uco.pw.helloworld.model.domain;

public class AsignacionVisitaDTO 
{
    private Long id;
    private Long solicitudId;
    private Long monitorId;
    private String nombreMonitor;
    private String diaAsignado;
    private String estado;

    public AsignacionVisitaDTO() 
    {
        
    }

    public AsignacionVisitaDTO(Long id, Long solicitudId, Long monitorId, String nombreMonitor, String diaAsignado,
            String estado) {
        this.id = id;
        this.solicitudId = solicitudId;
        this.monitorId = monitorId;
        this.nombreMonitor = nombreMonitor;
        this.diaAsignado = diaAsignado;
        this.estado = estado;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getSolicitudId() {
        return solicitudId;
    }

    public void setSolicitudId(Long solicitudId) {
        this.solicitudId = solicitudId;
    }

    public Long getMonitorId() {
        return monitorId;
    }

    public void setMonitorId(Long monitorId) {
        this.monitorId = monitorId;
    }

    public String getNombreMonitor() {
        return nombreMonitor;
    }

    public void setNombreMonitor(String nombreMonitor) {
        this.nombreMonitor = nombreMonitor;
    }

    public String getDiaAsignado() {
        return diaAsignado;
    }

    public void setDiaAsignado(String diaAsignado) {
        this.diaAsignado = diaAsignado;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }


}