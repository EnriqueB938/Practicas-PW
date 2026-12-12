package es.uco.pw.helloworld.model.domain;

import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * Objeto de transferencia con los datos necesarios para notificar el fallecimiento de un animal.
 */
public class FallecimientoDTO {
    
    private String codigoAnimal;
    
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate fechaFallecimiento;

    // Constructor vacío (Obligatorio para Spring MVC)
    /**
     * Construye un DTO de fallecimiento vacio.
     */
    public FallecimientoDTO() {
    }

    // Getters y Setters
    /**
     * Obtiene el codigo de registro del animal.
     * @return codigo de registro del animal.
     */
    public String getCodigoAnimal() {
        return codigoAnimal;
    }

    /**
     * Establece el codigo de registro del animal.
     * @param codigoAnimal codigo de registro del animal.
     */
    public void setCodigoAnimal(String codigoAnimal) {
        this.codigoAnimal = codigoAnimal;
    }

    /**
     * Obtiene la fecha de fallecimiento.
     * @return fecha de fallecimiento.
     */
    public LocalDate getFechaFallecimiento() {
        return fechaFallecimiento;
    }

    /**
     * Establece la fecha de fallecimiento.
     * @param fechaFallecimiento fecha de fallecimiento del animal.
     */
    public void setFechaFallecimiento(LocalDate fechaFallecimiento) {
        this.fechaFallecimiento = fechaFallecimiento;
    }
}