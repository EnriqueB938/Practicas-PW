package es.uco.pw.helloworld.model;
import java.time.LocalDate;

public class Adopcion {
    private Long id;
    private Animal animal;
    private Adoptante adoptante;
    private Administrativo administrativo;
    private LocalDate fechaAdopcion;
    private boolean activa;
    
    public Adopcion(Long id, Animal animal, Adoptante adoptante, Administrativo administrativo, LocalDate fechaAdopcion,
            boolean activa) {
        this.id = id;
        this.animal = animal;
        this.adoptante = adoptante;
        this.administrativo = administrativo;
        this.fechaAdopcion = fechaAdopcion;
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

    public Adoptante getAdoptante() {
        return adoptante;
    }

    public void setAdoptante(Adoptante adoptante) {
        this.adoptante = adoptante;
    }

    public Administrativo getAdministrativo() {
        return administrativo;
    }

    public void setAdministrativo(Administrativo administrativo) {
        this.administrativo = administrativo;
    }

    public LocalDate getFechaAdopcion() {
        return fechaAdopcion;
    }

    public void setFechaAdopcion(LocalDate fechaAdopcion) {
        this.fechaAdopcion = fechaAdopcion;
    }

    public boolean isActiva() {
        return activa;
    }

    public void setActiva(boolean activa) {
        this.activa = activa;
    }


}
