package es.uco.pw.helloworld.controller.animal;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

import es.uco.pw.helloworld.model.domain.IngresoDTO;
import es.uco.pw.helloworld.model.domain.VeterinarioDTO;
import es.uco.pw.helloworld.repository.AnimalRepository;
import jakarta.servlet.http.HttpSession;

/**
 * Controlador encargado de la gestión del historial clínico y registro de ingresos
 */
@Controller
@RequestMapping("/animales")
public class HistorialClinicoController 
{
    private final AnimalRepository animalRepository;
    /**
     * Constructor del controlador de historial clínico
     *
     * @param animalRepository Repositorio para gestionar historiales e ingresos
     */
    public HistorialClinicoController(AnimalRepository animalRepository) 
    {
        this.animalRepository = animalRepository;
    }

    /**
     * Muestra el historial clínico y el formulario de nuevo ingreso de un animal
     *
     * @param session Sesión HTTP actual
     * @return Vista del historial clínico o redirección si el usuario no es veterinario
     */
    @GetMapping("/historial")
    public ModelAndView mostrarHistorialClinico(HttpSession session) 
    {
        String rol = (String) session.getAttribute("rol");
        if (!"VETERINARIO".equals(rol)) 
        {
            return new ModelAndView("redirect:/animales");
        }
        ModelAndView mav = new ModelAndView("animales/historial-clinico");

        mav.addObject("ingreso", new IngresoDTO());
        mav.addObject("ingresos", animalRepository.findAllIngresos());
        List<VeterinarioDTO> listaVeterinarios = animalRepository.findAllVeterinarios();
        mav.addObject("veterinarios", listaVeterinarios);
        return mav;
    }

    /**
     * Guarda el ingreso de un animal a su historial clínico
     *
     * @param ingresoDTO Datos del ingreso enviados desde el formulario
     * @param session    Sesión HTTP actual
     * @return Redirección al historial clínico si tiene éxito o vuelta al formulario
     */
    @PostMapping("/ingreso")
    public ModelAndView guardarIngreso(@ModelAttribute("ingreso") IngresoDTO ingresoDTO, HttpSession session) 
    {
        String rol = (String) session.getAttribute("rol");
        if (!"VETERINARIO".equals(rol)) 
        {
            return new ModelAndView("redirect:/animales");
        }
        if (animalRepository.saveIngreso(ingresoDTO)) 
        {
            return new ModelAndView("redirect:/animales/historial");
        }

        ModelAndView mav = new ModelAndView("animales/historial-clinico");
        mav.addObject("ingresos", animalRepository.findAllIngresos());
        mav.addObject("veterinarios", animalRepository.findAllVeterinarios());
        return mav;
    }
}
