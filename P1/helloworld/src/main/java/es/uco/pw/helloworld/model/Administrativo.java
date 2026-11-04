package es.uco.pw.helloworld.model;
import java.time.LocalDate;

import es.uco.pw.helloworld.model.domain.Trabajador;

public class Administrativo extends Trabajador {

    public Administrativo() {
    }

    public Administrativo(Long id, String nombre, String apellidos, String dni, String categoria,
            String numeroColegiado, LocalDate fechaNacimiento, String direccion, LocalDate fechaAlta) {
        super(id, nombre, apellidos, dni, categoria, numeroColegiado, fechaNacimiento, direccion, fechaAlta);
    }

    
}