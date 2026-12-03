package es.uco.pw.helloworld.model.domain;

import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;

public class IngresoDTO {
    private String codigoAnimal;
    
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate fechaIngreso;
    
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate fechaSalida;
    
    private Long veterinarioId;
    private String medicacion;
    private String veterinario; // Para mostrar el nombre en la tabla

    // Getters y Setters
    public String getCodigoAnimal() { return codigoAnimal; }
    public void setCodigoAnimal(String codigoAnimal) { this.codigoAnimal = codigoAnimal; }

    public LocalDate getFechaIngreso() { return fechaIngreso; }
    public void setFechaIngreso(LocalDate fechaIngreso) { this.fechaIngreso = fechaIngreso; }

    public LocalDate getFechaSalida() { return fechaSalida; }
    public void setFechaSalida(LocalDate fechaSalida) { this.fechaSalida = fechaSalida; }

    public Long getVeterinarioId() { return veterinarioId; }
    public void setVeterinarioId(Long veterinarioId) { this.veterinarioId = veterinarioId; }

    public String getMedicacion() { return medicacion; }
    public void setMedicacion(String medicacion) { this.medicacion = medicacion; }

    public String getVeterinario() { return veterinario; }
    public void setVeterinario(String veterinario) { this.veterinario = veterinario; }
}