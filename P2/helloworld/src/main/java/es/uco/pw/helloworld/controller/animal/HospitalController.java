package es.uco.pw.helloworld.controller.animal;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import es.uco.pw.helloworld.model.domain.AnimalDTO;
import es.uco.pw.helloworld.repository.AnimalRepository;
import jakarta.servlet.http.HttpSession;

/**
 * Controlador que se encarga de la consultas relacionadas con los animales hospitalizados y sus correspondientes veterinarios
 */
@Controller
@RequestMapping("/animales")
public class HospitalController 
{
    private final AnimalRepository animalRepository;
    /**
     * Constructor del controlador de consultas hospitalarias y veterinarias
     *
     * @param animalRepository Repositorio para consultar hospitalizaciones y veterinarios
     */
    public HospitalController(AnimalRepository animalRepository) 
    {
        this.animalRepository = animalRepository;
    }

    /**
     * Muestra el listado de animales hospitalizados
     *
     * @param session Sesión HTTP actual
     * @return Vista del hospital con los ingresos activos
     */
    @GetMapping("/hospital")
    public ModelAndView mostrarHospital(HttpSession session) 
    {
        String rol = (String) session.getAttribute("rol");
        if (!"VETERINARIO".equals(rol) && !"ADMINISTRATIVO".equals(rol)) 
        {
            return new ModelAndView("redirect:/login?seccion=animales");
        }
        ModelAndView mav = new ModelAndView("animales/hospital");
        mav.addObject("ingresos", animalRepository.findAllHospitalizados());
        return mav;
    }

    /**
     * Muestra los animales asignados a un veterinario concreto
     *
     * @param veterinarioId Identificador del veterinario
     * @param session       Sesión HTTP actual
     * @return Vista con el selector de veterinarios y sus animales asignados
     */
    @GetMapping("/veterinario")
    public ModelAndView mostrarVeterinario(@RequestParam(value = "veterinarioId", required = false) Long veterinarioId, HttpSession session) 
    {
        String rol = (String) session.getAttribute("rol");
        if (!"VETERINARIO".equals(rol) && !"ADMINISTRATIVO".equals(rol)) 
        {
            return new ModelAndView("redirect:/login?seccion=animales");
        }
        ModelAndView mav = new ModelAndView("animales/veterinario");
        mav.addObject("veterinarios", animalRepository.findAllVeterinarios());

        List<AnimalDTO> animales = new ArrayList<>();
        if (veterinarioId != null) 
        {
            animales = animalRepository.findAnimalesByVeterinario(veterinarioId);
        }
        mav.addObject("animalesVeterinario", animales);
        return mav;
    }
}