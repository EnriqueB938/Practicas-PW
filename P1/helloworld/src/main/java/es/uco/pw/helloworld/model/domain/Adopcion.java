package es.uco.pw.helloworld.model.domain;
import java.time.LocalDate;

import es.uco.pw.helloworld.model.Administrativo;
import es.uco.pw.helloworld.model.Adoptante;

public class Adopcion {
    private Long id;
    private Animal animal;
    private String nombreAnimal;
    private Adoptante adoptante;
    private String especie;
    private Administrativo administrativo;
    private LocalDate fecha;
    private boolean activa;
    
    public Adopcion(){
        
    }

    public Adopcion(Long id, Animal animal, String nombreAnimal, Adoptante adoptante, String especie,
            Administrativo administrativo, LocalDate fecha, boolean activa) {
        this.id = id;
        this.animal = animal;
        this.nombreAnimal = nombreAnimal;
        this.adoptante = adoptante;
        this.especie = especie;
        this.administrativo = administrativo;
        this.fecha = fecha;
        this.activa = activa;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Animal getAnimal() {
        return animal;
    }

    public void setAnimal(Animal animal) {
        this.animal = animal;
    }

    public String getNombreAnimal() {
        return nombreAnimal;
    }

    public void setNombreAnimal(String nombreAnimal) {
        this.nombreAnimal = nombreAnimal;
    }

    public Adoptante getAdoptante() {
        return adoptante;
    }

    public void setAdoptante(Adoptante adoptante) {
        this.adoptante = adoptante;
    }

    public String getEspecie() {
        return especie;
    }

    public void setEspecie(String especie) {
        this.especie = especie;
    }

    public Administrativo getAdministrativo() {
        return administrativo;
    }

    public void setAdministrativo(Administrativo administrativo) {
        this.administrativo = administrativo;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public boolean isActiva() {
        return activa;
    }

    public void setActiva(boolean activa) {
        this.activa = activa;
    }
}
