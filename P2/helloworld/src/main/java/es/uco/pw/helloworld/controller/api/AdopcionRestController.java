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

@RestController
@RequestMapping(path = "/api/adopciones", produces = "application/json")
public class AdopcionRestController
{
    private final AdopcionRepository adopcionRepository;
    private final AnimalRepository animalRepository;

    public AdopcionRestController(AdopcionRepository adopcionRepository,
                                  AnimalRepository animalRepository)
    {
        this.adopcionRepository = adopcionRepository;
        this.animalRepository = animalRepository;
    }

    // GET: adopciones posteriores a una fecha.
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
