package es.uco.pw.helloworld.controller.animal;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

import es.uco.pw.helloworld.model.domain.AnimalDTO;
import es.uco.pw.helloworld.repository.AnimalRepository;
import jakarta.servlet.http.HttpSession;

/**
 * Controlador qeu muestra el listado de los animales registrados
 */
@Controller
@RequestMapping("/animales/listado")
public class ListadoAnimalController 
{
    private final AnimalRepository animalRepository;
    /**
     * Constructor del controlador de listado de animales
     *
     * @param animalRepository Repositorio para consultar los animales
     */
    public ListadoAnimalController(AnimalRepository animalRepository) 
    {
        this.animalRepository = animalRepository;
    }

    /**
     * Muestra el listado de los animales registrados
     *
     * @param session Sesión HTTP actual
     * @return Vista con la lista de animales
     */
    @GetMapping
    public ModelAndView mostrarListado(HttpSession session) 
    {
        String rol = (String) session.getAttribute("rol");
        if (!"VETERINARIO".equals(rol) && !"ADMINISTRATIVO".equals(rol)) 
        {
            return new ModelAndView("redirect:/login?seccion=animales");
        }
        ModelAndView mav = new ModelAndView("animales/listado");
        List<AnimalDTO> listaAnimales = animalRepository.findAllAnimals();
        if (listaAnimales == null) 
        {
            listaAnimales = new ArrayList<>();
        }
        mav.addObject("animales", listaAnimales);
        return mav;
    }
}
