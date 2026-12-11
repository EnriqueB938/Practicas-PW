package es.uco.pw.helloworld.controller.adopcion;

import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.support.SessionStatus;
import org.springframework.web.servlet.ModelAndView;

import es.uco.pw.helloworld.model.domain.FallecimientoDTO;
import es.uco.pw.helloworld.repository.AdopcionRepository;
import jakarta.servlet.http.HttpSession;

/**
 * Controlador encargado de notificar el fallecimiento de un animal
 */
@Controller
@RequestMapping("/adopciones/fallecimiento")
public class FallecimientoAdopcionController 
{
    private final AdopcionRepository adopcionRepository;
    /**
     * Constructor del controlador de registro de fallecimientos
     *
     * @param adopcionRepository Repositorio para registrar el fallecimiento y actualizar la adopción
     */
    public FallecimientoAdopcionController(AdopcionRepository adopcionRepository) 
    {
        this.adopcionRepository = adopcionRepository;
    }

    /**
     * Muestra el formulario para registrar un fallecimiento
     *
     * @param session Sesión HTTP actual
     * @return Vista de fallecimiento con el DTO vacío o redirección al login
     */
    @GetMapping
    public ModelAndView mostrarFallecimiento(HttpSession session) 
    {
        String rol = (String) session.getAttribute("rol");
        if (!"VETERINARIO".equals(rol) && !"ADMINISTRATIVO".equals(rol)) 
        {
            return new ModelAndView("redirect:/login?seccion=adopciones");
        }
        ModelAndView mav = new ModelAndView("adopciones/fallecimiento");
        mav.addObject("fallecimiento", new FallecimientoDTO());
        return mav;
    }

    /**
     * Procesa el formulario de notificación de fallecimiento
     *
     * @param fallecimiento Datos del fallecimiento enviados desde el formulario
     * @param result        Resultado de la validación del formulario
     * @param sessionStatus Estado de la sesión del formulario
     * @param session       Sesión HTTP actual
     * @return Redirección al listado si tiene éxito o vuelta al formulario
     */
    @PostMapping
    public String procesarFallecimiento(@ModelAttribute("fallecimiento") FallecimientoDTO fallecimiento, BindingResult result, SessionStatus sessionStatus, HttpSession session) 
    {
        String rol = (String) session.getAttribute("rol");
        if (!"VETERINARIO".equals(rol) && !"ADMINISTRATIVO".equals(rol)) 
        {
            return "redirect:/login?seccion=adopciones";
        }
        if (result.hasErrors()) 
        {
            return "adopciones/fallecimiento";
        }

        if (adopcionRepository.registrarFallecimiento(fallecimiento)) 
        {
            sessionStatus.setComplete();
            return "redirect:/adopciones/listado";
        }
        return "adopciones/fallecimiento";
    }
}