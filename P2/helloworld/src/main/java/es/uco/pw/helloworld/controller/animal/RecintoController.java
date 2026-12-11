package es.uco.pw.helloworld.controller.animal;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import es.uco.pw.helloworld.model.domain.RecintoDTO;
import es.uco.pw.helloworld.repository.AnimalRepository;
import jakarta.servlet.http.HttpSession;

/**
 * Controlador encargado de la consulta de recintos y de los animales alojados en cada uno
 */
@Controller
@RequestMapping("/animales/recintos")
public class RecintoController 
{
    private final AnimalRepository animalRepository;
    /**
     * Constructor del controlador de recintos
     *
     * @param animalRepository Repositorio para consultar recintos y animales
     */
    public RecintoController(AnimalRepository animalRepository) 
    {
        this.animalRepository = animalRepository;
    }

    /**
     * Muestra el listado de todos los recintos disponibles
     *
     * @param session Sesión HTTP actual
     * @return Vista con la lista de recintos
     */
    @GetMapping
    public ModelAndView mostrarRecintos(HttpSession session) 
    {
        String rol = (String) session.getAttribute("rol");
        if (!"VETERINARIO".equals(rol) && !"ADMINISTRATIVO".equals(rol)) 
        {
            return new ModelAndView("redirect:/login?seccion=animales");
        }
        ModelAndView mav = new ModelAndView("animales/recintos");
        List<RecintoDTO> listaRecintos = animalRepository.findAllRecintos();
        mav.addObject("recintos", listaRecintos);
        return mav;
    }

    /**
     * Muestra los animales que residen en un recinto
     *
     * @param id      Identificador del recinto a consultar
     * @param session Sesión HTTP actual
     * @return Vista del listado filtrada por recinto
     */
    @GetMapping("/animales")
    public ModelAndView mostrarAnimalesPorRecinto(@RequestParam("id") Long id, HttpSession session) 
    {
        String rol = (String) session.getAttribute("rol");
        if (!"VETERINARIO".equals(rol) && !"ADMINISTRATIVO".equals(rol)) 
        {
            return new ModelAndView("redirect:/login?seccion=animales");
        }
        ModelAndView mav = new ModelAndView("animales/listado");
        mav.addObject("animales", animalRepository.findAnimalesByRecinto(id));
        return mav;
    }
}
