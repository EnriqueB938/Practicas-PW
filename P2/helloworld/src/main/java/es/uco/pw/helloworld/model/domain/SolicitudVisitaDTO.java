package es.uco.pw.helloworld.model.domain;
import java.util.List;

public class SolicitudVisitaDTO 
{
    private Long id;
    private String codigoCentro;
    private String nombreCentro;
    private Integer numeroEstudiantes;
    private String nivelEducativo;
    private List<String> diasPreferidos;
    private String estado; 

    public SolicitudVisitaDTO() 
    {

    }

    public SolicitudVisitaDTO(Long id, String codigoCentro, String nombreCentro, Integer numeroEstudiantes,
            String nivelEducativo, List<String> diasPreferidos, String estado) {
        this.id = id;
        this.codigoCentro = codigoCentro;
        this.nombreCentro = nombreCentro;
        this.numeroEstudiantes = numeroEstudiantes;
        this.nivelEducativo = nivelEducativo;
        this.diasPreferidos = diasPreferidos;
        this.estado = estado;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCodigoCentro() {
        return codigoCentro;
    }

    public void setCodigoCentro(String codigoCentro) {
        this.codigoCentro = codigoCentro;
    }

    public String getNombreCentro() {
        return nombreCentro;
    }

    public void setNombreCentro(String nombreCentro) {
        this.nombreCentro = nombreCentro;
    }

    public Integer getNumeroEstudiantes() {
        return numeroEstudiantes;
    }

    public void setNumeroEstudiantes(Integer numeroEstudiantes) {
        this.numeroEstudiantes = numeroEstudiantes;
    }

    public String getNivelEducativo() {
        return nivelEducativo;
    }

    public void setNivelEducativo(String nivelEducativo) {
        this.nivelEducativo = nivelEducativo;
    }

    public List<String> getDiasPreferidos() {
        return diasPreferidos;
    }

    public void setDiasPreferidos(List<String> diasPreferidos) {
        this.diasPreferidos = diasPreferidos;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }


}