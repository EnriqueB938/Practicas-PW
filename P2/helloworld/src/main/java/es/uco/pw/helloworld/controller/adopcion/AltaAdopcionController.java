package es.uco.pw.helloworld.controller.adopcion;

import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.support.SessionStatus;
import org.springframework.web.servlet.ModelAndView;

import es.uco.pw.helloworld.model.domain.AdopcionDTO;
import es.uco.pw.helloworld.repository.AdopcionRepository;
import jakarta.servlet.http.HttpSession;

/**
 * Controlador encargado del registro de las nuevas adopciones
 */
@Controller
@RequestMapping("/adopciones/alta")
public class AltaAdopcionController 
{
    private final AdopcionRepository adopcionRepository;
    /**
     * Constructor del controlador de alta de adopciones
     *
     * @param adopcionRepository Repositorio para gestionar las adopciones
     */
    public AltaAdopcionController(AdopcionRepository adopcionRepository) 
    {
        this.adopcionRepository = adopcionRepository;
    }

    /**
     * Muestra el formulario para registrar una nueva adopción
     *
     * @param session Sesión HTTP actual
     * @return Vista de alta con el DTO vacío o redirección al login
     */
    @GetMapping
    public ModelAndView mostrarAlta(HttpSession session) 
    {
        String rol = (String) session.getAttribute("rol");
        if (!"VETERINARIO".equals(rol) && !"ADMINISTRATIVO".equals(rol)) 
        {
            return new ModelAndView("redirect:/login?seccion=adopciones");
        }
        ModelAndView mav = new ModelAndView("adopciones/alta");
        mav.addObject("adopcion", new AdopcionDTO());
        return mav;
    }

    /**
     * Procesa el formulario de alta de una adopción
     *
     * @param adopcion      Datos de la adopción enviados desde el formulario
     * @param result        Resultado de la validación del formulario
     * @param sessionStatus Estado de la sesión del formulario
     * @param session       Sesión HTTP actual
     * @return Redirección al listado si tiene éxito o vuelta al formulario
     */
    @PostMapping
    public String procesarAltaAdopcion(@ModelAttribute("adopcion") AdopcionDTO adopcion, BindingResult result, SessionStatus sessionStatus, HttpSession session) 
    {
        String rol = (String) session.getAttribute("rol");
        if (!"VETERINARIO".equals(rol) && !"ADMINISTRATIVO".equals(rol)) 
        {
            return "redirect:/login?seccion=adopciones";
        }
        if (result.hasErrors()) 
        {
            return "adopciones/alta";
        }
        if (adopcionRepository.addAdopcion(adopcion)) 
        {
            sessionStatus.setComplete();
            return "redirect:/adopciones/listado";
        }
        return "adopciones/alta";
    }
}
