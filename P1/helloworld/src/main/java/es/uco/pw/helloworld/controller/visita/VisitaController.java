package es.uco.pw.helloworld.controller.visita;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.ModelAndView;
import java.util.ArrayList;

import es.uco.pw.helloworld.model.domain.Asignacion;
import es.uco.pw.helloworld.model.domain.CentroEducativo;
import es.uco.pw.helloworld.model.domain.SolicitudVisitaDTO;

@Controller
public class VisitaController {

    @GetMapping("/visitas")
    public String mostrarMenuVisitas() {
        return "visitas/index"; 
    }

    @GetMapping("/visitas/centros")
    public ModelAndView mostrarCentros() {
        ModelAndView mav = new ModelAndView("visitas/centros");
        mav.addObject("centro", new CentroEducativo()); 
        return mav;
    }

    @GetMapping("/visitas/solicitudes")
    public ModelAndView mostrarSolicitudes() {
        ModelAndView mav = new ModelAndView("visitas/solicitudes");
        mav.addObject("solicitud", new SolicitudVisitaDTO()); 
        mav.addObject("centros", new ArrayList<>()); 
        return mav;
    }

    @GetMapping("/visitas/asignar")
    public ModelAndView mostrarAsignar() {
        ModelAndView mav = new ModelAndView("visitas/asignar");
        mav.addObject("asignacion", new Asignacion()); 
        mav.addObject("solicitudes", new ArrayList<>()); 
        mav.addObject("monitoresDisponibles", new ArrayList<>()); 
        return mav;
    }

    @GetMapping("/visitas/finalizar")
    public ModelAndView mostrarFinalizar() {
        ModelAndView mav = new ModelAndView("visitas/finalizar");
        mav.addObject("solicitudesAsignadas", new ArrayList<>()); 
        return mav;
    }
}