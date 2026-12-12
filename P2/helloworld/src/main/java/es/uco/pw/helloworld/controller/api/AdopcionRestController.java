package es.uco.pw.helloworld.controller.api;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import es.uco.pw.helloworld.model.domain.AdopcionDTO;
import es.uco.pw.helloworld.model.domain.FallecimientoDTO;
import es.uco.pw.helloworld.repository.AdopcionRepository;
import es.uco.pw.helloworld.repository.AnimalRepository;

/**
 * Controlador REST que ofrece las operaciones de consulta, alta y fallecimiento de adopciones.
 */
@RestController
@RequestMapping(path = "/api/adopciones", produces = "application/json")
public class AdopcionRestController
{
    private final AdopcionRepository adopcionRepository;
    private final AnimalRepository animalRepository;

    /**
     * Construye el controlador con los repositorios necesarios.
     * @param adopcionRepository repositorio de adopciones.
     * @param animalRepository repositorio de animales.
     */
    public AdopcionRestController(AdopcionRepository adopcionRepository,
                                  AnimalRepository animalRepository)
    {
        this.adopcionRepository = adopcionRepository;
        this.animalRepository = animalRepository;
    }

    // GET: adopciones posteriores a una fecha.
    /**
     * Obtiene las adopciones posteriores a una fecha.
     * @param fecha fecha limite de la consulta.
     * @return respuesta HTTP con la lista de adopciones.
     */
    @GetMapping(params = "fecha")
    public ResponseEntity<List<AdopcionDTO>> getAdopcionesPosteriores(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha)
    {
        if (fecha == null)
        {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }

        List<AdopcionDTO> adopciones =
                adopcionRepository.findAdopcionesPosterioresAFecha(fecha);

        return new ResponseEntity<>(adopciones, HttpStatus.OK);
    }

    // GET: adopciones activas de una persona.
    /**
     * Obtiene las adopciones activas de una persona.
     * @param dni DNI del adoptante.
     * @return respuesta HTTP con las adopciones activas.
     */
    @GetMapping("/persona/{dni}/activas")
    public ResponseEntity<List<AdopcionDTO>> getAdopcionesActivas(
            @PathVariable String dni)
    {
        if (dni == null || dni.isBlank())
        {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }

        List<AdopcionDTO> adopciones =
                adopcionRepository.findAdopcionesActivasByDni(dni);

        return new ResponseEntity<>(adopciones, HttpStatus.OK);
    }

    // GET: adopciones finalizadas por fallecimiento para una persona.
    /**
     * Obtiene las adopciones finalizadas por fallecimiento.
     * @param dni DNI del adoptante.
     * @return respuesta HTTP con las adopciones finalizadas.
     */
    @GetMapping("/persona/{dni}/fallecimientos")
    public ResponseEntity<List<AdopcionDTO>> getAdopcionesFinalizadasPorFallecimiento(
            @PathVariable String dni)
    {
        if (dni == null || dni.isBlank())
        {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }

        List<AdopcionDTO> adopciones =
                adopcionRepository.findAdopcionesFinalizadasPorFallecimientoByDni(dni);

        return new ResponseEntity<>(adopciones, HttpStatus.OK);
    }

    // GET: adopciones tramitadas por un administrativo.
    /**
     * Obtiene las adopciones tramitadas por un administrativo.
     * @param administrativoId identificador del administrativo.
     * @return respuesta HTTP con las adopciones o NOT_FOUND.
     */
    @GetMapping("/administrativo/{administrativoId}")
    public ResponseEntity<List<AdopcionDTO>> getAdopcionesPorAdministrativo(
            @PathVariable Long administrativoId)
    {
        if (administrativoId == null ||
                !adopcionRepository.existsAdministrativo(administrativoId))
        {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

        List<AdopcionDTO> adopciones =
                adopcionRepository.findAdopcionesByAdministrativo(administrativoId);

        return new ResponseEntity<>(adopciones, HttpStatus.OK);
    }

    // POST: registrar una nueva adopcion.
    /**
     * Registra una nueva adopcion tras validar los datos y las condiciones del animal.
     * @param administrativoId identificador del administrativo responsable.
     * @param adopcion datos del adoptante y del animal.
     * @return respuesta HTTP con la adopcion creada o el error correspondiente.
     */
    @PostMapping(consumes = "application/json")
    public ResponseEntity<AdopcionDTO> postAdopcion(
            @RequestParam Long administrativoId,
            @RequestBody AdopcionDTO adopcion)
    {
        if (adopcion == null ||
                adopcion.getDniAdoptante() == null || adopcion.getDniAdoptante().isBlank() ||
                adopcion.getNombre() == null || adopcion.getNombre().isBlank() ||
                adopcion.getApellidos() == null || adopcion.getApellidos().isBlank() ||
                adopcion.getDireccion() == null || adopcion.getDireccion().isBlank() ||
                adopcion.getFechaNacimiento() == null ||
                adopcion.getFechaNacimiento().isAfter(LocalDate.now()) ||
                adopcion.getTelefono() == null || adopcion.getTelefono().isBlank() ||
                adopcion.getCodigoAnimal() == null || adopcion.getCodigoAnimal().isBlank() ||
                administrativoId == null)
        {
            return new ResponseEntity<>(HttpStatus.UNPROCESSABLE_CONTENT);
        }

        if (!adopcionRepository.existsAdministrativo(administrativoId))
        {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

        if (!animalRepository.existsAnimal(adopcion.getCodigoAnimal()))
        {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

        if (!adopcionRepository.isAnimalDisponible(adopcion.getCodigoAnimal()))
        {
            return new ResponseEntity<>(HttpStatus.UNPROCESSABLE_CONTENT);
        }

        if (adopcionRepository.addAdopcion(adopcion, administrativoId))
        {
            return new ResponseEntity<>(adopcion, HttpStatus.CREATED);
        }

        return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
    }


    // PATCH: notificar el fallecimiento de un animal.
    /**
     * Notifica el fallecimiento de un animal y finaliza su adopcion activa.
     * @param fallecimiento datos del animal y fecha del fallecimiento.
     * @return respuesta HTTP con el resultado de la operacion.
     */
    @PatchMapping(path = "/fallecimiento", consumes = "application/json")
    public ResponseEntity<FallecimientoDTO> patchFallecimiento(
            @RequestBody FallecimientoDTO fallecimiento)
    {
        if (fallecimiento == null ||
                fallecimiento.getCodigoAnimal() == null ||
                fallecimiento.getCodigoAnimal().isBlank() ||
                fallecimiento.getFechaFallecimiento() == null ||
                fallecimiento.getFechaFallecimiento().isAfter(LocalDate.now()))
        {
            return new ResponseEntity<>(HttpStatus.UNPROCESSABLE_CONTENT);
        }

        if (!animalRepository.existsAnimal(fallecimiento.getCodigoAnimal()))
        {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

        if (adopcionRepository.registrarFallecimiento(fallecimiento))
        {
            return new ResponseEntity<>(fallecimiento, HttpStatus.OK);
        }

        return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
