package es.uco.pw.helloworld.controller.api;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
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
 * Semana 2: modificación de datos y de días de monitores (PATCH) y bajas de
 * veterinarios y monitores (DELETE). Las bajas son lógicas: se guarda la fecha
 * de baja para no perder el historial de ingresos y de visitas.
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

    // ------------------------------------------------------------------
    // Semana 2: PATCH y DELETE
    // ------------------------------------------------------------------

    /**
     * Actualiza los datos personales de un trabajador. Solo se modifican los campos
     * que vienen en la petición (nombre, apellidos, fecha de nacimiento y dirección);
     * el DNI, el número de colegiado y la categoría no se pueden cambiar.
     *
     * @param dni      DNI del trabajador que se modifica.
     * @param cambios  Campos a modificar en formato JSON (los ausentes o nulos se mantienen).
     * @return {@code 200 OK} con el trabajador actualizado,
     *         {@code 404 NOT_FOUND} si no existe,
     *         {@code 409 CONFLICT} si está dado de baja,
     *         {@code 422 UNPROCESSABLE_CONTENT} con las causas si la petición no es válida, o
     *         {@code 500 INTERNAL_SERVER_ERROR} si falla la actualización.
     */
    @PatchMapping(path = "/{dni}", consumes = "application/json")
    public ResponseEntity<?> patchTrabajador(@PathVariable String dni, @RequestBody TrabajadorDTO cambios) {
        TrabajadorDTO actual = trabajadorRepository.obtenerPorDni(dni.trim().toUpperCase());
        if (actual == null) {
            return new ResponseEntity<>(new ErrorApiDTO("No existe ningún trabajador con DNI " + dni),
                    HttpStatus.NOT_FOUND);
        }
        if (actual.getFechaBaja() != null) {
            return new ResponseEntity<>(new ErrorApiDTO("El trabajador " + actual.getDni()
                    + " está dado de baja desde " + actual.getFechaBaja()), HttpStatus.CONFLICT);
        }

        List<String> causas = validarCambios(actual, cambios);
        if (!causas.isEmpty()) {
            return new ResponseEntity<>(new ErrorApiDTO("No se puede modificar el trabajador", causas),
                    HttpStatus.UNPROCESSABLE_CONTENT);
        }

        // Se aplican solo los campos recibidos sobre los datos actuales
        if (cambios.getNombre() != null) {
            actual.setNombre(cambios.getNombre().trim());
        }
        if (cambios.getApellidos() != null) {
            actual.setApellidos(cambios.getApellidos().trim());
        }
        if (cambios.getFechaNacimiento() != null) {
            actual.setFechaNacimiento(cambios.getFechaNacimiento());
        }
        if (cambios.getDireccion() != null) {
            actual.setDireccion(cambios.getDireccion().trim());
        }

        if (!trabajadorRepository.actualizarDatos(actual)) {
            return new ResponseEntity<>(new ErrorApiDTO("No se pudo actualizar el trabajador"),
                    HttpStatus.INTERNAL_SERVER_ERROR);
        }
        return new ResponseEntity<>(trabajadorRepository.obtenerPorDni(actual.getDni()), HttpStatus.OK);
    }

    /**
     * Añade días de disponibilidad a un monitor que ya tenía días asignados,
     * aplicando las restricciones de la práctica 1: mientras queden días laborables
     * sin ningún monitor, no se puede elegir un día que ya esté cubierto.
     * Si alguna restricción no se cumple, no se asigna ningún día.
     *
     * @param dni  DNI del monitor.
     * @param dias Lista de días que se quieren añadir, en formato JSON (por ejemplo {@code ["JUEVES"]}).
     * @return {@code 200 OK} con todos los días del monitor tras el cambio,
     *         {@code 404 NOT_FOUND} si no existe ningún monitor con ese DNI,
     *         {@code 409 CONFLICT} si el monitor está dado de baja, o
     *         {@code 422 UNPROCESSABLE_CONTENT} con la lista de restricciones que no se cumplen.
     */
    @PatchMapping(path = "/monitores/{dni}/dias", consumes = "application/json")
    public ResponseEntity<?> patchDiasMonitor(@PathVariable String dni, @RequestBody List<String> dias) {
        TrabajadorDTO monitor = trabajadorRepository.obtenerPorDni(dni.trim().toUpperCase());
        if (monitor == null || !"MONITOR".equals(monitor.getCategoria())) {
            return new ResponseEntity<>(new ErrorApiDTO("No existe ningún monitor con DNI " + dni),
                    HttpStatus.NOT_FOUND);
        }
        if (monitor.getFechaBaja() != null) {
            return new ResponseEntity<>(new ErrorApiDTO("El monitor " + monitor.getDni()
                    + " está dado de baja desde " + monitor.getFechaBaja()), HttpStatus.CONFLICT);
        }

        List<String> diasActuales = trabajadorRepository.obtenerDiasMonitor(monitor.getId());
        List<String> diasLibres = getDiasSinMonitor().getBody();
        List<String> diasNuevos = new ArrayList<>();
        List<String> causas = new ArrayList<>();

        if (diasActuales.isEmpty()) {
            causas.add("El monitor no tiene días asignados; esta operación solo añade días a monitores que ya tienen alguno");
        }
        if (dias == null || dias.isEmpty()) {
            causas.add("No se ha indicado ningún día");
        } else {
            for (String dia : dias) {
                String diaNormalizado = dia == null ? "" : dia.trim().toUpperCase();
                if (!DIAS_LABORABLES.contains(diaNormalizado)) {
                    causas.add("'" + dia + "' no es un día laborable válido " + DIAS_LABORABLES);
                } else if (diasActuales.contains(diaNormalizado) || diasNuevos.contains(diaNormalizado)) {
                    causas.add("El monitor ya tiene asignado el " + diaNormalizado);
                } else if (!diasLibres.isEmpty() && !diasLibres.contains(diaNormalizado)) {
                    // Restricción de la práctica 1: primero hay que cubrir los días vacantes
                    causas.add("El " + diaNormalizado + " ya tiene monitor y todavía quedan días sin cubrir: "
                            + diasLibres);
                } else {
                    diasNuevos.add(diaNormalizado);
                }
            }
        }

        if (!causas.isEmpty()) {
            return new ResponseEntity<>(new ErrorApiDTO("No se han asignado los días", causas),
                    HttpStatus.UNPROCESSABLE_CONTENT);
        }

        trabajadorRepository.anadirDiasMonitor(monitor.getId(), diasNuevos);
        List<String> resultado = trabajadorRepository.obtenerDiasMonitor(monitor.getId());
        resultado.sort(Comparator.comparingInt(DIAS_LABORABLES::indexOf));
        return new ResponseEntity<>(resultado, HttpStatus.OK);
    }

    /**
     * Da de baja a un veterinario, solo si no tiene asignado ningún animal hospitalizado.
     * La baja es lógica: se registra la fecha y se conserva su historial.
     *
     * @param dni DNI del veterinario.
     * @return {@code 204 NO_CONTENT} si se ha dado de baja,
     *         {@code 404 NOT_FOUND} si no existe ningún veterinario con ese DNI,
     *         {@code 409 CONFLICT} si tiene animales hospitalizados o ya estaba dado de baja.
     */
    @DeleteMapping("/veterinarios/{dni}")
    public ResponseEntity<?> deleteVeterinario(@PathVariable String dni) {
        TrabajadorDTO veterinario = trabajadorRepository.obtenerPorDni(dni.trim().toUpperCase());
        if (veterinario == null || !"VETERINARIO".equals(veterinario.getCategoria())) {
            return new ResponseEntity<>(new ErrorApiDTO("No existe ningún veterinario con DNI " + dni),
                    HttpStatus.NOT_FOUND);
        }
        if (veterinario.getFechaBaja() != null) {
            return new ResponseEntity<>(new ErrorApiDTO("El veterinario " + veterinario.getDni()
                    + " ya está dado de baja desde " + veterinario.getFechaBaja()), HttpStatus.CONFLICT);
        }

        int hospitalizados = trabajadorRepository.contarHospitalizadosVeterinario(veterinario.getId());
        if (hospitalizados > 0) {
            return new ResponseEntity<>(new ErrorApiDTO("No se puede dar de baja al veterinario "
                    + veterinario.getDni(), List.of("Tiene " + hospitalizados
                    + " animal(es) hospitalizado(s) a su cargo")), HttpStatus.CONFLICT);
        }

        trabajadorRepository.darDeBajaVeterinario(veterinario.getId());
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    /**
     * Da de baja a un monitor, solo si todos sus días de disponibilidad están cubiertos
     * también por otros monitores. La baja es lógica: se registra la fecha, se quitan
     * sus días del cuadrante y se conservan sus visitas.
     *
     * @param dni DNI del monitor.
     * @return {@code 204 NO_CONTENT} si se ha dado de baja,
     *         {@code 404 NOT_FOUND} si no existe ningún monitor con ese DNI,
     *         {@code 409 CONFLICT} con los días que quedarían sin cubrir, o si ya estaba dado de baja.
     */
    @DeleteMapping("/monitores/{dni}")
    public ResponseEntity<?> deleteMonitor(@PathVariable String dni) {
        TrabajadorDTO monitor = trabajadorRepository.obtenerPorDni(dni.trim().toUpperCase());
        if (monitor == null || !"MONITOR".equals(monitor.getCategoria())) {
            return new ResponseEntity<>(new ErrorApiDTO("No existe ningún monitor con DNI " + dni),
                    HttpStatus.NOT_FOUND);
        }
        if (monitor.getFechaBaja() != null) {
            return new ResponseEntity<>(new ErrorApiDTO("El monitor " + monitor.getDni()
                    + " ya está dado de baja desde " + monitor.getFechaBaja()), HttpStatus.CONFLICT);
        }

        List<String> diasSinCubrir = new ArrayList<>();
        for (String dia : trabajadorRepository.obtenerDiasMonitor(monitor.getId())) {
            if (!trabajadorRepository.hayOtroMonitorElDia(dia, monitor.getId())) {
                diasSinCubrir.add("El " + dia + " no lo cubre ningún otro monitor");
            }
        }
        if (!diasSinCubrir.isEmpty()) {
            return new ResponseEntity<>(new ErrorApiDTO("No se puede dar de baja al monitor "
                    + monitor.getDni(), diasSinCubrir), HttpStatus.CONFLICT);
        }

        trabajadorRepository.darDeBajaMonitor(monitor.getId());
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    /**
     * Comprueba que una petición de modificación de datos es válida: no intenta
     * cambiar campos fijos, trae al menos un campo modificable y sus valores son correctos.
     *
     * @param actual  Datos actuales del trabajador.
     * @param cambios Campos recibidos en la petición.
     * @return Lista con cada problema encontrado (vacía si la petición es válida).
     */
    private List<String> validarCambios(TrabajadorDTO actual, TrabajadorDTO cambios) {
        List<String> causas = new ArrayList<>();

        if (cambios.getDni() != null && !cambios.getDni().trim().equalsIgnoreCase(actual.getDni())) {
            causas.add("El DNI no se puede modificar");
        }
        if (cambios.getNumeroColegiado() != null
                && !cambios.getNumeroColegiado().equals(actual.getNumeroColegiado())) {
            causas.add("El número de colegiado no se puede modificar");
        }
        if (cambios.getCategoria() != null
                && !cambios.getCategoria().trim().equalsIgnoreCase(actual.getCategoria())) {
            causas.add("La categoría no se puede modificar");
        }

        if (cambios.getNombre() == null && cambios.getApellidos() == null
                && cambios.getFechaNacimiento() == null && cambios.getDireccion() == null) {
            causas.add("No se ha indicado ningún campo modificable (nombre, apellidos, fechaNacimiento o direccion)");
        }
        if (cambios.getNombre() != null && cambios.getNombre().isBlank()) {
            causas.add("El nombre no puede estar vacío");
        }
        if (cambios.getApellidos() != null && cambios.getApellidos().isBlank()) {
            causas.add("Los apellidos no pueden estar vacíos");
        }
        if (cambios.getDireccion() != null && cambios.getDireccion().isBlank()) {
            causas.add("La dirección no puede estar vacía");
        }
        if (cambios.getFechaNacimiento() != null && cambios.getFechaNacimiento().isAfter(LocalDate.now())) {
            causas.add("La fecha de nacimiento no puede ser posterior a hoy");
        }
        return causas;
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
