package es.uco.pw.helloworld.controller.animal;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.support.SessionStatus;
import org.springframework.web.servlet.ModelAndView;
import java.util.ArrayList;
import java.util.List;

import es.uco.pw.helloworld.model.domain.AnimalDTO;
import es.uco.pw.helloworld.model.domain.IngresoDTO;
import es.uco.pw.helloworld.model.domain.IngresoHospital;
import es.uco.pw.helloworld.model.domain.RecintoDTO;
import es.uco.pw.helloworld.model.domain.TrabajadorDTO;
import es.uco.pw.helloworld.model.domain.VeterinarioDTO;
import es.uco.pw.helloworld.repository.AnimalRepository;

@Controller
@RequestMapping("/animales")
public class AnimalController {

    private AnimalRepository animalRepository;

    public AnimalController(AnimalRepository animalRepository) {
        this.animalRepository = animalRepository;
    }

    @GetMapping
    public String mostrarMenuAnimales() {
        return "animales/index";
    }

@   GetMapping("/alta")
    public ModelAndView mostrarAlta() {
        ModelAndView mav = new ModelAndView("animales/alta");
        mav.addObject("animal", new AnimalDTO());
        mav.addObject("recintos", animalRepository.findAllRecintos()); // Cargados de la BBDD
        return mav;
    }

    @PostMapping("/alta")
    public ModelAndView procesarAltaAnimal(
            @ModelAttribute AnimalDTO animal,
            @RequestParam("recintoId") String recintoId,
            org.springframework.validation.BindingResult result,
            SessionStatus sessionStatus) {
        if (!result.hasErrors() && animalRepository.addAnimal(animal, recintoId)) {
            sessionStatus.setComplete();
            return new ModelAndView("redirect:/animales/listado");
        }

        ModelAndView mav = new ModelAndView("animales/alta");
        mav.addObject("recintos", animalRepository.findAllRecintos());
        return mav;
    }

    // Añado la consulta SELECT para traer todos los animales de la base de datos
    @GetMapping("/listado")
    public ModelAndView mostrarListado() {
        ModelAndView mav = new ModelAndView("animales/listado");
        
        // Ejecuto el SELECT a través de mi repositorio
        List<AnimalDTO> listaAnimales = animalRepository.findAllAnimals();
        
        // Si la base de datos devuelve nulo por algún error, mando una lista vacía para evitar fallos
        if (listaAnimales == null) {
            listaAnimales = new ArrayList<>();
        }

        mav.addObject("animales", listaAnimales);
        return mav;
    }

    @GetMapping("/recintos")
    public ModelAndView mostrarRecintos() {
        ModelAndView mav = new ModelAndView("animales/recintos");
        List<RecintoDTO> listaRecintos = animalRepository.findAllRecintos();
        mav.addObject("recintos", listaRecintos);
        return mav;
    }
    @GetMapping("/recintos/{id}")
    public ModelAndView mostrarAnimalesPorRecinto(@org.springframework.web.bind.annotation.PathVariable("id") Long id) {
        ModelAndView mav = new ModelAndView("animales/listado");
        mav.addObject("animales", animalRepository.findAnimalesByRecinto(id));
        return mav;
    }

    @GetMapping("/hospital")
    public ModelAndView mostrarHospital() {
        ModelAndView mav = new ModelAndView("animales/hospital");
        mav.addObject("ingresos", animalRepository.findAllHospitalizados()); // Conectado al repositorio
        return mav;
    }

    @GetMapping("/veterinario")
    public ModelAndView mostrarVeterinario(@org.springframework.web.bind.annotation.RequestParam(value = "veterinarioId", required = false) Long veterinarioId) {
        ModelAndView mav = new ModelAndView("animales/veterinario");
        mav.addObject("veterinarios", animalRepository.findAllVeterinarios());
        
        List<AnimalDTO> animales = new ArrayList<>();
        if (veterinarioId != null) {
            animales = animalRepository.findAnimalesByVeterinario(veterinarioId);
        }
        mav.addObject("animalesVeterinario", animales);
        
        return mav;
    }

    @GetMapping("/historial")
    public ModelAndView mostrarHistorialClinico() {
        ModelAndView mav = new ModelAndView("animales/historial-clinico");

        mav.addObject("ingreso", new IngresoDTO());
        mav.addObject("ingresos", animalRepository.findAllIngresos());

        // Recuperamos la lista y comprobamos por consola
        List<VeterinarioDTO> listaVeterinarios = animalRepository.findAllVeterinarios();
        System.out.println("=== VETERINARIOS ENCONTRADOS: " + listaVeterinarios.size() + " ===");

        mav.addObject("veterinarios", listaVeterinarios); // Pasamos la lista al HTML

        return mav;
    }

    @PostMapping("/ingreso")
    public ModelAndView guardarIngreso(@ModelAttribute("ingreso") IngresoDTO ingresoDTO) {
        if (animalRepository.saveIngreso(ingresoDTO)) {
            return new ModelAndView("redirect:/animales/historial");
        }

        ModelAndView mav = new ModelAndView("animales/historial-clinico");
        mav.addObject("ingresos", animalRepository.findAllIngresos());
        mav.addObject("veterinarios", animalRepository.findAllVeterinarios());
        return mav;
    }
}