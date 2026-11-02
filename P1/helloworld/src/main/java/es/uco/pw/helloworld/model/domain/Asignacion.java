package es.uco.pw.helloworld.model.domain;

public class Asignacion {
    private Long solicitudId;
    private String dia;
    private Long monitorId;

    public Asignacion() 
    {
    }

    public Asignacion(Long solicitudId, String dia, Long monitorId) {
        this.solicitudId = solicitudId;
        this.dia = dia;
        this.monitorId = monitorId;
    }
    public Long getSolicitudId() {
        return solicitudId;
    }
    public void setSolicitudId(Long solicitudId) {
        this.solicitudId = solicitudId;
    }
    public String getDia() {
        return dia;
    }
    public void setDia(String dia) {
        this.dia = dia;
    }
    public Long getMonitorId() {
        return monitorId;
    }
    public void setMonitorId(Long monitorId) {
        this.monitorId = monitorId;
    }


}