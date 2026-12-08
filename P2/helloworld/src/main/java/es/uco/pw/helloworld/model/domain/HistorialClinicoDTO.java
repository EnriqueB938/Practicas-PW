package es.uco.pw.helloworld.model.domain;

import java.util.ArrayList;
import java.util.List;

/**
 * DTO que representa el historial clínico completo de un animal, incluyendo el veterinario a su cargo y el listado de ingresos hospitalarios
 */
public class HistorialClinicoDTO {

    private String codigoAnimal;
    private String veterinario;
    private List<IngresoDTO> ingresos = new ArrayList<>();

    /**
     * Constructor por defecto
     */
    public HistorialClinicoDTO() 
    {

    }

    /**
     * Constructor con parámetros
     *
     * @param codigoAnimal Código de registro del animal
     * @param veterinario  Nombre completo del veterinario asignado
     * @param ingresos     Lista de ingresos hospitalarios del animal
     */
    public HistorialClinicoDTO(String codigoAnimal, String veterinario, List<IngresoDTO> ingresos) {
        this.codigoAnimal = codigoAnimal;
        this.veterinario = veterinario;
        this.ingresos = ingresos;
    }

    public String getCodigoAnimal() {
        return codigoAnimal;
    }

    public void setCodigoAnimal(String codigoAnimal) {
        this.codigoAnimal = codigoAnimal;
    }

    public String getVeterinario() {
        return veterinario;
    }

    public void setVeterinario(String veterinario) {
        this.veterinario = veterinario;
    }

    public List<IngresoDTO> getIngresos() {
        return ingresos;
    }

    public void setIngresos(List<IngresoDTO> ingresos) {
        this.ingresos = ingresos;
    }
}