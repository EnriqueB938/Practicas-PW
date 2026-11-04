package es.uco.pw.helloworld.model.domain;
import java.time.LocalDate;

public class Trabajador {
    private Long id;
    private String nombre;
    private String apellidos;
    private String dni;
    private String categoria;
    private String numeroColegiado;
    private LocalDate fechaNacimiento;
    private String direccion;
    private LocalDate fechaAlta;

    public Trabajador(){

    }

    public Trabajador(Long id, String nombre, String apellidos, String dni, String categoria, String numeroColegiado,
            LocalDate fechaNacimiento, String direccion, LocalDate fechaAlta) {
        this.id = id;
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.dni = dni;
        this.categoria = categoria;
        this.numeroColegiado = numeroColegiado;
        this.fechaNacimiento = fechaNacimiento;
        this.direccion = direccion;
        this.fechaAlta = fechaAlta;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public String getDni() {
        return dni;
    }

    public void setDni(String dni) {
        this.dni = dni;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public String getNumeroColegiado() {
        return numeroColegiado;
    }

    public void setNumeroColegiado(String numeroColegiado) {
        this.numeroColegiado = numeroColegiado;
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public void setFechaNacimiento(LocalDate fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public LocalDate getFechaAlta() {
        return fechaAlta;
    }

    public void setFechaAlta(LocalDate fechaAlta) {
        this.fechaAlta = fechaAlta;
    }
    
    
}
