package es.uco.pw.helloworld.model;
import java.time.LocalDate;

public class IngresoHospital {
    private Long id;
    private Animal animal;
    private LocalDate fechaLlegada;
    private LocalDate fechaSalida;
    private String medicacion;
    
    public IngresoHospital(Long id, Animal animal, LocalDate fechaLlegada, LocalDate fechaSalida, String medicacion) {
        this.id = id;
        this.animal = animal;
        this.fechaLlegada = fechaLlegada;
        this.fechaSalida = fechaSalida;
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

    public LocalDate getFechaLlegada() {
        return fechaLlegada;
    }

    public void setFechaLlegada(LocalDate fechaLlegada) {
        this.fechaLlegada = fechaLlegada;
    }

    public LocalDate getFechaSalida() {
        return fechaSalida;
    }

    public void setFechaSalida(LocalDate fechaSalida) {
        this.fechaSalida = fechaSalida;
    }

    public String getMedicacion() {
        return medicacion;
    }

    public void setMedicacion(String medicacion) {
        this.medicacion = medicacion;
    }


}