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
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import es.uco.pw.helloworld.model.domain.api.CentroEducativoApiDTO;
import es.uco.pw.helloworld.model.domain.api.SolicitudVisitaApiDTO;
import es.uco.pw.helloworld.model.domain.api.VisitaAsignadaApiDTO;
import es.uco.pw.helloworld.repository.VisitaApiRepository;

/**
 * Controlador REST encargado de gestionar las operaciones sobre visitas escolares
 * y centros educativos (Semana 1: consultas GET y creaciones POST)
 */
@RestController
@RequestMapping(path = "/api/visitas", produces = "application/json")
public class VisitaRestController 
{
    private static final Set<String> DIAS_VALIDOS = Set.of("LUNES", "MARTES", "MIERCOLES", "JUEVES", "VIERNES");
    private final VisitaApiRepository visitaApiRepository;

    /**
     * Constructor que inyecta el repositorio de visitas escolares
     *
     * @param visitaApiRepository Repositorio de acceso a datos de visitas
     */
    public VisitaRestController(VisitaApiRepository visitaApiRepository) 
    {
        this.visitaApiRepository = visitaApiRepository;
    }

    /**
     * Obtiene la lista de visitas solicitadas por un centro educativo concreto
     *
     * @param codigoCentro Código identificador del centro educativo (hasta 8 caracteres)
     * @return {@code 200 OK} con la lista de solicitudes del centro, o {@code 404 NOT_FOUND} si el centro educativo no está registrado
     */
    @GetMapping("/centro/{codigoCentro}")
    public ResponseEntity<List<SolicitudVisitaApiDTO>> getVisitasByCentro(@PathVariable String codigoCentro) 
    {
        if (codigoCentro == null || !visitaApiRepository.existeCentro(codigoCentro.trim())) 
        {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

        List<SolicitudVisitaApiDTO> solicitudes = visitaApiRepository.findSolicitudesByCentro(codigoCentro.trim());
        return new ResponseEntity<>(solicitudes, HttpStatus.OK);
    }

    /**
     * Obtiene la lista de visitas asignadas a un monitor específico
     *
     * @param monitorId Identificador único del monitor
     * @return {@code 200 OK} con las visitas asignadas al monitor, o {@code 404 NOT_FOUND}
     *         si el trabajador no existe o no pertenece a la categoría MONITOR
     */
    @GetMapping("/monitor/{monitorId}")
    public ResponseEntity<List<VisitaAsignadaApiDTO>> getVisitasByMonitor(@PathVariable Long monitorId) 
    {
        if (monitorId == null || !visitaApiRepository.existeMonitor(monitorId)) 
        {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

        List<VisitaAsignadaApiDTO> visitas = visitaApiRepository.findVisitasByMonitor(monitorId);
        return new ResponseEntity<>(visitas, HttpStatus.OK);
    }

    /**
     * Obtiene la lista de centros educativos que han solicitado al menos una visita escolar
     *
     * @return {@code 200 OK} con la lista de centros educativos solicitantes
     */
    @GetMapping("/centros")
    public ResponseEntity<List<CentroEducativoApiDTO>> getCentrosConVisitas() 
    {
        List<CentroEducativoApiDTO> centros = visitaApiRepository.findCentrosConVisitas();
        return new ResponseEntity<>(centros, HttpStatus.OK);
    }

    /**
     * Registra un nuevo centro educativo en el sistema
     *
     * @param centro Objeto JSON con los datos del centro educativo a crear
     * @return {@code 201 CREATED} con el centro creado; {@code 422 UNPROCESSABLE_ENTITY} si faltan campos obligatorios, el formato es inválido o el código ya existe;
     *         {@code 500 INTERNAL_SERVER_ERROR} si falla la inserción en base de datos
     */
    @PostMapping(path = "/centros", consumes = "application/json")
    public ResponseEntity<CentroEducativoApiDTO> postCentroEducativo(@RequestBody CentroEducativoApiDTO centro) 
    {
        if (!esCentroValido(centro)) 
        {
            return new ResponseEntity<>(centro, HttpStatus.UNPROCESSABLE_CONTENT);
        }

        centro.setCodigo(centro.getCodigo().trim());
        centro.setNombre(centro.getNombre().trim());
        centro.setDireccion(centro.getDireccion().trim());
        centro.setProfesorNombre(centro.getProfesorNombre().trim());
        centro.setProfesorApellidos(centro.getProfesorApellidos().trim());
        centro.setProfesorEmail(centro.getProfesorEmail().trim());

        if (visitaApiRepository.existeCentro(centro.getCodigo())) 
        {
            return new ResponseEntity<>(centro, HttpStatus.UNPROCESSABLE_CONTENT);
        }

        boolean creado = visitaApiRepository.addCentroEducativo(centro);
        if (creado) 
        {
            return new ResponseEntity<>(centro, HttpStatus.CREATED);
        }
        return new ResponseEntity<>(centro, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    /**
     * Crea una nueva solicitud de visita para un centro educativo ya registrado,
     * dejándola en estado PENDIENTE sin asignarle ningún monitor
     *
     * @param solicitud Objeto JSON con el código del centro, número de estudiantes, nivel educativo y días preferibles
     * @return {@code 201 CREATED} con la solicitud creada; {@code 404 NOT_FOUND} si el centro
     *         educativo no está registrado; {@code 422 UNPROCESSABLE_ENTITY} si los datos o días
     *         no son válidos; {@code 500 INTERNAL_SERVER_ERROR} si ocurre un error al guardar
     */
    @PostMapping(path = "/solicitudes", consumes = "application/json")
    public ResponseEntity<SolicitudVisitaApiDTO> postSolicitudVisita(@RequestBody SolicitudVisitaApiDTO solicitud) 
    {
        if (solicitud == null || esVacio(solicitud.getCodigoCentro()) || solicitud.getNumeroEstudiantes() == null || solicitud.getNumeroEstudiantes() <= 0 || esVacio(solicitud.getNivelEducativo()) || solicitud.getDiasPreferibles() == null || solicitud.getDiasPreferibles().isEmpty()) 
        {
            return new ResponseEntity<>(solicitud, HttpStatus.UNPROCESSABLE_CONTENT);
        }

        List<String> diasNormalizados = normalizarYValidarDias(solicitud.getDiasPreferibles());
        if (diasNormalizados == null) 
        {
            return new ResponseEntity<>(solicitud, HttpStatus.UNPROCESSABLE_CONTENT);
        }

        String codigoCentro = solicitud.getCodigoCentro().trim();
        if (!visitaApiRepository.existeCentro(codigoCentro)) 
        {
            return new ResponseEntity<>(solicitud, HttpStatus.NOT_FOUND);
        }

        solicitud.setCodigoCentro(codigoCentro);
        solicitud.setNivelEducativo(solicitud.getNivelEducativo().trim());

        SolicitudVisitaApiDTO creada = visitaApiRepository.addSolicitudSinMonitor(solicitud, diasNormalizados);
        if (creada != null) 
        {
            return new ResponseEntity<>(creada, HttpStatus.CREATED);
        }
        return new ResponseEntity<>(solicitud, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    private boolean esCentroValido(CentroEducativoApiDTO centro) 
    {
        if (centro == null || esVacio(centro.getCodigo()) || esVacio(centro.getNombre()) || esVacio(centro.getDireccion()) || esVacio(centro.getProfesorNombre()) || esVacio(centro.getProfesorApellidos()) || esVacio(centro.getProfesorEmail())) 
        {
            return false;
        }
        if (centro.getCodigo().trim().length() > 8) 
        {
            return false;
        }
        return centro.getProfesorEmail().contains("@");
    }

    private List<String> normalizarYValidarDias(List<String> dias) 
    {
        Set<String> unicos = new LinkedHashSet<>();
        for (String dia : dias) 
        {
            if (dia == null) 
            {
                return null;
            }
            String normalizado = dia.trim().toUpperCase();
            if (!DIAS_VALIDOS.contains(normalizado)) 
            {
                return null;
            }
            unicos.add(normalizado);
        }
        return new ArrayList<>(unicos);
    }

    private boolean esVacio(String texto) 
    {
        return texto == null || texto.trim().isEmpty();
    }

/**
     * Modifica parcialmente las características de una solicitud de visita existente
     * (número de estudiantes y/o nivel educativo)
     *
     * @param id        Identificador de la solicitud de visita
     * @param request   Objeto JSON con los campos a actualizar
     * @return {@code 200 OK} con la solicitud actualizada; {@code 404 NOT_FOUND} si la solicitud
     *         no existe; {@code 422 UNPROCESSABLE_ENTITY} si no se envía ningún campo válido o
     *         los valores incumplen las restricciones
     */
    @PatchMapping(path = "/solicitudes/{id}", consumes = "application/json")
    public ResponseEntity<SolicitudVisitaApiDTO> patchCaracteristicasSolicitud(@PathVariable Long id, @RequestBody SolicitudVisitaApiDTO request) 
    {
        SolicitudVisitaApiDTO actual = visitaApiRepository.findSolicitudById(id);
        if (actual == null) 
        {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

        if (request == null || (request.getNumeroEstudiantes() == null && request.getNivelEducativo() == null)) 
        {
            return new ResponseEntity<>(actual, HttpStatus.UNPROCESSABLE_CONTENT);
        }

        Integer nuevoNumero = actual.getNumeroEstudiantes();
        if (request.getNumeroEstudiantes() != null) 
            {
            if (request.getNumeroEstudiantes() <= 0) 
            {
                return new ResponseEntity<>(actual, HttpStatus.UNPROCESSABLE_CONTENT);
            }
            nuevoNumero = request.getNumeroEstudiantes();
        }

        String nuevoNivel = actual.getNivelEducativo();
        if (request.getNivelEducativo() != null) 
            {
            if (esVacio(request.getNivelEducativo())) 
            {
                return new ResponseEntity<>(actual, HttpStatus.UNPROCESSABLE_CONTENT);
            }
            nuevoNivel = request.getNivelEducativo().trim();
        }

        boolean actualizado = visitaApiRepository.updateSolicitudCaracteristicas(id, nuevoNumero, nuevoNivel);
        if (actualizado) 
        {
            return new ResponseEntity<>(visitaApiRepository.findSolicitudById(id), HttpStatus.OK);
        }
        return new ResponseEntity<>(actual, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    /**
     * Modifica los días de la semana preferibles de una solicitud de visita,
     * garantizando que tras el cambio permanezca al menos un día válido seleccionado
     *
     * @param id      Identificador de la solicitud de visita
     * @param request Objeto JSON que contiene la nueva lista {@code diasPreferibles}
     * @return {@code 200 OK} con la solicitud actualizada; {@code 404 NOT_FOUND} si la solicitud
     *         no existe; {@code 422 UNPROCESSABLE_ENTITY} si la lista queda vacía o contiene días no válidos
     */
    @PatchMapping(path = "/solicitudes/{id}/dias", consumes = "application/json")
    public ResponseEntity<SolicitudVisitaApiDTO> patchDiasPreferiblesSolicitud(@PathVariable Long id, @RequestBody SolicitudVisitaApiDTO request) 
    {
        SolicitudVisitaApiDTO actual = visitaApiRepository.findSolicitudById(id);
        if (actual == null) 
        {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

        if (request == null || request.getDiasPreferibles() == null || request.getDiasPreferibles().isEmpty()) 
        {
            return new ResponseEntity<>(actual, HttpStatus.UNPROCESSABLE_CONTENT);
        }

        List<String> diasNormalizados = normalizarYValidarDias(request.getDiasPreferibles());
        if (diasNormalizados == null || diasNormalizados.isEmpty()) 
        {
            return new ResponseEntity<>(actual, HttpStatus.UNPROCESSABLE_CONTENT);
        }

        boolean actualizado = visitaApiRepository.updateDiasPreferibles(id, diasNormalizados);
        if (actualizado) 
        {
            return new ResponseEntity<>(visitaApiRepository.findSolicitudById(id), HttpStatus.OK);
        }
        return new ResponseEntity<>(actual, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    /**
     * Cambia el monitor asignado a una visita escolar activa, verificando que el nuevo
     * monitor existe, tiene disponibilidad en el día inicialmente asignado y no tiene
     * otra visita activa ese mismo día
     *
     * @param id      Identificador de la visita asignada ({@code visitas_asignadas.id})
     * @param request Objeto JSON con el campo {@code monitorId} del nuevo monitor
     * @return {@code 200 OK} con la visita actualizada; {@code 404 NOT_FOUND} si la visita o el
     *         nuevo monitor no existen; {@code 422 UNPROCESSABLE_ENTITY} si la visita no está activa,
     *         el monitor no trabaja ese día o ya tiene otra visita asignada ese día
     */
    @PatchMapping(path = "/{id}/monitor", consumes = "application/json")
    public ResponseEntity<VisitaAsignadaApiDTO> patchMonitorVisita(@PathVariable Long id, @RequestBody VisitaAsignadaApiDTO request) 
    {
        VisitaAsignadaApiDTO visitaActual = visitaApiRepository.findVisitaAsignadaById(id);
        if (visitaActual == null) 
        {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

        if (!"ACTIVA".equalsIgnoreCase(visitaActual.getEstado())) 
        {
            return new ResponseEntity<>(visitaActual, HttpStatus.UNPROCESSABLE_CONTENT);
        }

        if (request == null || request.getMonitorId() == null) 
        {
            return new ResponseEntity<>(visitaActual, HttpStatus.UNPROCESSABLE_CONTENT);
        }

        Long nuevoMonitorId = request.getMonitorId();
        if (!visitaApiRepository.existeMonitor(nuevoMonitorId)) 
        {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

        String diaAsignado = visitaActual.getDiaAsignado();
        if (!visitaApiRepository.tieneMonitorDisponibilidadEnDia(nuevoMonitorId, diaAsignado)) 
        {
            return new ResponseEntity<>(visitaActual, HttpStatus.UNPROCESSABLE_CONTENT);
        }

        if (visitaApiRepository.estaMonitorOcupadoEnDia(nuevoMonitorId, diaAsignado, id)) 
        {
            return new ResponseEntity<>(visitaActual, HttpStatus.UNPROCESSABLE_CONTENT);
        }

        boolean actualizado = visitaApiRepository.updateMonitorVisita(id, nuevoMonitorId);
        if (actualizado) 
        {
            return new ResponseEntity<>(visitaApiRepository.findVisitaAsignadaById(id), HttpStatus.OK);
        }
        return new ResponseEntity<>(visitaActual, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    /**
     * Cancela mediante borrado físico una solicitud de visita que aún no tenga
     * ningún monitor asignado
     *
     * @param id Identificador de la solicitud de visita a cancelar
     * @return {@code 204 NO_CONTENT} si se elimina correctamente; {@code 404 NOT_FOUND} si la
     *         solicitud no existe; {@code 422 UNPROCESSABLE_ENTITY} si ya tiene un monitor asignado
     */
    @DeleteMapping("/solicitudes/{id}")
    public ResponseEntity<Void> deleteSolicitudSinMonitor(@PathVariable Long id) 
    {
        SolicitudVisitaApiDTO actual = visitaApiRepository.findSolicitudById(id);
        if (actual == null) 
        {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

        if (!"PENDIENTE".equalsIgnoreCase(actual.getEstado()) || visitaApiRepository.tieneSolicitudMonitorAsignado(id)) 
        {
            return new ResponseEntity<>(HttpStatus.UNPROCESSABLE_CONTENT);
        }

        boolean eliminada = visitaApiRepository.deleteSolicitudSinMonitor(id);
        if (eliminada) 
        {
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
    }
}