package es.uco.pw.helloworld.model;
import java.time.LocalDate;

import es.uco.pw.helloworld.model.domain.Trabajador;

public class Veterinario extends Trabajador {
    private String numeroColegiado;

    public Veterinario(String numeroColegiado) {
        this.numeroColegiado = numeroColegiado;
    }

    public Veterinario(Long id, String nombre, String apellidos, String dni, String categoria, String numeroColegiado,
            LocalDate fechaNacimiento, String direccion, LocalDate fechaAlta, String numeroColegiado2) {
        super(id, nombre, apellidos, dni, categoria, numeroColegiado, fechaNacimiento, direccion, fechaAlta);
        numeroColegiado = numeroColegiado2;
    }

    public String getNumeroColegiado() {
        return numeroColegiado;
    }

    public void setNumeroColegiado(String numeroColegiado) {
        this.numeroColegiado = numeroColegiado;
    }

    
}
