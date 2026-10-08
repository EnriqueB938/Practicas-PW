package es.uco.pw.helloworld.model;
import java.time.LocalDate;

public class IngresoHospital {
    private Long id;
    private Animal animal;
    private Veterinario veterinario;
    private LocalDate fechaLlegada;
    private LocalDate fechaSalidad;
    private String medicacion;
    
    public IngresoHospital(Long id, Animal animal, Veterinario veterinario, LocalDate fechaLlegada,
            LocalDate fechaSalidad, String medicacion) {
        this.id = id;
        this.animal = animal;
        this.veterinario = veterinario;
        this.fechaLlegada = fechaLlegada;
        this.fechaSalidad = fechaSalidad;
        this.medicacion = medicacion;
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

    public Veterinario getVeterinario() {
        return veterinario;
    }

    public void setVeterinario(Veterinario veterinario) {
        this.veterinario = veterinario;
    }

    public LocalDate getFechaLlegada() {
        return fechaLlegada;
    }

    public void setFechaLlegada(LocalDate fechaLlegada) {
        this.fechaLlegada = fechaLlegada;
    }

    public LocalDate getFechaSalidad() {
        return fechaSalidad;
    }

    public void setFechaSalidad(LocalDate fechaSalidad) {
        this.fechaSalidad = fechaSalidad;
    }

    public String getMedicacion() {
        return medicacion;
    }

    public void setMedicacion(String medicacion) {
        this.medicacion = medicacion;
    }

    
}
