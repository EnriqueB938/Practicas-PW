package es.uco.pw.helloworld.model.domain;
import java.time.LocalDate;

import es.uco.pw.helloworld.model.EstadoSalud;
import es.uco.pw.helloworld.model.Veterinario;

public class Animal {
    private Long id;
    private String codigoRegistro;
    private String especie;
    private String raza;
    private String nombre;
    private int edad;
    private EstadoSalud estadoSalud;
    private LocalDate fechaFallecimiento;
    private Recinto recinto;
    private Veterinario veterinario;

    public Animal()
    {
        
    }
    
    public Animal(Long id, String codigoRegistro, String especie, String raza, String nombre, int edad,
            EstadoSalud estadoSalud, LocalDate fechaFallecimiento, Recinto recinto, Veterinario veterinario) {
        this.id = id;
        this.codigoRegistro = codigoRegistro;
        this.especie = especie;
        this.raza = raza;
        this.nombre = nombre;
        this.edad = edad;
        this.estadoSalud = estadoSalud;
        this.fechaFallecimiento = fechaFallecimiento;
        this.recinto = recinto;
        this.veterinario = veterinario;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public int getEdad() {
        return edad;
    }

    public void setEdad(int edad) {
        this.edad = edad;
    }

    public EstadoSalud getEstadoSalud() {
        return estadoSalud;
    }

    public void setEstadoSalud(EstadoSalud estadoSalud) {
        this.estadoSalud = estadoSalud;
    }

    public LocalDate getFechaFallecimiento() {
        return fechaFallecimiento;
    }

    public void setFechaFallecimiento(LocalDate fechaFallecimiento) {
        this.fechaFallecimiento = fechaFallecimiento;
    }

    public Recinto getRecinto() {
        return recinto;
    }

    public void setRecinto(Recinto recinto) {
        this.recinto = recinto;
    }

    public Veterinario getVeterinario() {
        return veterinario;
    }

    public void setVeterinario(Veterinario veterinario) {
        this.veterinario = veterinario;
    }

}
