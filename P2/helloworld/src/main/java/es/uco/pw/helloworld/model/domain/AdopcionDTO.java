package es.uco.pw.helloworld.model.domain;

import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * Objeto de transferencia que representa los datos de una adopcion, su adoptante y el animal asociado.
 */
public class AdopcionDTO {
    
    // --- Campos del formulario de Alta (Datos del adoptante y animal) ---
    private String dniAdoptante;
    private String nombre;
    private String apellidos;
    private String direccion;
    
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate fechaNacimiento;
    
    private String telefono;
    private String codigoAnimal;

    // --- Campos extra para mostrar en la tabla de Listado ---
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate fecha; // Fecha de adopción
    private String nombreAnimal;
    private String especie;
    private String estado;

    // Constructor vacío (Obligatorio para Spring MVC)
    /**
     * Construye un DTO de adopcion vacio.
     */
    public AdopcionDTO() {
    }

    // Getters y Setters
    /**
     * Obtiene el DNI del adoptante.
     * @return DNI del adoptante.
     */
    public String getDniAdoptante() {
        return dniAdoptante;
    }

    /**
     * Establece el DNI del adoptante.
     * @param dniAdoptante DNI del adoptante.
     */
    public void setDniAdoptante(String dniAdoptante) {
        this.dniAdoptante = dniAdoptante;
    }

    /**
     * Obtiene el nombre del adoptante.
     * @return nombre del adoptante.
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * Establece el nombre del adoptante.
     * @param nombre nombre del adoptante.
     */
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    /**
     * Obtiene los apellidos del adoptante.
     * @return apellidos del adoptante.
     */
    public String getApellidos() {
        return apellidos;
    }

    /**
     * Establece los apellidos del adoptante.
     * @param apellidos apellidos del adoptante.
     */
    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    /**
     * Obtiene la direccion del adoptante.
     * @return direccion del adoptante.
     */
    public String getDireccion() {
        return direccion;
    }

    /**
     * Establece la direccion del adoptante.
     * @param direccion direccion del adoptante.
     */
    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    /**
     * Obtiene la fecha de nacimiento del adoptante.
     * @return fecha de nacimiento.
     */
    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    /**
     * Establece la fecha de nacimiento del adoptante.
     * @param fechaNacimiento fecha de nacimiento.
     */
    public void setFechaNacimiento(LocalDate fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }

    /**
     * Obtiene el telefono del adoptante.
     * @return telefono del adoptante.
     */
    public String getTelefono() {
        return telefono;
    }

    /**
     * Establece el telefono del adoptante.
     * @param telefono telefono del adoptante.
     */
    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    /**
     * Obtiene el codigo de registro del animal.
     * @return codigo de registro del animal.
     */
    public String getCodigoAnimal() {
        return codigoAnimal;
    }

    /**
     * Establece el codigo del animal.
     * @param codigoAnimal codigo de registro del animal.
     */
    public void setCodigoAnimal(String codigoAnimal) {
        this.codigoAnimal = codigoAnimal;
    }

    /**
     * Obtiene la fecha de la adopcion.
     * @return fecha de la adopcion.
     */
    public LocalDate getFecha() {
        return fecha;
    }

    /**
     * Establece la fecha de la adopcion.
     * @param fecha fecha de la adopcion.
     */
    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    /**
     * Obtiene el nombre del animal.
     * @return nombre del animal.
     */
    public String getNombreAnimal() {
        return nombreAnimal;
    }

    /**
     * Establece el nombre del animal.
     * @param nombreAnimal nombre del animal.
     */
    public void setNombreAnimal(String nombreAnimal) {
        this.nombreAnimal = nombreAnimal;
    }

    /**
     * Obtiene la especie del animal.
     * @return especie del animal.
     */
    public String getEspecie() {
        return especie;
    }

    /**
     * Establece la especie del animal.
     * @param especie especie del animal.
     */
    public void setEspecie(String especie) {
        this.especie = especie;
    }

    /**
     * Obtiene el estado de la adopcion.
     * @return estado de la adopcion.
     */
    public String getEstado() {
        return estado;
    }

    /**
     * Establece el estado de la adopcion.
     * @param estado estado de la adopcion.
     */
    public void setEstado(String estado) {
        this.estado = estado;
    }
}