package es.uco.pw.helloworld.controller.visita;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

import es.uco.pw.helloworld.model.domain.SolicitudVisitaDTO;
import es.uco.pw.helloworld.repository.VisitaRepository;
import jakarta.servlet.http.HttpSession;

/**
 * Controlador encargado de registrar nuevas solicitudes de visita escolar
 */
@Controller
@RequestMapping("/visitas/solicitudes")
public class SolicitudVisitaController 
{
    private final VisitaRepository visitaRepository;
    /**
     * Constructor del controlador de solicitudes de visita
     *
     * @param visitaRepository Repositorio para gestionar solicitudes y centros
     */
    public SolicitudVisitaController(VisitaRepository visitaRepository) 
    {
        this.visitaRepository = visitaRepository;
    }

    /**
     * Muestra el formulario para crear una nueva solicitud de visita
     *
     * @param session Sesión HTTP actual
     * @return Vista con el DTO de solicitud y la lista de centros registrados
     */
    @GetMapping
    public ModelAndView mostrarAltaSolicitud(HttpSession session) 
    {
        String rol = (String) session.getAttribute("rol");
        if (!"MONITOR".equals(rol) && !"ADMINISTRATIVO".equals(rol)) 
        {
            return new ModelAndView("redirect:/login?seccion=visitas");
        }
        ModelAndView mav = new ModelAndView("visitas/solicitudes");
        mav.addObject("solicitud", new SolicitudVisitaDTO());
        mav.addObject("centros", visitaRepository.obtenerCentros());
        return mav;
    }

    /**
     * Procesa y guarda una solicitud de visita escolar
     *
     * @param solicitud Datos de la solicitud enviados desde el formulario
     * @param session   Sesión HTTP actual
     * @return Redirección al menú de visitas si tiene éxito o vuelta al formulario con error
     */
    @PostMapping
    public String registrarSolicitud(@ModelAttribute("solicitud") SolicitudVisitaDTO solicitud, HttpSession session) 
    {
        String rol = (String) session.getAttribute("rol");
        if (!"MONITOR".equals(rol) && !"ADMINISTRATIVO".equals(rol)) 
        {
            return "redirect:/login?seccion=visitas";
        }
        if (visitaRepository.guardarSolicitud(solicitud)) 
        {
            return "redirect:/visitas";
        }
        return "redirect:/visitas/solicitudes?error=true";
    }
}
