package es.uco.pw.helloworld.model.domain.api;

/**
 * Objeto de transferencia de datos (DTO) que representa un centro educativo
 * en las operaciones de la API REST de visitas escolares.
 */
public class CentroEducativoApiDTO {

    private String codigo;
    private String nombre;
    private String direccion;
    private String profesorNombre;
    private String profesorApellidos;
    private String profesorEmail;

    /**
     * Constructor por defecto requerido para la deserialización JSON.
     */
    public CentroEducativoApiDTO() {
    }

    /**
     * Constructor parametrizado para inicializar todos los datos del centro educativo.
     *
     * @param codigo            Código identificador único del centro (máximo 8 caracteres).
     * @param nombre            Nombre oficial del centro educativo.
     * @param direccion         Dirección postal del centro.
     * @param profesorNombre    Nombre del profesor responsable.
     * @param profesorApellidos Apellidos del profesor responsable.
     * @param profesorEmail     Correo electrónico de contacto del profesor.
     */
    public CentroEducativoApiDTO(String codigo, String nombre, String direccion,
            String profesorNombre, String profesorApellidos, String profesorEmail) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.direccion = direccion;
        this.profesorNombre = profesorNombre;
        this.profesorApellidos = profesorApellidos;
        this.profesorEmail = profesorEmail;
    }

    /** @return Código identificador del centro educativo. */
    public String getCodigo() {
        return codigo;
    }

    /** @param codigo Código identificador del centro educativo. */
    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    /** @return Nombre del centro educativo. */
    public String getNombre() {
        return nombre;
    }

    /** @param nombre Nombre del centro educativo. */
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    /** @return Dirección postal del centro. */
    public String getDireccion() {
        return direccion;
    }

    /** @param direccion Dirección postal del centro. */
    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    /** @return Nombre del profesor responsable. */
    public String getProfesorNombre() {
        return profesorNombre;
    }

    /** @param profesorNombre Nombre del profesor responsable. */
    public void setProfesorNombre(String profesorNombre) {
        this.profesorNombre = profesorNombre;
    }

    /** @return Apellidos del profesor responsable. */
    public String getProfesorApellidos() {
        return profesorApellidos;
    }

    /** @param profesorApellidos Apellidos del profesor responsable. */
    public void setProfesorApellidos(String profesorApellidos) {
        this.profesorApellidos = profesorApellidos;
    }

    /** @return Correo electrónico del profesor responsable. */
    public String getProfesorEmail() {
        return profesorEmail;
    }

    /** @param profesorEmail Correo electrónico del profesor responsable. */
    public void setProfesorEmail(String profesorEmail) {
        this.profesorEmail = profesorEmail;
    }

    @Override
    public String toString() {
        return "CentroEducativoApiDTO [codigo=" + codigo + ", nombre=" + nombre + ", direccion=" + direccion
                + ", profesor=" + profesorNombre + " " + profesorApellidos + ", email=" + profesorEmail + "]";
    }
}