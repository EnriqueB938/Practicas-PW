package es.uco.pw.helloworld.model.domain;
import java.util.List;

import es.uco.pw.helloworld.model.Monitor;
import es.uco.pw.helloworld.model.NivelEducativo;

public class SolicitudVisita {
    private Long id;
    private CentroEducativo centroEducativo;
    private String codigoCentro;
    private String nombre;
    private int numeroEstudiantes;
    private NivelEducativo nivelEducativo;
    private List<String> diasPreferibles;
    private Monitor monitorAsignado;

    public SolicitudVisita(){

    }

    public SolicitudVisita(Long id, CentroEducativo centroEducativo, String codigoCentro, String nombre,
            int numeroEstudiantes, NivelEducativo nivelEducativo, List<String> diasPreferibles,
            Monitor monitorAsignado) {
        this.id = id;
        this.centroEducativo = centroEducativo;
        this.codigoCentro = codigoCentro;
        this.nombre = nombre;
        this.numeroEstudiantes = numeroEstudiantes;
        this.nivelEducativo = nivelEducativo;
        this.diasPreferibles = diasPreferibles;
        this.monitorAsignado = monitorAsignado;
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

    public String getCodigoCentro() {
        return codigoCentro;
    }

    public void setCodigoCentro(String codigoCentro) {
        this.codigoCentro = codigoCentro;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public int getNumeroEstudiantes() {
        return numeroEstudiantes;
    }

    public void setNumeroEstudiantes(int numeroEstudiantes) {
        this.numeroEstudiantes = numeroEstudiantes;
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

    


}
