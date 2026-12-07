package es.uco.pw.helloworld.controller.trabajador;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

import es.uco.pw.helloworld.model.domain.TrabajadorDTO;
import es.uco.pw.helloworld.repository.TrabajadorRepository;
import jakarta.servlet.http.HttpSession;

/**
 * Controlador encargado del registro de nuevos trabajadores
 */
@Controller
@RequestMapping("/trabajadores/alta")
public class AltaTrabajadorController {

    private final TrabajadorRepository trabajadorRepository;

    /**
     * Constructor del controlador de alta de trabajadores
     *
     * @param trabajadorRepository Repositorio para gestionar trabajadores
     */
    public AltaTrabajadorController(TrabajadorRepository trabajadorRepository) 
    {
        this.trabajadorRepository = trabajadorRepository;
    }

    /**
     * Muestra el formulario de alta del trabajador
     *
     * @param session Sesión HTTP actual
     * @return Vista de alta con el DTO vacío o redirección al login
     */
    @GetMapping
    public ModelAndView mostrarAlta(HttpSession session) 
    {
        String rol = (String) session.getAttribute("rol");
        if (!"ADMINISTRATIVO".equals(rol)) 
        {
            return new ModelAndView("redirect:/login?seccion=trabajadores");
        }
        ModelAndView mav = new ModelAndView("trabajadores/alta");
        mav.addObject("trabajador", new TrabajadorDTO());
        return mav;
    }

    /**
     * Procesa el formulario de alta comprobando que el DNI no esté duplicado
     *
     * @param trabajadorDTO Datos del trabajador enviados desde el formulario
     * @param session       Sesión HTTP actual
     * @return Redirección al listado si tiene éxito o vuelta al formulario
     */
    @PostMapping
    public String registrarTrabajador(@ModelAttribute("trabajador") TrabajadorDTO trabajadorDTO, HttpSession session) 
    {
        String rol = (String) session.getAttribute("rol");
        if (!"ADMINISTRATIVO".equals(rol)) 
        {
            return "redirect:/login?seccion=trabajadores";
        }
        if (trabajadorRepository.existeTrabajador(trabajadorDTO.getDni())) 
        {
            return "redirect:/trabajadores/alta?error=dni_existe";
        }
        if (trabajadorRepository.guardarTrabajador(trabajadorDTO)) 
        {
            return "redirect:/trabajadores/listado";
        }
        return "trabajadores/alta";
    }
}