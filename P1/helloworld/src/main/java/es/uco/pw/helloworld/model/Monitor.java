package es.uco.pw.helloworld.model;
import java.time.LocalDate;
import java.util.List;

public class Monitor extends Trabajador {
    private List<String> diasDisponibles;

    public Monitor(Long id, String nombre, String apellidos, String dni, LocalDate fechaNacimiento, String direccion,
            LocalDate fechaDeAlta, List<String> diasDisponibles) {
        super(id, nombre, apellidos, dni, fechaNacimiento, direccion, fechaDeAlta);
        this.diasDisponibles = diasDisponibles;
    }

    public List<String> getDiasDisponibles() {
        return diasDisponibles;
    }

    public void setDiasDisponibles(List<String> diasDisponibles) {
        this.diasDisponibles = diasDisponibles;
    }
}
