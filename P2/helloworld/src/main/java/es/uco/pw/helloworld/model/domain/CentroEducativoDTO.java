package es.uco.pw.helloworld.model.domain;

public class CentroEducativoDTO {
    private String codigo; // 8 caracteres
    private String nombre;
    private String direccion;
    private String profesorNombre;
    private String profesorApellidos;
    private String profesorEmail;

    public CentroEducativoDTO() 
    {

    }

    public CentroEducativoDTO(String codigo, String nombre, String direccion, String profesorNombre,
            String profesorApellidos, String profesorEmail) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.direccion = direccion;
        this.profesorNombre = profesorNombre;
        this.profesorApellidos = profesorApellidos;
        this.profesorEmail = profesorEmail;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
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

    public String getProfesorNombre() {
        return profesorNombre;
    }

    public void setProfesorNombre(String profesorNombre) {
        this.profesorNombre = profesorNombre;
    }

    public String getProfesorApellidos() {
        return profesorApellidos;
    }

    public void setProfesorApellidos(String profesorApellidos) {
        this.profesorApellidos = profesorApellidos;
    }

    public String getProfesorEmail() {
        return profesorEmail;
    }

    public void setProfesorEmail(String profesorEmail) {
        this.profesorEmail = profesorEmail;
    }

    
}
