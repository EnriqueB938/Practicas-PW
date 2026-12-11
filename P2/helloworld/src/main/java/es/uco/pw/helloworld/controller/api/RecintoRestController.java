package es.uco.pw.helloworld.controller.api;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.uco.pw.helloworld.model.domain.RecintoDTO;
import es.uco.pw.helloworld.repository.AnimalRepository;

/**
 * Controlador REST para la gestión de recintos
 */
@RestController
@RequestMapping(path = "/api/recintos", produces = "application/json")
public class RecintoRestController 
{
    private final AnimalRepository animalRepository;
    /**
     * Constructor del controlador REST de recintos
     *
     * @param animalRepository Repositorio para gestionar los recintos
     */
    public RecintoRestController(AnimalRepository animalRepository) 
    {
        this.animalRepository = animalRepository;
    }

    /**
     * Crea un nuevo recinto
     *
     * @param recinto Datos del recinto en formato JSON
     * @return Recinto creado (201 CREATED) o 422 si los datos son inválidos
     */
    @PostMapping(consumes = "application/json")
    public ResponseEntity<RecintoDTO> postRecinto(@RequestBody RecintoDTO recinto) 
    {
        if (recinto.getNombre() == null || recinto.getNombre().isBlank() || recinto.getUbicacion() == null || recinto.getUbicacion().isBlank() || recinto.getCapacidadMaxima() <= 0) 
        {
            return new ResponseEntity<>(recinto, HttpStatus.UNPROCESSABLE_CONTENT);
        }
        recinto.setCapacidadActual(0);
        if (animalRepository.addRecinto(recinto)) 
        {
            return new ResponseEntity<>(recinto, HttpStatus.CREATED);
        }
        return new ResponseEntity<>(recinto, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}