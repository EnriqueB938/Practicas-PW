package es.uco.pw.helloworld.model;

import java.time.LocalDate;

public class Veterinario extends Trabajador {
    private String numeroColegiado;

    public Veterinario(Long id, String nombre, String apellidos, String dni, LocalDate fechaNacimiento,
            String direccion, LocalDate fechaDeAlta, String numeroColegiado) {
        super(id, nombre, apellidos, dni, fechaNacimiento, direccion, fechaDeAlta);
        this.numeroColegiado = numeroColegiado;
    }

    public String getNumeroColegiado() {
        return numeroColegiado;
    }

    public void setNumeroColegiado(String numeroColegiado) {
        this.numeroColegiado = numeroColegiado;
    }

    

    
}
