package es.uco.pw.helloworld.client;

import java.util.Arrays;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import es.uco.pw.helloworld.model.domain.api.CentroEducativoApiDTO;
import es.uco.pw.helloworld.model.domain.api.SolicitudVisitaApiDTO;
import es.uco.pw.helloworld.model.domain.api.VisitaAsignadaApiDTO;

/**
 * Cliente Java de pruebas que invoca mediante {@link RestTemplate} los endpoints
 * de la API REST de visitas escolares (Semana 1: peticiones GET y POST),
 * verificando tanto casos exitosos como escenarios de error.
 */
public class ClienteVisitaAPI {

    private static final String BASE_URL = "http://localhost:8080/api/visitas";

    /**
     * Punto de entrada principal para ejecutar la batería de pruebas sobre la API.
     * Requiere que la aplicación Spring Boot esté arrancada en el puerto 8080.
     *
     * @param args Argumentos de línea de comandos (no utilizados).
     */
    public static void main(String[] args) {
        RestTemplate rest = new RestTemplate();
        probarPostCentros(rest);
        probarPostSolicitudes(rest);
        probarGetVisitasPorCentro(rest);
        probarGetVisitasPorMonitor(rest);
        probarGetCentrosConVisitas(rest);
    }

    /**
     * Prueba la creación de un centro educativo (POST /api/visitas/centros)
     * con un caso válido y dos casos de error (código duplicado y datos inválidos).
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
            System.out.println("Error esperado si ya existía previamente: " + e.getStatusCode());
        }

        System.out.println("\n==== 2. POST /api/visitas/centros (ERROR: CÓDIGO DUPLICADO) ====");
        try {
            rest.postForEntity(BASE_URL + "/centros", nuevoCentro, CentroEducativoApiDTO.class);
        } catch (HttpClientErrorException e) {
            System.out.println("Error capturado correctamente -> " + e.getStatusCode());
        }

        System.out.println("\n==== 3. POST /api/visitas/centros (ERROR: CÓDIGO > 8 CHARS / EMAIL INVÁLIDO) ====");
        CentroEducativoApiDTO centroInvalido = new CentroEducativoApiDTO(
                "CODIGO_DEMASIADO_LARGO", "", "Calle Falsa", "Luis", "Gómez", "correo-sin-arroba");
        try {
            rest.postForEntity(BASE_URL + "/centros", centroInvalido, CentroEducativoApiDTO.class);
        } catch (HttpClientErrorException e) {
            System.out.println("Error capturado correctamente -> " + e.getStatusCode());
        }
    }

    /**
     * Prueba la creación de una solicitud de visita sin monitor (POST /api/visitas/solicitudes)
     * con un caso válido y dos casos de error (centro no registrado y día/estudiantes inválidos).
     *
     * @param rest Cliente HTTP {@link RestTemplate}.
     */
    private static void probarPostSolicitudes(RestTemplate rest) {
        System.out.println("\n==== 4. POST /api/visitas/solicitudes (VÁLIDO - SIN MONITOR) ====");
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
        } catch (HttpClientErrorException e) {
            System.out.println("Error inesperado: " + e.getStatusCode());
        }

        System.out.println("\n==== 5. POST /api/visitas/solicitudes (ERROR: CENTRO NO REGISTRADO) ====");
        SolicitudVisitaApiDTO solicitudCentroInexistente = new SolicitudVisitaApiDTO(
                "CEN-9999",
                20,
                "PRIMARIA",
                Arrays.asList("MARTES"));
        try {
            rest.postForEntity(BASE_URL + "/solicitudes", solicitudCentroInexistente, SolicitudVisitaApiDTO.class);
        } catch (HttpClientErrorException e) {
            System.out.println("Error capturado correctamente -> " + e.getStatusCode());
        }

        System.out.println("\n==== 6. POST /api/visitas/solicitudes (ERROR: DÍA INVÁLIDO Y 0 ALUMNOS) ====");
        SolicitudVisitaApiDTO solicitudInvalida = new SolicitudVisitaApiDTO(
                "CEN-5678",
                0,
                "BACHILLERATO",
                Arrays.asList("SABADO"));
        try {
            rest.postForEntity(BASE_URL + "/solicitudes", solicitudInvalida, SolicitudVisitaApiDTO.class);
        } catch (HttpClientErrorException e) {
            System.out.println("Error capturado correctamente -> " + e.getStatusCode());
        }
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
        for (SolicitudVisitaApiDTO s : lista) {
            System.out.println("  -> " + s);
        }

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
        System.out.println("\n==== 9. GET /api/visitas/monitor/2 (VÁLIDO) ====");
        ResponseEntity<VisitaAsignadaApiDTO[]> response = rest.getForEntity(
                BASE_URL + "/monitor/{id}", VisitaAsignadaApiDTO[].class, 2L);
        List<VisitaAsignadaApiDTO> visitas = Arrays.asList(response.getBody());
        System.out.println("Código HTTP: " + response.getStatusCode() + " | Visitas asignadas: " + visitas.size());
        for (VisitaAsignadaApiDTO v : visitas) {
            System.out.println("  -> " + v);
        }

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
        for (CentroEducativoApiDTO c : centros) {
            System.out.println("  -> " + c);
        }
    }
}