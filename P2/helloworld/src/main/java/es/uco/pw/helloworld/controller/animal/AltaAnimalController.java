package es.uco.pw.helloworld.controller.animal;

import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.support.SessionStatus;
import org.springframework.web.servlet.ModelAndView;

import es.uco.pw.helloworld.model.domain.AnimalDTO;
import es.uco.pw.helloworld.repository.AnimalRepository;
import jakarta.servlet.http.HttpSession;

/**
 * Controlador encargado del alta de nuevos animales
 */
@Controller
@RequestMapping("/animales/alta")
public class AltaAnimalController 
{
    private final AnimalRepository animalRepository;
    /**
     * Constructor del controlador de alta de animales
     *
     * @param animalRepository Repositorio para gestionar animales y recintos
     */
    public AltaAnimalController(AnimalRepository animalRepository) 
    {
        this.animalRepository = animalRepository;
    }

    /**
     * Muestra el formulario para registrar a un nuevo animal
     *
     * @param session Sesión HTTP actual
     * @return Vista de alta con el DTO vacío y la lista de recintos
     */
    @GetMapping
    public ModelAndView mostrarAlta(HttpSession session) 
    {
        String rol = (String) session.getAttribute("rol");
        if (!"VETERINARIO".equals(rol) && !"ADMINISTRATIVO".equals(rol)) 
        {
            return new ModelAndView("redirect:/login?seccion=animales");
        }
        ModelAndView mav = new ModelAndView("animales/alta");
        mav.addObject("animal", new AnimalDTO());
        mav.addObject("recintos", animalRepository.findAllRecintos());
        return mav;
    }

    /**
     * Procesa el formulario que da de alta a un animal
     *
     * @param animal        Datos del animal enviados desde el formulario
     * @param result        Resultado de la validación del formulario
     * @param recintoId     Identificador del recinto asignado
     * @param sessionStatus Estado de la sesión del formulario
     * @param session       Sesión HTTP actual
     * @return Redirección al listado si tiene éxito o vuelta al formulario
     */
    @PostMapping
    public ModelAndView procesarAltaAnimal(@ModelAttribute AnimalDTO animal, BindingResult result, @RequestParam("recintoId") String recintoId, SessionStatus sessionStatus, HttpSession session) 
    {
        String rol = (String) session.getAttribute("rol");
        if (!"VETERINARIO".equals(rol) && !"ADMINISTRATIVO".equals(rol)) 
        {
            return new ModelAndView("redirect:/login?seccion=animales");
        }
        if (!result.hasErrors() && animalRepository.addAnimal(animal, recintoId)) 
        {
            sessionStatus.setComplete();
            return new ModelAndView("redirect:/animales/listado");
        }

        ModelAndView mav = new ModelAndView("animales/alta");
        mav.addObject("recintos", animalRepository.findAllRecintos());
        return mav;
    }
}