package es.uco.pw.helloworld.model.domain;
import java.time.LocalDate;

public class IngresoHospital {
    private Long codigoAnimal;
    private String nombreAnimal;
    private AnimalDTO animal;
    private LocalDate fechaLlegada;
    private Integer diasIngresado;
    private Long veterinarioId;
    private String veterinario;
    private String especieAnimal;
    private LocalDate fechaIngreso;
    private LocalDate fechaSalida;
    private String medicacion;
    
    public IngresoHospital()
    {
        
    }

    public IngresoHospital(Long codigoAnimal, String nombreAnimal, AnimalDTO animal, LocalDate fechaLlegada,
            Integer diasIngresado, Long veterinarioId, String veterinario, LocalDate fechaIngreso,
            LocalDate fechaSalida, String medicacion) {
        this.codigoAnimal = codigoAnimal;
        this.nombreAnimal = nombreAnimal;
        this.animal = animal;
        this.fechaLlegada = fechaLlegada;
        this.diasIngresado = diasIngresado;
        this.veterinarioId = veterinarioId;
        this.veterinario = veterinario;
        this.fechaIngreso = fechaIngreso;
        this.fechaSalida = fechaSalida;
        this.medicacion = medicacion;
    }

    public Long getCodigoAnimal() {
        return codigoAnimal;
    }

    public void setCodigoAnimal(Long codigoAnimal) {
        this.codigoAnimal = codigoAnimal;
    }

    public String getNombreAnimal() {
        return nombreAnimal;
    }

    public void setNombreAnimal(String nombreAnimal) {
        this.nombreAnimal = nombreAnimal;
    }

    public AnimalDTO getAnimal() {
        return animal;
    }

    public void setAnimal(AnimalDTO animal) {
        this.animal = animal;
    }

    public LocalDate getFechaLlegada() {
        return fechaLlegada;
    }

    public void setFechaLlegada(LocalDate fechaLlegada) {
        this.fechaLlegada = fechaLlegada;
    }

    public Integer getDiasIngresado() {
        return diasIngresado;
    }

    public void setDiasIngresado(Integer diasIngresado) {
        this.diasIngresado = diasIngresado;
    }

    public Long getVeterinarioId() {
        return veterinarioId;
    }

    public void setVeterinarioId(Long veterinarioId) {
        this.veterinarioId = veterinarioId;
    }

    public String getVeterinario() {
        return veterinario;
    }

    public void setVeterinario(String veterinario) {
        this.veterinario = veterinario;
    }

    public LocalDate getFechaIngreso() {
        return fechaIngreso;
    }

    public void setFechaIngreso(LocalDate fechaIngreso) {
        this.fechaIngreso = fechaIngreso;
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
    public String getEspecieAnimal() {
    return especieAnimal;
    }

    public void setEspecieAnimal(String especieAnimal) {
        this.especieAnimal = especieAnimal;
    }
    

}