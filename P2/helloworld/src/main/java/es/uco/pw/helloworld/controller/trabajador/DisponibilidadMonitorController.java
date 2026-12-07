package es.uco.pw.helloworld.controller.trabajador;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

import es.uco.pw.helloworld.model.domain.DisponibilidadDTO;
import es.uco.pw.helloworld.repository.TrabajadorRepository;
import jakarta.servlet.http.HttpSession;

/**
 * Controlador encargado de asignar los días de disponibilidad a los monitores
 */
@Controller
@RequestMapping("/trabajadores/disponibilidad")
public class DisponibilidadMonitorController 
{
    private final TrabajadorRepository trabajadorRepository;
    /**
     * Constructor del controlador de disponibilidad de monitores
     *
     * @param trabajadorRepository Repositorio para gestionar monitores y su disponibilidad
     */
    public DisponibilidadMonitorController(TrabajadorRepository trabajadorRepository) 
    {
        this.trabajadorRepository = trabajadorRepository;
    }

    /**
     * Muestra el formulario de asignación de disponibilidad
     *
     * @param session Sesión HTTP actual
     * @return Vista de disponibilidad con la lista de monitores y el objeto del formulario
     */
    @GetMapping
    public ModelAndView mostrarDisponibilidad(HttpSession session) 
    {
        String rol = (String) session.getAttribute("rol");
        if (!"ADMINISTRATIVO".equals(rol)) 
        {
            return new ModelAndView("redirect:/login?seccion=trabajadores");
        }
        ModelAndView mav = new ModelAndView("trabajadores/disponibilidad");
        mav.addObject("monitores", trabajadorRepository.obtenerMonitores());
        mav.addObject("disponibilidad", new DisponibilidadDTO());
        return mav;
    }

    /**
     * Procesa y guarda los días de disponibilidad seleccionados para un monitor
     *
     * @param disponibilidad Objeto con el identificador del monitor y los días seleccionados
     * @param session        Sesión HTTP actual
     * @return Redirección a la consulta por día si tiene éxito o vuelta al formulario con error
     */
    @PostMapping
    public String guardarDisponibilidad(@ModelAttribute("disponibilidad") DisponibilidadDTO disponibilidad, HttpSession session) 
    {
        String rol = (String) session.getAttribute("rol");
        if (!"ADMINISTRATIVO".equals(rol)) 
        {
            return "redirect:/login?seccion=trabajadores";
        }

        List<String> dias = disponibilidad.getDias();
        if (dias != null && !dias.isEmpty()) 
        {
            boolean todosCubiertos = trabajadorRepository.contarDiasCubiertos() == 5;
            if (!todosCubiertos) 
            {
                for (String dia : dias) 
                {
                    if (trabajadorRepository.estaDiaOcupado(dia)) 
                    {
                        return "redirect:/trabajadores/disponibilidad?error=dias_vacantes_pendientes";
                    }
                }
            }
        }
        if (trabajadorRepository.guardarDisponibilidad(disponibilidad.getMonitorId(), dias)) 
        {
            return "redirect:/trabajadores/monitores-dia";
        }
        return "redirect:/trabajadores/disponibilidad?error=true";
    }
}