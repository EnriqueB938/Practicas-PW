package es.uco.pw.helloworld.model.domain;

import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

public class FallecimientoDTO {
    
    private String codigoAnimal;
    
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate fechaFallecimiento;

    // Constructor vacío (Obligatorio para Spring MVC)
    public FallecimientoDTO() {
    }

    // Getters y Setters
    public String getCodigoAnimal() {
        return codigoAnimal;
    }

    public void setCodigoAnimal(String codigoAnimal) {
        this.codigoAnimal = codigoAnimal;
    }

    public LocalDate getFechaFallecimiento() {
        return fechaFallecimiento;
    }

    public void setFechaFallecimiento(LocalDate fechaFallecimiento) {
        this.fechaFallecimiento = fechaFallecimiento;
    }
}