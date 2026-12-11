package es.uco.pw.helloworld.controller.api;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.uco.pw.helloworld.model.domain.api.CentroEducativoApiDTO;
import es.uco.pw.helloworld.model.domain.api.SolicitudVisitaApiDTO;
import es.uco.pw.helloworld.model.domain.api.VisitaAsignadaApiDTO;
import es.uco.pw.helloworld.repository.VisitaApiRepository;

/**
 * Controlador REST encargado de gestionar las operaciones sobre visitas escolares
 * y centros educativos (Semana 1: consultas GET y creaciones POST).
 */
@RestController
@RequestMapping(path = "/api/visitas", produces = "application/json")
public class VisitaRestController {

    private static final Set<String> DIAS_VALIDOS = Set.of(
            "LUNES", "MARTES", "MIERCOLES", "JUEVES", "VIERNES");

    private final VisitaApiRepository visitaApiRepository;

    /**
     * Constructor que inyecta el repositorio de visitas escolares.
     *
     * @param visitaApiRepository Repositorio de acceso a datos de visitas.
     */
    public VisitaRestController(VisitaApiRepository visitaApiRepository) {
        this.visitaApiRepository = visitaApiRepository;
    }

    /**
     * Obtiene la lista de visitas solicitadas por un centro educativo concreto.
     *
     * @param codigoCentro Código identificador del centro educativo (hasta 8 caracteres).
     * @return {@code 200 OK} con la lista de solicitudes del centro, o {@code 404 NOT_FOUND}
     *         si el centro educativo no está registrado.
     */
    @GetMapping("/centro/{codigoCentro}")
    public ResponseEntity<List<SolicitudVisitaApiDTO>> getVisitasByCentro(@PathVariable String codigoCentro) {
        if (codigoCentro == null || !visitaApiRepository.existeCentro(codigoCentro.trim())) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

        List<SolicitudVisitaApiDTO> solicitudes = visitaApiRepository.findSolicitudesByCentro(codigoCentro.trim());
        return new ResponseEntity<>(solicitudes, HttpStatus.OK);
    }

    /**
     * Obtiene la lista de visitas asignadas a un monitor específico.
     *
     * @param monitorId Identificador único del monitor.
     * @return {@code 200 OK} con las visitas asignadas al monitor, o {@code 404 NOT_FOUND}
     *         si el trabajador no existe o no pertenece a la categoría MONITOR.
     */
    @GetMapping("/monitor/{monitorId}")
    public ResponseEntity<List<VisitaAsignadaApiDTO>> getVisitasByMonitor(@PathVariable Long monitorId) {
        if (monitorId == null || !visitaApiRepository.existeMonitor(monitorId)) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

        List<VisitaAsignadaApiDTO> visitas = visitaApiRepository.findVisitasByMonitor(monitorId);
        return new ResponseEntity<>(visitas, HttpStatus.OK);
    }

    /**
     * Obtiene la lista de centros educativos que han solicitado al menos una visita escolar.
     *
     * @return {@code 200 OK} con la lista de centros educativos solicitantes.
     */
    @GetMapping("/centros")
    public ResponseEntity<List<CentroEducativoApiDTO>> getCentrosConVisitas() {
        List<CentroEducativoApiDTO> centros = visitaApiRepository.findCentrosConVisitas();
        return new ResponseEntity<>(centros, HttpStatus.OK);
    }

    /**
     * Registra un nuevo centro educativo en el sistema.
     *
     * @param centro Objeto JSON con los datos del centro educativo a crear.
     * @return {@code 201 CREATED} con el centro creado; {@code 422 UNPROCESSABLE_ENTITY} si faltan
     *         campos obligatorios, el formato es inválido o el código ya existe;
     *         {@code 500 INTERNAL_SERVER_ERROR} si falla la inserción en base de datos.
     */
    @PostMapping(path = "/centros", consumes = "application/json")
    public ResponseEntity<CentroEducativoApiDTO> postCentroEducativo(@RequestBody CentroEducativoApiDTO centro) {
        if (!esCentroValido(centro)) {
            return new ResponseEntity<>(centro, HttpStatus.UNPROCESSABLE_ENTITY);
        }

        centro.setCodigo(centro.getCodigo().trim());
        centro.setNombre(centro.getNombre().trim());
        centro.setDireccion(centro.getDireccion().trim());
        centro.setProfesorNombre(centro.getProfesorNombre().trim());
        centro.setProfesorApellidos(centro.getProfesorApellidos().trim());
        centro.setProfesorEmail(centro.getProfesorEmail().trim());

        if (visitaApiRepository.existeCentro(centro.getCodigo())) {
            return new ResponseEntity<>(centro, HttpStatus.UNPROCESSABLE_ENTITY);
        }

        boolean creado = visitaApiRepository.addCentroEducativo(centro);
        if (creado) {
            return new ResponseEntity<>(centro, HttpStatus.CREATED);
        }
        return new ResponseEntity<>(centro, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    /**
     * Crea una nueva solicitud de visita para un centro educativo ya registrado,
     * dejándola en estado PENDIENTE sin asignarle ningún monitor.
     *
     * @param solicitud Objeto JSON con el código del centro, número de estudiantes,
     *                  nivel educativo y días preferibles.
     * @return {@code 201 CREATED} con la solicitud creada; {@code 404 NOT_FOUND} si el centro
     *         educativo no está registrado; {@code 422 UNPROCESSABLE_ENTITY} si los datos o días
     *         no son válidos; {@code 500 INTERNAL_SERVER_ERROR} si ocurre un error al guardar.
     */
    @PostMapping(path = "/solicitudes", consumes = "application/json")
    public ResponseEntity<SolicitudVisitaApiDTO> postSolicitudVisita(@RequestBody SolicitudVisitaApiDTO solicitud) {
        if (solicitud == null
                || esVacio(solicitud.getCodigoCentro())
                || solicitud.getNumeroEstudiantes() == null
                || solicitud.getNumeroEstudiantes() <= 0
                || esVacio(solicitud.getNivelEducativo())
                || solicitud.getDiasPreferibles() == null
                || solicitud.getDiasPreferibles().isEmpty()) {
            return new ResponseEntity<>(solicitud, HttpStatus.UNPROCESSABLE_ENTITY);
        }

        List<String> diasNormalizados = normalizarYValidarDias(solicitud.getDiasPreferibles());
        if (diasNormalizados == null) {
            return new ResponseEntity<>(solicitud, HttpStatus.UNPROCESSABLE_ENTITY);
        }

        String codigoCentro = solicitud.getCodigoCentro().trim();
        if (!visitaApiRepository.existeCentro(codigoCentro)) {
            return new ResponseEntity<>(solicitud, HttpStatus.NOT_FOUND);
        }

        solicitud.setCodigoCentro(codigoCentro);
        solicitud.setNivelEducativo(solicitud.getNivelEducativo().trim());

        SolicitudVisitaApiDTO creada = visitaApiRepository.addSolicitudSinMonitor(solicitud, diasNormalizados);
        if (creada != null) {
            return new ResponseEntity<>(creada, HttpStatus.CREATED);
        }
        return new ResponseEntity<>(solicitud, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    private boolean esCentroValido(CentroEducativoApiDTO centro) {
        if (centro == null
                || esVacio(centro.getCodigo())
                || esVacio(centro.getNombre())
                || esVacio(centro.getDireccion())
                || esVacio(centro.getProfesorNombre())
                || esVacio(centro.getProfesorApellidos())
                || esVacio(centro.getProfesorEmail())) {
            return false;
        }
        if (centro.getCodigo().trim().length() > 8) {
            return false;
        }
        return centro.getProfesorEmail().contains("@");
    }

    private List<String> normalizarYValidarDias(List<String> dias) {
        Set<String> unicos = new LinkedHashSet<>();
        for (String dia : dias) {
            if (dia == null) {
                return null;
            }
            String normalizado = dia.trim().toUpperCase();
            if (!DIAS_VALIDOS.contains(normalizado)) {
                return null;
            }
            unicos.add(normalizado);
        }
        return new ArrayList<>(unicos);
    }

    private boolean esVacio(String texto) {
        return texto == null || texto.trim().isEmpty();
    }
}