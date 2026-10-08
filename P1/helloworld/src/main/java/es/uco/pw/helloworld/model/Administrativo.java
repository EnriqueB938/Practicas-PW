package es.uco.pw.helloworld.model;

import java.time.LocalDate;

public class Administrativo extends Trabajador {

    public Administrativo(Long id, String nombre, String apellidos, String dni, LocalDate fechaNacimiento,
            String direccion, LocalDate fechaDeAlta) {
        super(id, nombre, apellidos, dni, fechaNacimiento, direccion, fechaDeAlta);
    }

    
}
