package es.uco.pw.helloworld.model;
import java.time.LocalDate;
import java.util.List;

import es.uco.pw.helloworld.model.domain.Trabajador;

public class Monitor extends Trabajador {
    private List<String> diasDisponibilidad;

    public Monitor(List<String> diasDisponibilidad) {
        this.diasDisponibilidad = diasDisponibilidad;
    }

    public Monitor(Long id, String nombre, String apellidos, String dni, String categoria, String numeroColegiado,
            LocalDate fechaNacimiento, String direccion, LocalDate fechaAlta, List<String> diasDisponibilidad) {
        super(id, nombre, apellidos, dni, categoria, numeroColegiado, fechaNacimiento, direccion, fechaAlta);
        this.diasDisponibilidad = diasDisponibilidad;
    }

    public List<String> getDiasDisponibilidad() {
        return diasDisponibilidad;
    }

    public void setDiasDisponibilidad(List<String> diasDisponibilidad) {
        this.diasDisponibilidad = diasDisponibilidad;
    }


}
