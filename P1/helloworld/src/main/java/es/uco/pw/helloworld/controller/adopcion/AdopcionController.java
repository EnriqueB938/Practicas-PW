package es.uco.pw.helloworld.controller.adopcion;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;
import java.util.ArrayList;

import es.uco.pw.helloworld.model.domain.Fallecimiento;
import es.uco.pw.helloworld.model.domain.Adopcion;

@Controller
@RequestMapping("/adopciones")
public class AdopcionController {

    @GetMapping
    public String mostrarMenuAdopciones() {
        return "adopciones/index";
    }

    @GetMapping("/fallecimiento")
    public ModelAndView mostrarFallecimiento() {
        ModelAndView mav = new ModelAndView("adopciones/fallecimiento");
        mav.addObject("fallecimiento", new Fallecimiento()); 
        return mav;
    }

    @GetMapping("/persona")
    public ModelAndView mostrarAdopcionesPersona() {
        ModelAndView mav = new ModelAndView("adopciones/persona");
        mav.addObject("adopciones", new ArrayList<Adopcion>()); 
        return mav;
    }
}