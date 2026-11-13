package es.uco.pw.helloworld.model.domain;

public class AnimalDTO 
{
    private String codigoRegistro;
    private String especie;
    private String raza;
    private String nombre;
    private Integer edad;
    private String estadoSalud;
    private String medicacion; 
    private String recintoId;

    public AnimalDTO() 
    {

    }

    public AnimalDTO(String codigoRegistro, String especie, String raza, String nombre, Integer edad,
            String estadoSalud, String medicacion, String recintoId) {
        this.codigoRegistro = codigoRegistro;
        this.especie = especie;
        this.raza = raza;
        this.nombre = nombre;
        this.edad = edad;
        this.estadoSalud = estadoSalud;
        this.medicacion = medicacion;
        this.recintoId = recintoId;
    }

    public String getCodigoRegistro() {
        return codigoRegistro;
    }

    public void setCodigoRegistro(String codigoRegistro) {
        this.codigoRegistro = codigoRegistro;
    }

    public String getEspecie() {
        return especie;
    }

    public void setEspecie(String especie) {
        this.especie = especie;
    }

    public String getRaza() {
        return raza;
    }

    public void setRaza(String raza) {
        this.raza = raza;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Integer getEdad() {
        return edad;
    }

    public void setEdad(Integer edad) {
        this.edad = edad;
    }

    public String getEstadoSalud() {
        return estadoSalud;
    }

    public void setEstadoSalud(String estadoSalud) {
        this.estadoSalud = estadoSalud;
    }

    public String getMedicacion() {
        return medicacion;
    }

    public void setMedicacion(String medicacion) {
        this.medicacion = medicacion;
    }

    public String getRecintoId() {
        return recintoId;
    }

    public void setRecintoId(String recintoId) {
        this.recintoId = recintoId;
    }


}