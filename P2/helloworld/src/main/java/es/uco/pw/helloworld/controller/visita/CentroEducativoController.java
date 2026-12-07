package es.uco.pw.helloworld.controller.visita;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

import es.uco.pw.helloworld.model.domain.CentroEducativoDTO;
import es.uco.pw.helloworld.repository.VisitaRepository;
import jakarta.servlet.http.HttpSession;

/**
 * Controlador encargado del registro de centros educativos
 */
@Controller
@RequestMapping("/visitas/centros")
public class CentroEducativoController 
{
    private final VisitaRepository visitaRepository;
    /**
     * Constructor del controlador de centros educativos
     *
     * @param visitaRepository Repositorio para gestionar centros y visitas
     */
    public CentroEducativoController(VisitaRepository visitaRepository) 
    {
        this.visitaRepository = visitaRepository;
    }

    /**
     * Muestra el formulario de alta de un centro educativo
     *
     * @param session Sesión HTTP actual
     * @return Vista de alta con el DTO vacío o redirección al login
     */
    @GetMapping
    public ModelAndView mostrarAltaCentro(HttpSession session) 
    {
        String rol = (String) session.getAttribute("rol");
        if (!"MONITOR".equals(rol) && !"ADMINISTRATIVO".equals(rol)) 
        {
            return new ModelAndView("redirect:/login?seccion=visitas");
        }
        ModelAndView mav = new ModelAndView("visitas/centros");
        mav.addObject("centro", new CentroEducativoDTO());
        return mav;
    }

    /**
     * Procesa el formulario de registro de un centro educativo
     *
     * @param centro  Datos del centro educativo enviados desde el formulario
     * @param session Sesión HTTP actual
     * @return Redirección al menú de visitas si tiene éxito o vuelta al formulario con error
     */
    @PostMapping
    public String registrarCentro(@ModelAttribute("centro") CentroEducativoDTO centro, HttpSession session) 
    {
        String rol = (String) session.getAttribute("rol");
        if (!"MONITOR".equals(rol) && !"ADMINISTRATIVO".equals(rol)) 
        {
            return "redirect:/login?seccion=visitas";
        }
        if (visitaRepository.guardarCentro(centro)) 
        {
            return "redirect:/visitas";
        }
        return "redirect:/visitas/centros?error=true";
    }
}