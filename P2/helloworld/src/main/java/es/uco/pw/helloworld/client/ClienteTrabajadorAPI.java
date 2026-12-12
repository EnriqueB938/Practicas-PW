package es.uco.pw.helloworld.client;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.RestTemplate;

import es.uco.pw.helloworld.model.domain.TrabajadorDTO;

/**
 * Cliente Java de pruebas que invoca mediante {@link RestTemplate} los endpoints
 * de la API REST de trabajadores (Semana 1: GET y POST; Semana 2: PATCH y DELETE),
 * comprobando tanto peticiones correctas como casos de error.
 */
public class ClienteTrabajadorAPI {

    private static final String BASE_URL = "http://localhost:8080/api/trabajadores";

    /** DNI del veterinario creado en las pruebas de alta (se reutiliza en la semana 2). */
    private static String dniVeterinarioCreado;

    /** DNI del monitor creado en las pruebas de alta (se reutiliza en la semana 2). */
    private static String dniMonitorCreado;

    /**
     * Punto de entrada que ejecuta todas las pruebas de la API de trabajadores.
     * Requiere que la aplicación Spring Boot esté arrancada en el puerto 8080.
     *
     * @param args Argumentos de línea de comandos (no utilizados).
     */
    public static void main(String[] args) {
        RestTemplate rest = new RestTemplate();
        rest.setRequestFactory(new HttpComponentsClientHttpRequestFactory());

        // Semana 1: GET y POST
        probarGetTodos(rest);
        probarGetPorCategoria(rest);
        probarGetPorDni(rest);
        probarPostTrabajador(rest);
        probarGetDiasLibres(rest);
        probarGetMonitoresPorDia(rest);

        // Semana 2: PATCH y DELETE
        probarPatchDatos(rest);
        probarPatchDiasMonitor(rest);
        probarDeleteVeterinario(rest);
        probarDeleteMonitor(rest);
    }

    /**
     * Prueba la obtención de todos los trabajadores (GET /api/trabajadores).
     *
     * @param rest Cliente HTTP {@link RestTemplate}.
     */
    private static void probarGetTodos(RestTemplate rest) {
        System.out.println("==== 1. GET /api/trabajadores (VÁLIDO) ====");
        ResponseEntity<TrabajadorDTO[]> respuesta = rest.getForEntity(BASE_URL, TrabajadorDTO[].class);
        System.out.println("Código: " + respuesta.getStatusCode());
        for (TrabajadorDTO t : respuesta.getBody()) {
            System.out.println("  " + formatear(t));
        }
    }

    /**
     * Prueba la obtención de trabajadores por categoría, con una categoría válida
     * y otra inexistente (GET /api/trabajadores?categoria=...).
     *
     * @param rest Cliente HTTP {@link RestTemplate}.
     */
    private static void probarGetPorCategoria(RestTemplate rest) {
        System.out.println("\n==== 2. GET /api/trabajadores?categoria=veterinario (VÁLIDO) ====");
        ResponseEntity<TrabajadorDTO[]> respuesta =
                rest.getForEntity(BASE_URL + "?categoria={categoria}", TrabajadorDTO[].class, "veterinario");
        System.out.println("Código: " + respuesta.getStatusCode());
        for (TrabajadorDTO t : respuesta.getBody()) {
            System.out.println("  " + formatear(t));
        }

        System.out.println("\n==== 3. GET /api/trabajadores?categoria=JEFE (ERROR: categoría inexistente) ====");
        try {
            rest.getForEntity(BASE_URL + "?categoria={categoria}", String.class, "JEFE");
        } catch (RestClientResponseException e) {
            mostrarError(e);
        }
    }

    /**
     * Prueba la consulta de un trabajador por DNI, existente e inexistente
     * (GET /api/trabajadores/{dni}).
     *
     * @param rest Cliente HTTP {@link RestTemplate}.
     */
    private static void probarGetPorDni(RestTemplate rest) {
        System.out.println("\n==== 4. GET /api/trabajadores/44444444D (VÁLIDO) ====");
        ResponseEntity<TrabajadorDTO> respuesta =
                rest.getForEntity(BASE_URL + "/{dni}", TrabajadorDTO.class, "44444444D");
        System.out.println("Código: " + respuesta.getStatusCode());
        System.out.println("  " + formatear(respuesta.getBody()));

        System.out.println("\n==== 5. GET /api/trabajadores/00000000X (ERROR: no existe) ====");
        try {
            rest.getForEntity(BASE_URL + "/{dni}", String.class, "00000000X");
        } catch (RestClientResponseException e) {
            mostrarError(e);
        }
    }

    /**
     * Prueba el alta de trabajadores (POST /api/trabajadores): un veterinario y un
     * monitor válidos, un DNI repetido y dos peticiones con datos incoherentes
     * con la categoría.
     *
     * @param rest Cliente HTTP {@link RestTemplate}.
     */
    private static void probarPostTrabajador(RestTemplate rest) {
        // DNI y número de colegiado aleatorios para poder repetir las pruebas sin conflictos
        Random aleatorio = new Random();
        String dniVeterinario = String.format("%08dV", aleatorio.nextInt(100_000_000));
        String dniMonitor = String.format("%08dM", aleatorio.nextInt(100_000_000));
        String colegiado = "VET-" + aleatorio.nextInt(100_000);
        dniVeterinarioCreado = dniVeterinario;
        dniMonitorCreado = dniMonitor;

        System.out.println("\n==== 6. POST /api/trabajadores veterinario (VÁLIDO) ====");
        TrabajadorDTO veterinario = nuevoTrabajador(dniVeterinario, "Marta", "Ruiz Gómez",
                "VETERINARIO", colegiado);
        try {
            ResponseEntity<TrabajadorDTO> respuesta = rest.postForEntity(BASE_URL, veterinario, TrabajadorDTO.class);
            System.out.println("Código: " + respuesta.getStatusCode());
            System.out.println("  " + formatear(respuesta.getBody()));
        } catch (RestClientResponseException e) {
            mostrarError(e);
        }

        System.out.println("\n==== 7. POST /api/trabajadores monitor (VÁLIDO) ====");
        TrabajadorDTO monitor = nuevoTrabajador(dniMonitor, "Pablo", "Díaz Torres", "MONITOR", null);
        try {
            ResponseEntity<TrabajadorDTO> respuesta = rest.postForEntity(BASE_URL, monitor, TrabajadorDTO.class);
            System.out.println("Código: " + respuesta.getStatusCode());
            System.out.println("  " + formatear(respuesta.getBody()));
        } catch (RestClientResponseException e) {
            mostrarError(e);
        }

        System.out.println("\n==== 8. POST /api/trabajadores con DNI ya registrado (ERROR: conflicto) ====");
        TrabajadorDTO repetido = nuevoTrabajador("11111111A", "Ana", "García", "ADMINISTRATIVO", null);
        try {
            rest.postForEntity(BASE_URL, repetido, String.class);
        } catch (RestClientResponseException e) {
            mostrarError(e);
        }

        System.out.println("\n==== 9. POST /api/trabajadores veterinario sin colegiado ni dirección (ERROR: datos) ====");
        TrabajadorDTO incompleto = nuevoTrabajador(String.format("%08dI", aleatorio.nextInt(100_000_000)),
                "Luis", "Moreno", "VETERINARIO", null);
        incompleto.setDireccion(null);
        try {
            rest.postForEntity(BASE_URL, incompleto, String.class);
        } catch (RestClientResponseException e) {
            mostrarError(e);
        }

        System.out.println("\n==== 10. POST /api/trabajadores administrativo con colegiado (ERROR: datos) ====");
        TrabajadorDTO incoherente = nuevoTrabajador(String.format("%08dC", aleatorio.nextInt(100_000_000)),
                "Sara", "Navarro", "ADMINISTRATIVO", "VET-999");
        try {
            rest.postForEntity(BASE_URL, incoherente, String.class);
        } catch (RestClientResponseException e) {
            mostrarError(e);
        }
    }

    /**
     * Prueba la consulta de días sin monitor asignado
     * (GET /api/trabajadores/monitores/dias-libres).
     *
     * @param rest Cliente HTTP {@link RestTemplate}.
     */
    private static void probarGetDiasLibres(RestTemplate rest) {
        System.out.println("\n==== 11. GET /api/trabajadores/monitores/dias-libres (VÁLIDO) ====");
        ResponseEntity<String[]> respuesta = rest.getForEntity(BASE_URL + "/monitores/dias-libres", String[].class);
        System.out.println("Código: " + respuesta.getStatusCode());
        String[] dias = respuesta.getBody();
        System.out.println("  Días sin monitor: " + (dias.length == 0 ? "ninguno" : String.join(", ", dias)));
    }

    /**
     * Prueba la consulta de monitores disponibles un día, con un día válido y otro
     * no laborable (GET /api/trabajadores/monitores?dia=...).
     *
     * @param rest Cliente HTTP {@link RestTemplate}.
     */
    private static void probarGetMonitoresPorDia(RestTemplate rest) {
        System.out.println("\n==== 12. GET /api/trabajadores/monitores?dia=LUNES (VÁLIDO) ====");
        ResponseEntity<TrabajadorDTO[]> respuesta =
                rest.getForEntity(BASE_URL + "/monitores?dia={dia}", TrabajadorDTO[].class, "LUNES");
        System.out.println("Código: " + respuesta.getStatusCode());
        for (TrabajadorDTO t : respuesta.getBody()) {
            System.out.println("  " + t.getDni() + " - " + t.getNombre() + " " + t.getApellidos());
        }

        System.out.println("\n==== 13. GET /api/trabajadores/monitores?dia=DOMINGO (ERROR: día no laborable) ====");
        try {
            rest.getForEntity(BASE_URL + "/monitores?dia={dia}", String.class, "DOMINGO");
        } catch (RestClientResponseException e) {
            mostrarError(e);
        }
    }

    // ------------------------------------------------------------------
    // Semana 2: PATCH y DELETE
    // ------------------------------------------------------------------

    /**
     * Prueba la modificación de datos de un trabajador (PATCH /api/trabajadores/{dni}):
     * un cambio válido, intentos de cambiar campos fijos y un DNI inexistente.
     *
     * @param rest Cliente HTTP {@link RestTemplate}.
     */
    private static void probarPatchDatos(RestTemplate rest) {
        System.out.println("\n==== 14. PATCH /api/trabajadores/" + dniVeterinarioCreado
                + " cambiar dirección (VÁLIDO) ====");
        TrabajadorDTO cambioDireccion = new TrabajadorDTO();
        cambioDireccion.setDireccion("Avenida Medina Azahara 5, Córdoba");
        try {
            ResponseEntity<TrabajadorDTO> respuesta = rest.exchange(BASE_URL + "/{dni}", HttpMethod.PATCH,
                    new HttpEntity<>(cambioDireccion), TrabajadorDTO.class, dniVeterinarioCreado);
            System.out.println("Código: " + respuesta.getStatusCode());
            System.out.println("  " + formatear(respuesta.getBody()) + " - nueva dirección: "
                    + respuesta.getBody().getDireccion());
        } catch (RestClientResponseException e) {
            mostrarError(e);
        }

        System.out.println("\n==== 15. PATCH /api/trabajadores/44444444D cambiar DNI y colegiado (ERROR: campos fijos) ====");
        TrabajadorDTO cambioProhibido = new TrabajadorDTO();
        cambioProhibido.setDni("12345678Z");
        cambioProhibido.setNumeroColegiado("VET-00000");
        try {
            rest.exchange(BASE_URL + "/{dni}", HttpMethod.PATCH, new HttpEntity<>(cambioProhibido),
                    String.class, "44444444D");
        } catch (RestClientResponseException e) {
            mostrarError(e);
        }

        System.out.println("\n==== 16. PATCH /api/trabajadores/00000000X (ERROR: no existe) ====");
        try {
            rest.exchange(BASE_URL + "/{dni}", HttpMethod.PATCH, new HttpEntity<>(cambioDireccion),
                    String.class, "00000000X");
        } catch (RestClientResponseException e) {
            mostrarError(e);
        }
    }

    /**
     * Prueba la asignación de nuevos días a un monitor
     * (PATCH /api/trabajadores/monitores/{dni}/dias): un caso válido y varios
     * casos que incumplen las restricciones.
     *
     * @param rest Cliente HTTP {@link RestTemplate}.
     */
    private static void probarPatchDiasMonitor(RestTemplate rest) {
        // Se busca un día que Carlos (22222222B) aún no tenga, para que la prueba sea repetible
        String diaNuevo = buscarDiaSinMonitor(rest, "22222222B");
        if (diaNuevo != null) {
            System.out.println("\n==== 17. PATCH /api/trabajadores/monitores/22222222B/dias [" + diaNuevo
                    + "] (VÁLIDO si todos los días ya están cubiertos) ====");
            try {
                ResponseEntity<String> respuesta = rest.exchange(BASE_URL + "/monitores/{dni}/dias",
                        HttpMethod.PATCH, new HttpEntity<>(List.of(diaNuevo)), String.class, "22222222B");
                System.out.println("Código: " + respuesta.getStatusCode());
                System.out.println("  Días del monitor: " + respuesta.getBody());
            } catch (RestClientResponseException e) {
                mostrarError(e);
            }
        } else {
            System.out.println("\n==== 17. (omitida: el monitor 22222222B ya tiene los cinco días) ====");
        }

        System.out.println("\n==== 18. PATCH .../monitores/22222222B/dias [LUNES, DOMINGO] (ERROR: dos restricciones) ====");
        try {
            rest.exchange(BASE_URL + "/monitores/{dni}/dias", HttpMethod.PATCH,
                    new HttpEntity<>(List.of("LUNES", "DOMINGO")), String.class, "22222222B");
        } catch (RestClientResponseException e) {
            mostrarError(e);
        }

        System.out.println("\n==== 19. PATCH .../monitores/" + dniMonitorCreado
                + "/dias [MARTES] (ERROR: monitor sin días previos) ====");
        try {
            rest.exchange(BASE_URL + "/monitores/{dni}/dias", HttpMethod.PATCH,
                    new HttpEntity<>(List.of("MARTES")), String.class, dniMonitorCreado);
        } catch (RestClientResponseException e) {
            mostrarError(e);
        }

        System.out.println("\n==== 20. PATCH .../monitores/44444444D/dias [MARTES] (ERROR: no es monitor) ====");
        try {
            rest.exchange(BASE_URL + "/monitores/{dni}/dias", HttpMethod.PATCH,
                    new HttpEntity<>(List.of("MARTES")), String.class, "44444444D");
        } catch (RestClientResponseException e) {
            mostrarError(e);
        }
    }

    /**
     * Prueba la baja de veterinarios (DELETE /api/trabajadores/veterinarios/{dni}):
     * uno con animales hospitalizados, uno sin ellos, una baja repetida y un DNI que
     * no es de un veterinario.
     *
     * @param rest Cliente HTTP {@link RestTemplate}.
     */
    private static void probarDeleteVeterinario(RestTemplate rest) {
        System.out.println("\n==== 21. DELETE .../veterinarios/44444444D (ERROR: tiene animales hospitalizados) ====");
        enviarDelete(rest, "/veterinarios/{dni}", "44444444D");

        System.out.println("\n==== 22. DELETE .../veterinarios/" + dniVeterinarioCreado + " (VÁLIDO) ====");
        enviarDelete(rest, "/veterinarios/{dni}", dniVeterinarioCreado);

        System.out.println("\n==== 23. DELETE .../veterinarios/" + dniVeterinarioCreado
                + " otra vez (ERROR: ya dado de baja) ====");
        enviarDelete(rest, "/veterinarios/{dni}", dniVeterinarioCreado);

        System.out.println("\n==== 24. DELETE .../veterinarios/22222222B (ERROR: no es veterinario) ====");
        enviarDelete(rest, "/veterinarios/{dni}", "22222222B");
    }

    /**
     * Prueba la baja de monitores (DELETE /api/trabajadores/monitores/{dni}): uno
     * cuyos días no cubre nadie más y otro sin días que se puede dar de baja.
     *
     * @param rest Cliente HTTP {@link RestTemplate}.
     */
    private static void probarDeleteMonitor(RestTemplate rest) {
        System.out.println("\n==== 25. DELETE .../monitores/33333333C (ERROR si sus días no los cubre otro monitor) ====");
        enviarDelete(rest, "/monitores/{dni}", "33333333C");

        System.out.println("\n==== 26. DELETE .../monitores/" + dniMonitorCreado + " (VÁLIDO: no tiene días que cubrir) ====");
        enviarDelete(rest, "/monitores/{dni}", dniMonitorCreado);
    }

    /**
     * Busca un día laborable que el monitor indicado todavía no tenga asignado,
     * consultando los monitores disponibles de cada día.
     *
     * @param rest Cliente HTTP {@link RestTemplate}.
     * @param dni  DNI del monitor.
     * @return Primer día que no tiene asignado, o {@code null} si ya los tiene todos.
     */
    private static String buscarDiaSinMonitor(RestTemplate rest, String dni) {
        for (String dia : List.of("LUNES", "MARTES", "MIERCOLES", "JUEVES", "VIERNES")) {
            TrabajadorDTO[] monitores = rest.getForEntity(BASE_URL + "/monitores?dia={dia}",
                    TrabajadorDTO[].class, dia).getBody();
            boolean loTiene = Arrays.stream(monitores).anyMatch(m -> dni.equals(m.getDni()));
            if (!loTiene) {
                return dia;
            }
        }
        return null;
    }

    /**
     * Envía una petición DELETE y muestra el código de estado recibido.
     *
     * @param rest Cliente HTTP {@link RestTemplate}.
     * @param ruta Ruta relativa a la URL base, con la variable {@code {dni}}.
     * @param dni  DNI del trabajador.
     */
    private static void enviarDelete(RestTemplate rest, String ruta, String dni) {
        try {
            ResponseEntity<String> respuesta = rest.exchange(BASE_URL + ruta, HttpMethod.DELETE,
                    null, String.class, dni);
            System.out.println("Código: " + respuesta.getStatusCode());
        } catch (RestClientResponseException e) {
            mostrarError(e);
        }
    }

    /**
     * Crea un trabajador de prueba con datos comunes.
     *
     * @param dni             DNI del trabajador.
     * @param nombre          Nombre.
     * @param apellidos       Apellidos.
     * @param categoria       ADMINISTRATIVO, VETERINARIO o MONITOR.
     * @param numeroColegiado Número de colegiado (solo veterinarios) o {@code null}.
     * @return Trabajador listo para enviar en una petición POST.
     */
    private static TrabajadorDTO nuevoTrabajador(String dni, String nombre, String apellidos,
            String categoria, String numeroColegiado) {
        TrabajadorDTO t = new TrabajadorDTO();
        t.setDni(dni);
        t.setNombre(nombre);
        t.setApellidos(apellidos);
        t.setFechaNacimiento(LocalDate.of(1995, 6, 15));
        t.setDireccion("Calle de Prueba 1, Córdoba");
        t.setCategoria(categoria);
        t.setNumeroColegiado(numeroColegiado);
        return t;
    }

    /**
     * Da formato de una línea a los datos principales de un trabajador.
     *
     * @param t Trabajador a mostrar.
     * @return Texto con DNI, nombre, categoría y, si lo tiene, número de colegiado.
     */
    private static String formatear(TrabajadorDTO t) {
        String texto = t.getDni() + " - " + t.getNombre() + " " + t.getApellidos() + " (" + t.getCategoria() + ")";
        if (t.getNumeroColegiado() != null) {
            texto += " colegiado " + t.getNumeroColegiado();
        }
        return texto;
    }

    /**
     * Muestra el código de estado y el cuerpo de una respuesta de error.
     *
     * @param e Excepción lanzada por {@link RestTemplate} al recibir un código 4xx o 5xx.
     */
    private static void mostrarError(RestClientResponseException e) {
        System.out.println("Código: " + e.getStatusCode());
        System.out.println("  Respuesta: " + e.getResponseBodyAsString());
    }
}
