package es.uco.pw.helloworld.controller.trabajador;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;
import java.util.ArrayList;

import es.uco.pw.helloworld.model.domain.Trabajador;

@Controller
@RequestMapping("/trabajadores")
public class TrabajadorController {

    @GetMapping
    public String mostrarMenuTrabajadores() {
        return "trabajadores/index"; 
    }

    @GetMapping("/alta")
    public ModelAndView mostrarAlta() {
        ModelAndView mav = new ModelAndView("trabajadores/alta");
        mav.addObject("trabajador", new Trabajador()); 
        return mav;
    }

    @GetMapping("/disponibilidad")
    public ModelAndView mostrarDisponibilidad() {
        ModelAndView mav = new ModelAndView("trabajadores/disponibilidad");
        mav.addObject("monitores", new ArrayList<>()); 
        return mav;
    }

    @GetMapping("/listado")
    public ModelAndView mostrarListado() {
        ModelAndView mav = new ModelAndView("trabajadores/listado");
        mav.addObject("trabajadores", new ArrayList<>()); 
        return mav;
    }

    @GetMapping("/monitores-dia")
    public ModelAndView mostrarMonitoresDia() {
        ModelAndView mav = new ModelAndView("trabajadores/monitores-dia");
        mav.addObject("monitores", new ArrayList<>()); 
        return mav;
    }
}