package es.uco.pw.helloworld.controller.api;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import es.uco.pw.helloworld.model.domain.TrabajadorDTO;
import es.uco.pw.helloworld.model.domain.api.ErrorApiDTO;
import es.uco.pw.helloworld.repository.TrabajadorRepository;

/**
 * Controlador REST para la gestión de trabajadores del refugio
 * (administrativos, veterinarios y monitores).
 *
 * Semana 1: consultas (GET) y alta de trabajadores (POST).
 */
@RestController
@RequestMapping(path = "/api/trabajadores", produces = "application/json")
public class TrabajadorRestController {

    /** Categorías de trabajador admitidas. */
    private static final List<String> CATEGORIAS = List.of("ADMINISTRATIVO", "VETERINARIO", "MONITOR");

    /** Días laborables en los que se organizan visitas, en orden de lunes a viernes. */
    private static final List<String> DIAS_LABORABLES = List.of("LUNES", "MARTES", "MIERCOLES", "JUEVES", "VIERNES");

    private final TrabajadorRepository trabajadorRepository;

    /**
     * Constructor que inyecta el repositorio de trabajadores.
     *
     * @param trabajadorRepository Repositorio de acceso a datos de trabajadores.
     */
    public TrabajadorRestController(TrabajadorRepository trabajadorRepository) {
        this.trabajadorRepository = trabajadorRepository;
    }

    /**
     * Obtiene la lista completa de trabajadores de las tres categorías.
     *
     * @return {@code 200 OK} con la lista de trabajadores.
     */
    @GetMapping
    public ResponseEntity<List<TrabajadorDTO>> getTrabajadores() {
        List<TrabajadorDTO> trabajadores = trabajadorRepository.obtenerTodos();
        return new ResponseEntity<>(trabajadores, HttpStatus.OK);
    }

    /**
     * Obtiene la lista de trabajadores de una categoría concreta.
     *
     * @param categoria Categoría buscada: ADMINISTRATIVO, VETERINARIO o MONITOR
     *                  (no distingue mayúsculas y minúsculas).
     * @return {@code 200 OK} con los trabajadores de esa categoría, o
     *         {@code 400 BAD_REQUEST} si la categoría no existe.
     */
    @GetMapping(params = "categoria")
    public ResponseEntity<?> getTrabajadoresPorCategoria(@RequestParam String categoria) {
        String categoriaNormalizada = categoria.trim().toUpperCase();
        if (!CATEGORIAS.contains(categoriaNormalizada)) {
            ErrorApiDTO error = new ErrorApiDTO("Categoría no válida: " + categoria
                    + ". Valores admitidos: " + CATEGORIAS);
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }

        List<TrabajadorDTO> trabajadores = trabajadorRepository.obtenerPorCategoria(categoriaNormalizada);
        return new ResponseEntity<>(trabajadores, HttpStatus.OK);
    }

    /**
     * Obtiene la información completa de un trabajador a partir de su DNI.
     *
     * @param dni DNI del trabajador.
     * @return {@code 200 OK} con los datos del trabajador, o {@code 404 NOT_FOUND}
     *         si no existe ningún trabajador con ese DNI.
     */
    @GetMapping("/{dni}")
    public ResponseEntity<?> getTrabajadorPorDni(@PathVariable String dni) {
        TrabajadorDTO trabajador = trabajadorRepository.obtenerPorDni(dni.trim().toUpperCase());
        if (trabajador == null) {
            ErrorApiDTO error = new ErrorApiDTO("No existe ningún trabajador con DNI " + dni);
            return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(trabajador, HttpStatus.OK);
    }

    /**
     * Da de alta un nuevo trabajador. Los datos exigidos dependen de su categoría:
     * el número de colegiado es obligatorio para los veterinarios y no se admite
     * para administrativos ni monitores.
     *
     * @param trabajador Datos del trabajador en formato JSON.
     * @return {@code 201 CREATED} con el trabajador creado (incluye su id y fecha de alta),
     *         {@code 422 UNPROCESSABLE_CONTENT} con la lista de causas si los datos no son válidos,
     *         {@code 409 CONFLICT} si el DNI o el número de colegiado ya están registrados, o
     *         {@code 500 INTERNAL_SERVER_ERROR} si falla la inserción en la base de datos.
     */
    @PostMapping(consumes = "application/json")
    public ResponseEntity<?> postTrabajador(@RequestBody TrabajadorDTO trabajador) {

        // 1. Validación de los datos según el tipo de trabajador
        List<String> causas = validarAlta(trabajador);
        if (!causas.isEmpty()) {
            return new ResponseEntity<>(new ErrorApiDTO("Datos del trabajador no válidos", causas),
                    HttpStatus.UNPROCESSABLE_CONTENT);
        }

        trabajador.setDni(trabajador.getDni().trim().toUpperCase());
        trabajador.setCategoria(trabajador.getCategoria().trim().toUpperCase());

        // 2. Conflictos con datos ya registrados
        if (trabajadorRepository.existeTrabajador(trabajador.getDni())) {
            return new ResponseEntity<>(new ErrorApiDTO("Ya existe un trabajador con DNI " + trabajador.getDni()),
                    HttpStatus.CONFLICT);
        }
        if ("VETERINARIO".equals(trabajador.getCategoria())
                && trabajadorRepository.existeNumeroColegiado(trabajador.getNumeroColegiado())) {
            return new ResponseEntity<>(new ErrorApiDTO("Ya existe un veterinario con número de colegiado "
                    + trabajador.getNumeroColegiado()), HttpStatus.CONFLICT);
        }

        // 3. Alta reutilizando el método del repositorio de la práctica 1
        boolean guardado = trabajadorRepository.guardarTrabajador(trabajador);
        if (!guardado) {
            return new ResponseEntity<>(new ErrorApiDTO("No se pudo guardar el trabajador"),
                    HttpStatus.INTERNAL_SERVER_ERROR);
        }

        TrabajadorDTO creado = trabajadorRepository.obtenerPorDni(trabajador.getDni());
        return new ResponseEntity<>(creado, HttpStatus.CREATED);
    }

    /**
     * Obtiene los días laborables que no tienen asignado ningún monitor.
     *
     * @return {@code 200 OK} con la lista de días libres, ordenados de lunes a viernes
     *         (vacía si todos los días están cubiertos).
     */
    @GetMapping("/monitores/dias-libres")
    public ResponseEntity<List<String>> getDiasSinMonitor() {
        List<String> cubiertos = trabajadorRepository.obtenerDiasCubiertos();
        List<String> libres = new ArrayList<>();
        for (String dia : DIAS_LABORABLES) {
            if (!cubiertos.contains(dia)) {
                libres.add(dia);
            }
        }
        return new ResponseEntity<>(libres, HttpStatus.OK);
    }

    /**
     * Obtiene los monitores. Si se indica un día, devuelve solo los monitores
     * disponibles ese día de la semana.
     *
     * @param dia Día de la semana (LUNES a VIERNES, sin tilde). Opcional.
     * @return {@code 200 OK} con la lista de monitores, o {@code 400 BAD_REQUEST}
     *         si el día indicado no es un día laborable válido.
     */
    @GetMapping("/monitores")
    public ResponseEntity<?> getMonitores(@RequestParam(required = false) String dia) {
        if (dia == null) {
            return new ResponseEntity<>(trabajadorRepository.obtenerMonitores(), HttpStatus.OK);
        }

        String diaNormalizado = dia.trim().toUpperCase();
        if (!DIAS_LABORABLES.contains(diaNormalizado)) {
            ErrorApiDTO error = new ErrorApiDTO("Día no válido: " + dia
                    + ". Valores admitidos: " + DIAS_LABORABLES);
            return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
        }

        List<TrabajadorDTO> monitores = trabajadorRepository.obtenerMonitoresPorDia(diaNormalizado);
        return new ResponseEntity<>(monitores, HttpStatus.OK);
    }

    /**
     * Comprueba que los datos de alta de un trabajador son completos y coherentes
     * con su categoría.
     *
     * @param t Trabajador recibido en la petición.
     * @return Lista con cada problema encontrado (vacía si los datos son válidos).
     */
    private List<String> validarAlta(TrabajadorDTO t) {
        List<String> causas = new ArrayList<>();

        if (esVacio(t.getDni())) {
            causas.add("El DNI es obligatorio");
        }
        if (esVacio(t.getNombre())) {
            causas.add("El nombre es obligatorio");
        }
        if (esVacio(t.getApellidos())) {
            causas.add("Los apellidos son obligatorios");
        }
        if (esVacio(t.getDireccion())) {
            causas.add("La dirección es obligatoria");
        }
        if (t.getFechaNacimiento() == null) {
            causas.add("La fecha de nacimiento es obligatoria");
        } else if (t.getFechaNacimiento().isAfter(LocalDate.now())) {
            causas.add("La fecha de nacimiento no puede ser posterior a hoy");
        }

        if (esVacio(t.getCategoria()) || !CATEGORIAS.contains(t.getCategoria().trim().toUpperCase())) {
            causas.add("La categoría debe ser una de " + CATEGORIAS);
        } else {
            boolean esVeterinario = "VETERINARIO".equals(t.getCategoria().trim().toUpperCase());
            if (esVeterinario && esVacio(t.getNumeroColegiado())) {
                causas.add("El número de colegiado es obligatorio para los veterinarios");
            }
            if (!esVeterinario && !esVacio(t.getNumeroColegiado())) {
                causas.add("Solo los veterinarios tienen número de colegiado");
            }
        }
        return causas;
    }

    /**
     * Indica si un texto es nulo o está vacío.
     *
     * @param texto Texto a comprobar.
     * @return {@code true} si el texto es nulo o solo contiene espacios.
     */
    private boolean esVacio(String texto) {
        return texto == null || texto.isBlank();
    }
}
