package es.uco.pw.helloworld.controller.visita;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import es.uco.pw.helloworld.repository.VisitaRepository;
import jakarta.servlet.http.HttpSession;

/**
 * Controlador encargado de consultar y marcar como finalizadas las visitas escolares activas
 */
@Controller
@RequestMapping("/visitas/finalizar")
public class FinalizarVisitaController 
{
    private final VisitaRepository visitaRepository;
    /**
     * Constructor del controlador de finalización de visitas
     *
     * @param visitaRepository Repositorio para consultar y finalizar visitas activas
     */
    public FinalizarVisitaController(VisitaRepository visitaRepository) 
    {
        this.visitaRepository = visitaRepository;
    }

    /**
     * Muestra el listado de visitas actualmente activas
     *
     * @param session Sesión HTTP actual
     * @return Vista con las visitas activas o redirección al login
     */
    @GetMapping
    public ModelAndView mostrarFinalizar(HttpSession session) 
    {
        String rol = (String) session.getAttribute("rol");
        if (!"MONITOR".equals(rol) && !"ADMINISTRATIVO".equals(rol)) 
        {
            return new ModelAndView("redirect:/login?seccion=visitas");
        }
        ModelAndView mav = new ModelAndView("visitas/finalizar");
        mav.addObject("visitasActivas", visitaRepository.obtenerVisitasActivas());
        return mav;
    }

    /**
     * Marca una visita asignada como finalizada
     *
     * @param asignacionId Identificador de la asignación de visita
     * @param session      Sesión HTTP actual
     * @return Redirección a la vista de finalización con confirmación
     */
    @PostMapping
    public String procesarFinalizacion(@RequestParam("asignacionId") Long asignacionId, HttpSession session) 
    {
        String rol = (String) session.getAttribute("rol");
        if (!"MONITOR".equals(rol) && !"ADMINISTRATIVO".equals(rol)) 
        {
            return "redirect:/login?seccion=visitas";
        }
        visitaRepository.finalizarVisita(asignacionId);
        return "redirect:/visitas/finalizar?exito=true";
    }
}