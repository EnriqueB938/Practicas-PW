package es.uco.pw.helloworld.controller.api;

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
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PutMapping;


import es.uco.pw.helloworld.model.domain.AnimalDTO;
import es.uco.pw.helloworld.model.domain.HistorialClinicoDTO;
import es.uco.pw.helloworld.model.domain.IngresoDTO;
import es.uco.pw.helloworld.model.domain.IngresoHospital;
import es.uco.pw.helloworld.repository.AnimalRepository;
import es.uco.pw.helloworld.model.domain.RecintoDTO;
import es.uco.pw.helloworld.model.domain.VeterinarioDTO;

/**
 * Controlador REST para la gestión de animales, hospitalizaciones e historial clínico
 */
@RestController
@RequestMapping(path = "/api/animales", produces = "application/json")
public class AnimalRestController 
{
    private final AnimalRepository animalRepository;
    /**
     * Constructor del controlador REST de animales
     *
     * @param animalRepository Repositorio de animales
     */
    public AnimalRestController(AnimalRepository animalRepository) 
    {
        this.animalRepository = animalRepository;
    }

    /**
     * Obtiene todos los animales que se encuentran en el refugio
     *
     * @return Lista de animales con código 200 OK
     */
    @GetMapping
    public ResponseEntity<List<AnimalDTO>> getAnimalesEnRefugio() 
    {
        List<AnimalDTO> animales = animalRepository.findAnimalesEnRefugio();
        return new ResponseEntity<>(animales, HttpStatus.OK);
    }

    /**
     * Obtiene los animales que estan en un recinto concreto
     *
     * @param recintoId Identificador del recinto
     * @return Lista de animales del recinto con código 200 OK
     */
    @GetMapping(params = "recintoId")
    public ResponseEntity<List<AnimalDTO>> getAnimalesPorRecinto(@RequestParam Long recintoId) 
    {
        List<AnimalDTO> animales = animalRepository.findAnimalesByRecinto(recintoId);
        return new ResponseEntity<>(animales, HttpStatus.OK);
    }

    /**
     * Obtiene los animales que están hospitalizados
     *
     * @return Lista de ingresos hospitalarios activos con código 200 OK
     */
    @GetMapping("/hospital")
    public ResponseEntity<List<IngresoHospital>> getAnimalesEnHospital() 
    {
        List<IngresoHospital> hospitalizados = animalRepository.findAllHospitalizados();
        return new ResponseEntity<>(hospitalizados, HttpStatus.OK);
    }

    /**
     * Obtiene los animales a cargo de un veterinario concreto
     *
     * @param veterinarioId Identificador del veterinario
     * @return Lista de animales asignados al veterinario con código 200 OK
     */
    @GetMapping(params = "veterinarioId")
    public ResponseEntity<List<AnimalDTO>> getAnimalesPorVeterinario(@RequestParam Long veterinarioId) 
    {
        List<AnimalDTO> animales = animalRepository.findAnimalesByVeterinario(veterinarioId);
        return new ResponseEntity<>(animales, HttpStatus.OK);
    }

    /**
     * Obtiene el historial clínico completo de un animal, incluyendo sus ingresos y veterinario
     *
     * @param codigoRegistro Código único del animal
     * @return Historial clínico con código 200 OK o 404 NOT_FOUND si el animal no existe
     */
    @GetMapping("/{codigoRegistro}/historial")
    public ResponseEntity<HistorialClinicoDTO> getHistorialClinico(@PathVariable String codigoRegistro) 
    {
        HistorialClinicoDTO historial = animalRepository.findHistorialByAnimal(codigoRegistro);
        if (historial != null) 
        {
            return new ResponseEntity<>(historial, HttpStatus.OK);
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    /**
     * Crea un nuevo animal sin asignarlo a ningún recinto
     *
     * @param animal Datos del animal en formato JSON
     * @return Animal creado (201 CREATED) o 422 UNPROCESSABLE_ENTITY si los datos son inválidos o el código ya existe
     */
    @PostMapping(consumes = "application/json")
    public ResponseEntity<AnimalDTO> postAnimal(@RequestBody AnimalDTO animal) 
    {
        if (animal.getCodigoRegistro() == null || animal.getCodigoRegistro().isBlank() || animal.getNombre() == null || animal.getNombre().isBlank() || animal.getEspecie() == null || animal.getEspecie().isBlank() || animal.getEdad() == null || animal.getEdad() < 0 || animalRepository.existsAnimal(animal.getCodigoRegistro())) 
        {
            return new ResponseEntity<>(animal, HttpStatus.UNPROCESSABLE_CONTENT);
        }

        animal.setRecintoId(null);
        if (animalRepository.addAnimalSinRecinto(animal)) 
        {
            return new ResponseEntity<>(animal, HttpStatus.CREATED);
        }
        return new ResponseEntity<>(animal, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    /**
     * Crea un ingreso hospitalario en el historial clínico de un animal
     *
     * @param codigoRegistro Código único del animal
     * @param ingreso        Datos del ingreso en formato JSON
     * @return Ingreso creado (201 CREATED), 404 si el animal no existe o 422 si faltan datos obligatorios
     */
    @PostMapping(path = "/{codigoRegistro}/ingresos", consumes = "application/json")
    public ResponseEntity<IngresoDTO> postIngreso(@PathVariable String codigoRegistro, @RequestBody IngresoDTO ingreso) 
    {
        if (!animalRepository.existsAnimal(codigoRegistro)) 
        {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        if (ingreso.getFechaIngreso() == null || ingreso.getVeterinarioId() == null) 
        {
            return new ResponseEntity<>(ingreso, HttpStatus.UNPROCESSABLE_CONTENT);
        }

        ingreso.setCodigoAnimal(codigoRegistro);
        if (animalRepository.saveIngreso(ingreso)) 
        {
            return new ResponseEntity<>(ingreso, HttpStatus.CREATED);
        }
        return new ResponseEntity<>(ingreso, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    /**
     * Actualiza los campos de información de un animal excepto su código de registro
     *
     * @param codigoRegistro Código único del animal
     * @param requestAnimal  Campos a actualizar en formato JSON
     * @return Animal actualizado (200), 404 si no existe o 422 si la edad es negativa
     */
    @PatchMapping(path = "/{codigoRegistro}", consumes = "application/json")
    public ResponseEntity<AnimalDTO> patchAnimal(@PathVariable String codigoRegistro, @RequestBody AnimalDTO requestAnimal) 
    {
        AnimalDTO current = animalRepository.findAnimalByCodigo(codigoRegistro);
        if (current == null) 
        {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

        if (requestAnimal.getEdad() != null && requestAnimal.getEdad() < 0) 
        {
            return new ResponseEntity<>(requestAnimal, HttpStatus.UNPROCESSABLE_CONTENT);
        }

        if (requestAnimal.getEspecie() != null) 
        {
            current.setEspecie(requestAnimal.getEspecie());
        }
        if (requestAnimal.getRaza() != null) 
        {
            current.setRaza(requestAnimal.getRaza());
        }
        if (requestAnimal.getNombre() != null) 
        {
            current.setNombre(requestAnimal.getNombre());
        }
        if (requestAnimal.getEdad() != null) 
        {
            current.setEdad(requestAnimal.getEdad());
        }
        if (requestAnimal.getEstadoSalud() != null) 
        {
            current.setEstadoSalud(requestAnimal.getEstadoSalud());
        }

        if (animalRepository.updateAnimalInfo(current)) 
        {
            return new ResponseEntity<>(current, HttpStatus.OK);
        }
        return new ResponseEntity<>(current, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    /**
     * Reemplaza el tratamiento médico de un animal hospitalizado
     *
     * @param codigoRegistro Código único del animal
     * @param ingreso        Objeto JSON que contiene la nueva medicación
     * @return 200 si se reemplazó, 404 si el animal no existe o 422 si no está hospitalizado o falta medicación
     */
    @PutMapping(path = "/{codigoRegistro}/tratamiento", consumes = "application/json")
    public ResponseEntity<IngresoDTO> putTratamiento(@PathVariable String codigoRegistro, @RequestBody IngresoDTO ingreso) 
    {
        if (!animalRepository.existsAnimal(codigoRegistro)) 
        {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        if (ingreso.getMedicacion() == null || ingreso.getMedicacion().isBlank()) 
        {
            return new ResponseEntity<>(ingreso, HttpStatus.UNPROCESSABLE_CONTENT);
        }

        ingreso.setCodigoAnimal(codigoRegistro);
        if (animalRepository.updateTratamientoVigente(codigoRegistro, ingreso.getMedicacion())) 
        {
            return new ResponseEntity<>(ingreso, HttpStatus.OK);
        }
        return new ResponseEntity<>(ingreso, HttpStatus.UNPROCESSABLE_CONTENT);
    }

    /**
     * Cambia el veterinario asignado a un animal en su historial clínico
     *
     * @param codigoRegistro Código único del animal
     * @param veterinario    Objeto JSON con el identificador del nuevo veterinario
     * @return 200 OK si se actualizó, 404 si el animal no existe o 422 si el veterinario no es válido
     */
    @PatchMapping(path = "/{codigoRegistro}/veterinario", consumes = "application/json")
    public ResponseEntity<VeterinarioDTO> patchVeterinarioAnimal(@PathVariable String codigoRegistro, @RequestBody VeterinarioDTO veterinario) 
    {
        if (!animalRepository.existsAnimal(codigoRegistro)) 
        {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        if (veterinario.getId() == null || !animalRepository.existsVeterinario(veterinario.getId())) 
        {
            return new ResponseEntity<>(veterinario, HttpStatus.UNPROCESSABLE_CONTENT);
        }

        if (animalRepository.updateVeterinarioAnimal(codigoRegistro, veterinario.getId())) 
        {
            return new ResponseEntity<>(veterinario, HttpStatus.OK);
        }
        return new ResponseEntity<>(veterinario, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    /**
     * Cambia a un animal de recinto, haciendo que el hospital no pueda ser el origen ni el destino del animal
     *
     * @param codigoRegistro Código único del animal
     * @param recinto        Objeto JSON con el identificador del recinto destino
     * @return Animal actualizado (200 OK), 404 si no existe o 422 si incumple restricciones de hospital/capacidad
     */
    @PatchMapping(path = "/{codigoRegistro}/recinto", consumes = "application/json")
    public ResponseEntity<AnimalDTO> patchRecintoAnimal(@PathVariable String codigoRegistro, @RequestBody RecintoDTO recinto) 
    {
        AnimalDTO current = animalRepository.findAnimalByCodigo(codigoRegistro);
        if (current == null) 
        {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

        Long hospitalId = animalRepository.findHospitalId();
        Long origenId = (current.getRecintoId() != null) ? Long.parseLong(current.getRecintoId()) : null;
        Long destinoId = recinto.getId();

        if (destinoId == null) 
        {
            return new ResponseEntity<>(current, HttpStatus.UNPROCESSABLE_CONTENT);
        }

        RecintoDTO recintoDestino = animalRepository.findRecintoById(destinoId);
        if (recintoDestino == null) 
        {
            return new ResponseEntity<>(current, HttpStatus.UNPROCESSABLE_CONTENT);
        }

        if (hospitalId != null && (hospitalId.equals(origenId) || hospitalId.equals(destinoId))) 
        {
            return new ResponseEntity<>(current, HttpStatus.UNPROCESSABLE_CONTENT);
        }

        if (recintoDestino.getCapacidadActual() >= recintoDestino.getCapacidadMaxima()) 
        {
            return new ResponseEntity<>(current, HttpStatus.UNPROCESSABLE_CONTENT);
        }

        if (animalRepository.cambiarRecintoAnimal(codigoRegistro, origenId, destinoId)) 
        {
            current.setRecintoId(destinoId.toString());
            return new ResponseEntity<>(current, HttpStatus.OK);
        }
        return new ResponseEntity<>(current, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}