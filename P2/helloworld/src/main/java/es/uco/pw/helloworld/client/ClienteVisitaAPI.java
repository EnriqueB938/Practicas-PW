package es.uco.pw.helloworld.client;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import es.uco.pw.helloworld.model.domain.api.CentroEducativoApiDTO;
import es.uco.pw.helloworld.model.domain.api.SolicitudVisitaApiDTO;
import es.uco.pw.helloworld.model.domain.api.VisitaAsignadaApiDTO;

/**
 * Cliente Java de pruebas que invoca mediante {@link RestTemplate} todos los endpoints
 * de la API REST de visitas escolares (Semana 1: GET/POST y Semana 2: PATCH/DELETE),
 * verificando tanto casos exitosos como escenarios de error.
 */
public class ClienteVisitaAPI {

    private static final String BASE_URL = "http://localhost:8080/api/visitas";

    /**
     * Punto de entrada principal para ejecutar la batería completa de pruebas.
     * Requiere que la aplicación Spring Boot esté arrancada en el puerto 8080.
     *
     * @param args Argumentos de línea de comandos (no utilizados).
     */
    public static void main(String[] args) {
        RestTemplate rest = new RestTemplate();
        rest.setRequestFactory(new HttpComponentsClientHttpRequestFactory());

        // Semana 1: GET y POST
        probarPostCentros(rest);
        Long idSolicitudPrueba = probarPostSolicitudes(rest);
        probarGetVisitasPorCentro(rest);
        probarGetVisitasPorMonitor(rest);
        probarGetCentrosConVisitas(rest);

        // Semana 2: PATCH y DELETE
        probarPatchCaracteristicas(rest, idSolicitudPrueba);
        probarPatchDiasPreferibles(rest, idSolicitudPrueba);
        probarPatchMonitorVisita(rest);
        probarDeleteSolicitudSinMonitor(rest, idSolicitudPrueba);
    }

    /**
     * Prueba la creación de un centro educativo (POST /api/visitas/centros).
     *
     * @param rest Cliente HTTP {@link RestTemplate}.
     */
    private static void probarPostCentros(RestTemplate rest) {
        System.out.println("==== 1. POST /api/visitas/centros (VÁLIDO) ====");
        CentroEducativoApiDTO nuevoCentro = new CentroEducativoApiDTO(
                "CEN-5678",
                "IES Galileo Galilei",
                "Avenida de la Ciencia 12",
                "Antonio",
                "Molina",
                "amolina@iesgalileo.es");
        try {
            ResponseEntity<CentroEducativoApiDTO> response = rest.postForEntity(
                    BASE_URL + "/centros", nuevoCentro, CentroEducativoApiDTO.class);
            System.out.println("Código HTTP: " + response.getStatusCode());
            System.out.println("Centro creado: " + response.getBody());
        } catch (HttpClientErrorException e) {
            System.out.println("Centro ya existente (código capturado): " + e.getStatusCode());
        }

        System.out.println("\n==== 2. POST /api/visitas/centros (ERROR: CÓDIGO DUPLICADO) ====");
        try {
            rest.postForEntity(BASE_URL + "/centros", nuevoCentro, CentroEducativoApiDTO.class);
        } catch (HttpClientErrorException e) {
            System.out.println("Error capturado correctamente -> " + e.getStatusCode());
        }

        System.out.println("\n==== 3. POST /api/visitas/centros (ERROR: DATOS INVÁLIDOS) ====");
        CentroEducativoApiDTO centroInvalido = new CentroEducativoApiDTO(
                "CODIGO_LARGO", "", "Calle Falsa", "Luis", "Gómez", "correo-sin-arroba");
        try {
            rest.postForEntity(BASE_URL + "/centros", centroInvalido, CentroEducativoApiDTO.class);
        } catch (HttpClientErrorException e) {
            System.out.println("Error capturado correctamente -> " + e.getStatusCode());
        }
    }

    /**
     * Prueba la creación de una solicitud de visita sin monitor (POST /api/visitas/solicitudes).
     *
     * @param rest Cliente HTTP {@link RestTemplate}.
     * @return Identificador de la solicitud creada para reutilizarla en las pruebas PATCH y DELETE.
     */
    private static Long probarPostSolicitudes(RestTemplate rest) {
        System.out.println("\n==== 4. POST /api/visitas/solicitudes (VÁLIDO - SIN MONITOR) ====");
        Long idCreada = null;
        SolicitudVisitaApiDTO nuevaSolicitud = new SolicitudVisitaApiDTO(
                "CEN-5678",
                30,
                "ESO",
                Arrays.asList("LUNES", "MIERCOLES"));
        try {
            ResponseEntity<SolicitudVisitaApiDTO> response = rest.postForEntity(
                    BASE_URL + "/solicitudes", nuevaSolicitud, SolicitudVisitaApiDTO.class);
            System.out.println("Código HTTP: " + response.getStatusCode());
            System.out.println("Solicitud creada: " + response.getBody());
            if (response.getBody() != null) {
                idCreada = response.getBody().getId();
            }
        } catch (HttpClientErrorException e) {
            System.out.println("Error inesperado: " + e.getStatusCode());
        }

        System.out.println("\n==== 5. POST /api/visitas/solicitudes (ERROR: CENTRO NO REGISTRADO) ====");
        SolicitudVisitaApiDTO solicitudCentroInexistente = new SolicitudVisitaApiDTO(
                "CEN-9999", 20, "PRIMARIA", Arrays.asList("MARTES"));
        try {
            rest.postForEntity(BASE_URL + "/solicitudes", solicitudCentroInexistente, SolicitudVisitaApiDTO.class);
        } catch (HttpClientErrorException e) {
            System.out.println("Error capturado correctamente -> " + e.getStatusCode());
        }

        System.out.println("\n==== 6. POST /api/visitas/solicitudes (ERROR: DÍA INVÁLIDO Y 0 ALUMNOS) ====");
        SolicitudVisitaApiDTO solicitudInvalida = new SolicitudVisitaApiDTO(
                "CEN-5678", 0, "BACHILLERATO", Arrays.asList("SABADO"));
        try {
            rest.postForEntity(BASE_URL + "/solicitudes", solicitudInvalida, SolicitudVisitaApiDTO.class);
        } catch (HttpClientErrorException e) {
            System.out.println("Error capturado correctamente -> " + e.getStatusCode());
        }

        return idCreada;
    }

    /**
     * Prueba la obtención de visitas solicitadas por un centro educativo (GET /api/visitas/centro/{codigo}).
     *
     * @param rest Cliente HTTP {@link RestTemplate}.
     */
    private static void probarGetVisitasPorCentro(RestTemplate rest) {
        System.out.println("\n==== 7. GET /api/visitas/centro/CEN-5678 (VÁLIDO) ====");
        ResponseEntity<SolicitudVisitaApiDTO[]> response = rest.getForEntity(
                BASE_URL + "/centro/{codigo}", SolicitudVisitaApiDTO[].class, "CEN-5678");
        List<SolicitudVisitaApiDTO> lista = Arrays.asList(response.getBody());
        System.out.println("Código HTTP: " + response.getStatusCode() + " | Total solicitudes: " + lista.size());

        System.out.println("\n==== 8. GET /api/visitas/centro/CEN-0000 (ERROR: CENTRO INEXISTENTE) ====");
        try {
            rest.getForEntity(BASE_URL + "/centro/{codigo}", SolicitudVisitaApiDTO[].class, "CEN-0000");
        } catch (HttpClientErrorException e) {
            System.out.println("Error capturado correctamente -> " + e.getStatusCode());
        }
    }

    /**
     * Prueba la obtención de visitas asignadas a un monitor (GET /api/visitas/monitor/{id}).
     *
     * @param rest Cliente HTTP {@link RestTemplate}.
     */
    private static void probarGetVisitasPorMonitor(RestTemplate rest) {
        System.out.println("\n==== 9. GET /api/visitas/monitor/1 (VÁLIDO) ====");
        ResponseEntity<VisitaAsignadaApiDTO[]> response = rest.getForEntity(
                BASE_URL + "/monitor/{id}", VisitaAsignadaApiDTO[].class, 1L);
        List<VisitaAsignadaApiDTO> visitas = Arrays.asList(response.getBody());
        System.out.println("Código HTTP: " + response.getStatusCode() + " | Visitas asignadas: " + visitas.size());

        System.out.println("\n==== 10. GET /api/visitas/monitor/999 (ERROR: MONITOR INEXISTENTE) ====");
        try {
            rest.getForEntity(BASE_URL + "/monitor/{id}", VisitaAsignadaApiDTO[].class, 999L);
        } catch (HttpClientErrorException e) {
            System.out.println("Error capturado correctamente -> " + e.getStatusCode());
        }
    }

    /**
     * Prueba la obtención de los centros educativos que han solicitado alguna visita (GET /api/visitas/centros).
     *
     * @param rest Cliente HTTP {@link RestTemplate}.
     */
    private static void probarGetCentrosConVisitas(RestTemplate rest) {
        System.out.println("\n==== 11. GET /api/visitas/centros (VÁLIDO) ====");
        ResponseEntity<CentroEducativoApiDTO[]> response = rest.getForEntity(
                BASE_URL + "/centros", CentroEducativoApiDTO[].class);
        List<CentroEducativoApiDTO> centros = Arrays.asList(response.getBody());
        System.out.println("Código HTTP: " + response.getStatusCode() + " | Centros con visitas: " + centros.size());
    }

    /**
     * Prueba la modificación parcial de características de una solicitud (PATCH /api/visitas/solicitudes/{id}).
     *
     * @param rest        Cliente HTTP {@link RestTemplate}.
     * @param solicitudId Identificador de la solicitud sobre la que probar.
     */
    private static void probarPatchCaracteristicas(RestTemplate rest, Long solicitudId) {
        System.out.println("\n==== 12. PATCH /api/visitas/solicitudes/" + solicitudId + " (VÁLIDO) ====");
        SolicitudVisitaApiDTO patchValido = new SolicitudVisitaApiDTO();
        patchValido.setNumeroEstudiantes(42);
        patchValido.setNivelEducativo("BACHILLERATO");
        SolicitudVisitaApiDTO actualizada = rest.patchForObject(
                BASE_URL + "/solicitudes/{id}", patchValido, SolicitudVisitaApiDTO.class, solicitudId);
        System.out.println("Solicitud actualizada: " + actualizada);

        System.out.println("\n==== 13. PATCH /api/visitas/solicitudes/" + solicitudId + " (ERROR: ALUMNOS <= 0) ====");
        SolicitudVisitaApiDTO patchInvalido = new SolicitudVisitaApiDTO();
        patchInvalido.setNumeroEstudiantes(-5);
        try {
            rest.patchForObject(BASE_URL + "/solicitudes/{id}", patchInvalido, SolicitudVisitaApiDTO.class, solicitudId);
        } catch (HttpClientErrorException e) {
            System.out.println("Error capturado correctamente -> " + e.getStatusCode());
        }
    }

    /**
     * Prueba la modificación de los días preferibles de una solicitud (PATCH /api/visitas/solicitudes/{id}/dias).
     *
     * @param rest        Cliente HTTP {@link RestTemplate}.
     * @param solicitudId Identificador de la solicitud sobre la que probar.
     */
    private static void probarPatchDiasPreferibles(RestTemplate rest, Long solicitudId) {
        System.out.println("\n==== 14. PATCH /api/visitas/solicitudes/" + solicitudId + "/dias (VÁLIDO) ====");
        SolicitudVisitaApiDTO patchDias = new SolicitudVisitaApiDTO();
        patchDias.setDiasPreferibles(Arrays.asList("MARTES", "JUEVES", "VIERNES"));
        SolicitudVisitaApiDTO actualizada = rest.patchForObject(
                BASE_URL + "/solicitudes/{id}/dias", patchDias, SolicitudVisitaApiDTO.class, solicitudId);
        System.out.println("Días actualizados: " + actualizada.getDiasPreferibles());

        System.out.println("\n==== 15. PATCH /api/visitas/solicitudes/" + solicitudId + "/dias (ERROR: LISTA VACÍA) ====");
        SolicitudVisitaApiDTO patchVacio = new SolicitudVisitaApiDTO();
        patchVacio.setDiasPreferibles(Collections.emptyList());
        try {
            rest.patchForObject(BASE_URL + "/solicitudes/{id}/dias", patchVacio, SolicitudVisitaApiDTO.class, solicitudId);
        } catch (HttpClientErrorException e) {
            System.out.println("Error capturado correctamente -> " + e.getStatusCode());
        }
    }

    /**
     * Prueba el cambio de monitor asignado a una visita (PATCH /api/visitas/{id}/monitor),
     * comprobando los casos de visita inexistente y monitor sin disponibilidad.
     *
     * @param rest Cliente HTTP {@link RestTemplate}.
     */
    private static void probarPatchMonitorVisita(RestTemplate rest) {
        System.out.println("\n==== 16. PATCH /api/visitas/999/monitor (ERROR: VISITA INEXISTENTE) ====");
        VisitaAsignadaApiDTO cambioMonitor = new VisitaAsignadaApiDTO();
        cambioMonitor.setMonitorId(2L);
        try {
            rest.patchForObject(BASE_URL + "/{id}/monitor", cambioMonitor, VisitaAsignadaApiDTO.class, 999L);
        } catch (HttpClientErrorException e) {
            System.out.println("Error capturado correctamente -> " + e.getStatusCode());
        }

        // Si existe una visita activa asignada al monitor 1 (ej. id=1 en LUNES/MARTES),
        // intentar cambiarla al monitor 2 (que solo trabaja MIERCOLES-VIERNES) debe dar 422.
        ResponseEntity<VisitaAsignadaApiDTO[]> respMonitor1 = rest.getForEntity(
                BASE_URL + "/monitor/{id}", VisitaAsignadaApiDTO[].class, 1L);
        if (respMonitor1.getBody() != null && respMonitor1.getBody().length > 0) {
            Long visitaId = respMonitor1.getBody()[0].getId();
            System.out.println("\n==== 17. PATCH /api/visitas/" + visitaId + "/monitor (ERROR: MONITOR SIN DISPONIBILIDAD) ====");
            try {
                rest.patchForObject(BASE_URL + "/{id}/monitor", cambioMonitor, VisitaAsignadaApiDTO.class, visitaId);
            } catch (HttpClientErrorException e) {
                System.out.println("Error de disponibilidad capturado correctamente -> " + e.getStatusCode());
            }
        }
    }

    /**
     * Prueba la cancelación física de una solicitud sin monitor (DELETE /api/visitas/solicitudes/{id}).
     *
     * @param rest        Cliente HTTP {@link RestTemplate}.
     * @param solicitudId Identificador de la solicitud sin monitor creada durante la prueba.
     */
    private static void probarDeleteSolicitudSinMonitor(RestTemplate rest, Long solicitudId) {
        System.out.println("\n==== 18. DELETE /api/visitas/solicitudes/" + solicitudId + " (VÁLIDO - SIN MONITOR) ====");
        rest.delete(BASE_URL + "/solicitudes/{id}", solicitudId);
        System.out.println("Solicitud " + solicitudId + " cancelada correctamente (204 NO_CONTENT).");

        System.out.println("\n==== 19. DELETE /api/visitas/solicitudes/" + solicitudId + " (ERROR: YA ELIMINADA / 404) ====");
        try {
            rest.delete(BASE_URL + "/solicitudes/{id}", solicitudId);
        } catch (HttpClientErrorException e) {
            System.out.println("Error capturado correctamente -> " + e.getStatusCode());
        }
    }
}