package es.uco.pw.helloworld.model;
import java.util.List;

public class SolicitudVisita {
    private Long id;
    private CentroEducativo centroEducativo;
    private int numeroAlumnos;
    private NivelEducativo nivelEducativo;
    private List<String> diasPreferibles;
    private Monitor monitorAsignado;
    private boolean finalizado;
    
    public SolicitudVisita(Long id, CentroEducativo centroEducativo, int numeroAlumnos, NivelEducativo nivelEducativo,
            List<String> diasPreferibles, Monitor monitorAsignado, boolean finalizado) {
        this.id = id;
        this.centroEducativo = centroEducativo;
        this.numeroAlumnos = numeroAlumnos;
        this.nivelEducativo = nivelEducativo;
        this.diasPreferibles = diasPreferibles;
        this.monitorAsignado = monitorAsignado;
        this.finalizado = finalizado;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public CentroEducativo getCentroEducativo() {
        return centroEducativo;
    }

    public void setCentroEducativo(CentroEducativo centroEducativo) {
        this.centroEducativo = centroEducativo;
    }

    public int getNumeroAlumnos() {
        return numeroAlumnos;
    }

    public void setNumeroAlumnos(int numeroAlumnos) {
        this.numeroAlumnos = numeroAlumnos;
    }

    public NivelEducativo getNivelEducativo() {
        return nivelEducativo;
    }

    public void setNivelEducativo(NivelEducativo nivelEducativo) {
        this.nivelEducativo = nivelEducativo;
    }

    public List<String> getDiasPreferibles() {
        return diasPreferibles;
    }

    public void setDiasPreferibles(List<String> diasPreferibles) {
        this.diasPreferibles = diasPreferibles;
    }

    public Monitor getMonitorAsignado() {
        return monitorAsignado;
    }

    public void setMonitorAsignado(Monitor monitorAsignado) {
        this.monitorAsignado = monitorAsignado;
    }

    public boolean isFinalizado() {
        return finalizado;
    }

    public void setFinalizado(boolean finalizado) {
        this.finalizado = finalizado;
    }

    
}
