package es.uco.pw.helloworld.model.domain;

import java.util.ArrayList;
import java.util.List;

/**
 * DTO que representa el formulario de asignación de días disponibles para un monitor
 */
public class DisponibilidadDTO {

    private Long monitorId;
    private List<String> dias = new ArrayList<>();

    /**
     * Constructor por defecto
     */
    public DisponibilidadDTO() 
    {

    }

    /**
     * Obtiene el identificador del monitor
     *
     * @return Identificador del monitor
     */
    public Long getMonitorId() 
    {
        return monitorId;
    }

    /**
     * Establece el identificador del monitor
     *
     * @param monitorId Identificador del monitor
     */
    public void setMonitorId(Long monitorId) 
    {
        this.monitorId = monitorId;
    }

    /**
     * Obtiene la lista de días seleccionados
     *
     * @return Lista de días laborables
     */
    public List<String> getDias() 
    {
        return dias;
    }

    /**
     * Establece la lista de días seleccionados
     *
     * @param dias Lista de días laborables
     */
    public void setDias(List<String> dias) 
    {
        this.dias = dias;
    }
}