package es.uco.pw.helloworld.model.domain;

public class CentroEducativo {
    private Long id;
    private String codigoCentro;
    private String nombre;
    private String direccion;
    private String nombreProfesor;
    private String apellidosProfesor;
    private String emailProfesor;

    public CentroEducativo(){
        
    }

    public CentroEducativo(Long id, String codigoCentro, String nombre, String direccion, String nombreProfesor,
            String apellidosProfesor, String emailProfesor) {
        this.id = id;
        this.codigoCentro = codigoCentro;
        this.nombre = nombre;
        this.direccion = direccion;
        this.nombreProfesor = nombreProfesor;
        this.apellidosProfesor = apellidosProfesor;
        this.emailProfesor = emailProfesor;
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
    public String getNombre() {
        return nombre;
    }
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
    public String getDireccion() {
        return direccion;
    }
    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }
    public String getNombreProfesor() {
        return nombreProfesor;
    }
    public void setNombreProfesor(String nombreProfesor) {
        this.nombreProfesor = nombreProfesor;
    }
    public String getApellidosProfesor() {
        return apellidosProfesor;
    }
    public void setApellidosProfesor(String apellidosProfesor) {
        this.apellidosProfesor = apellidosProfesor;
    }
    public String getEmailProfesor() {
        return emailProfesor;
    }
    public void setEmailProfesor(String emailProfesor) {
        this.emailProfesor = emailProfesor;
    }


}
