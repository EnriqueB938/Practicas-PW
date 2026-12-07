package es.uco.pw.helloworld.controller.visita;

import java.util.Arrays;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import es.uco.pw.helloworld.model.domain.SolicitudVisitaDTO;
import es.uco.pw.helloworld.repository.VisitaRepository;
import jakarta.servlet.http.HttpSession;

/**
 * Controlador encargado de asignar automáticamente monitores a las solicitudes pendientes
 */
@Controller
@RequestMapping("/visitas/asignar")
public class AsignacionVisitaController 
{
    private final VisitaRepository visitaRepository;
    private final List<String> DIAS_SEMANA = Arrays.asList("LUNES", "MARTES", "MIERCOLES", "JUEVES", "VIERNES");
    /**
     * Constructor del controlador de asignación de visitas
     *
     * @param visitaRepository Repositorio para consultar solicitudes y asignar monitores
     */
    public AsignacionVisitaController(VisitaRepository visitaRepository) 
    {
        this.visitaRepository = visitaRepository;
    }

    /**
     * Muestra el listado de solicitudes pendientes de que se le asigne un monitor
     *
     * @param session Sesión HTTP actual
     * @return Vista con las solicitudes pendientes o redirección al login
     */
    @GetMapping
    public ModelAndView mostrarAsignar(HttpSession session) 
    {
        String rol = (String) session.getAttribute("rol");
        if (!"MONITOR".equals(rol) && !"ADMINISTRATIVO".equals(rol)) 
        {
            return new ModelAndView("redirect:/login?seccion=visitas");
        }
        ModelAndView mav = new ModelAndView("visitas/asignar");
        mav.addObject("solicitudes", visitaRepository.obtenerSolicitudesPendientes());
        return mav;
    }

    /**
     * Ejecuta el algoritmo para asignar el primer monitor disponible a la solicitud
     *
     * @param solicitudId Identificador de la solicitud pendiente
     * @param session     Sesión HTTP actual
     * @return Redirección a la vista de asignación indicando éxito o motivo del error
     */
    @PostMapping
    public String procesarAsignacion(@RequestParam("solicitudId") Long solicitudId, HttpSession session) 
    {
        String rol = (String) session.getAttribute("rol");
        if (!"MONITOR".equals(rol) && !"ADMINISTRATIVO".equals(rol)) 
        {
            return "redirect:/login?seccion=visitas";
        }

        List<SolicitudVisitaDTO> pendientes = visitaRepository.obtenerSolicitudesPendientes();
        SolicitudVisitaDTO solicitudActual = pendientes.stream().filter(s -> s.getId().equals(solicitudId)).findFirst().orElse(null);

        if (solicitudActual == null) 
        {
            return "redirect:/visitas/asignar?error=notfound";
        }

        List<String> diasOrdenados = DIAS_SEMANA.stream().filter(dia -> solicitudActual.getDiasPreferidos().contains(dia)).toList();

        for (String dia : diasOrdenados) 
        {
            List<Long> monitoresLibres = visitaRepository.obtenerMonitoresLibres(dia);
            if (!monitoresLibres.isEmpty()) 
            {
                visitaRepository.registrarAsignacion(solicitudId, monitoresLibres.get(0), dia);
                return "redirect:/visitas/asignar?exito=true";
            }
        }
        return "redirect:/visitas/asignar?error=sin_monitores";
    }
}