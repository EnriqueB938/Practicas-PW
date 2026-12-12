package es.uco.pw.helloworld.model.domain.api;

import java.util.ArrayList;
import java.util.List;

/**
 * Objeto de transferencia de datos (DTO) que devuelve la API REST cuando una
 * petición no se puede atender. Incluye un mensaje general y, si procede,
 * la lista de causas concretas (por ejemplo, cada restricción que no se cumple).
 */
public class ErrorApiDTO {

    private String mensaje;
    private List<String> causas = new ArrayList<>();

    /**
     * Constructor por defecto requerido para la deserialización JSON.
     */
    public ErrorApiDTO() {
    }

    /**
     * Crea un error con un mensaje general y sin causas detalladas.
     *
     * @param mensaje Descripción general del error.
     */
    public ErrorApiDTO(String mensaje) {
        this.mensaje = mensaje;
    }

    /**
     * Crea un error con un mensaje general y la lista de causas que lo provocan.
     *
     * @param mensaje Descripción general del error.
     * @param causas  Lista de causas concretas del error.
     */
    public ErrorApiDTO(String mensaje, List<String> causas) {
        this.mensaje = mensaje;
        this.causas = causas;
    }

    /**
     * Obtiene el mensaje general del error.
     *
     * @return Mensaje del error.
     */
    public String getMensaje() {
        return mensaje;
    }

    /**
     * Establece el mensaje general del error.
     *
     * @param mensaje Mensaje del error.
     */
    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }

    /**
     * Obtiene la lista de causas concretas del error.
     *
     * @return Lista de causas (puede estar vacía).
     */
    public List<String> getCausas() {
        return causas;
    }

    /**
     * Establece la lista de causas concretas del error.
     *
     * @param causas Lista de causas.
     */
    public void setCausas(List<String> causas) {
        this.causas = causas;
    }

    /**
     * Devuelve una representación en texto del error, útil para mostrarlo en el cliente.
     *
     * @return Mensaje y causas en formato legible.
     */
    @Override
    public String toString() {
        return causas == null || causas.isEmpty() ? mensaje : mensaje + " " + causas;
    }
}
