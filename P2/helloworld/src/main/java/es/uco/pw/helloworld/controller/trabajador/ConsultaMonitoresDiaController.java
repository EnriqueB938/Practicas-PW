package es.uco.pw.helloworld.controller.trabajador;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import es.uco.pw.helloworld.repository.TrabajadorRepository;
import jakarta.servlet.http.HttpSession;

/**
 * Controlador encargado de consultar los monitores disponibles en un día concreto
 */
@Controller
@RequestMapping("/trabajadores/monitores-dia")
public class ConsultaMonitoresDiaController 
{
    private final TrabajadorRepository trabajadorRepository;
    /**
     * Constructor del controlador de consulta de monitores por día
     *
     * @param trabajadorRepository Repositorio para consultar monitores disponibles
     */
    public ConsultaMonitoresDiaController(TrabajadorRepository trabajadorRepository) 
    {
        this.trabajadorRepository = trabajadorRepository;
    }

    /**
     * Muestra los monitores disponibles para el día seleccionado
     *
     * @param dia     Día de la semana a consultar
     * @param session Sesión HTTP actual
     * @return Vista con los monitores disponibles o redirección al login
     */
    @GetMapping
    public ModelAndView mostrarMonitoresDia(@RequestParam(value = "dia", required = false) String dia, HttpSession session) 
    {
        String rol = (String) session.getAttribute("rol");
        if (!"ADMINISTRATIVO".equals(rol)) 
        {
            return new ModelAndView("redirect:/login?seccion=trabajadores");
        }
        ModelAndView mav = new ModelAndView("trabajadores/monitores-dia");
        if (dia != null && !dia.isEmpty()) 
        {
            mav.addObject("monitores", trabajadorRepository.obtenerMonitoresPorDia(dia));
        } 
        else 
        {
            mav.addObject("monitores", List.of());
        }
        return mav;
    }
}