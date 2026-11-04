package es.uco.pw.helloworld.controller.animal;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;
import java.util.ArrayList;

import es.uco.pw.helloworld.model.domain.Animal;
import es.uco.pw.helloworld.model.domain.IngresoHospital;
import es.uco.pw.helloworld.model.domain.Recinto;
import es.uco.pw.helloworld.model.domain.Trabajador; 
@Controller
@RequestMapping("/animales")
public class AnimalController {

    @GetMapping
    public String mostrarMenuAnimales() {
        return "animales/index"; 
    }

    @GetMapping("/alta")
    public ModelAndView mostrarAlta() {
        ModelAndView mav = new ModelAndView("animales/alta"); 
        mav.addObject("animal", new Animal()); 
        mav.addObject("recintos", new ArrayList<Recinto>()); 
        return mav;
    }

    @GetMapping("/historial")
    public ModelAndView mostrarHistorial() {
        ModelAndView mav = new ModelAndView("animales/historial-clinico");
        mav.addObject("ingreso", new IngresoHospital()); 
        mav.addObject("veterinarios", new ArrayList<Trabajador>()); 
        mav.addObject("ingresos", new ArrayList<IngresoHospital>()); 
        return mav;
    }

    @GetMapping("/recintos")
    public ModelAndView mostrarRecintos() {
        ModelAndView mav = new ModelAndView("animales/recintos");
        mav.addObject("recintos", new ArrayList<Recinto>()); 
        return mav;
    }

    @GetMapping("/hospital")
    public ModelAndView mostrarHospital() {
        ModelAndView mav = new ModelAndView("animales/hospital");
        mav.addObject("ingresos", new ArrayList<IngresoHospital>()); 
        return mav;
    }

    @GetMapping("/veterinario")
    public ModelAndView mostrarVeterinario() {
        ModelAndView mav = new ModelAndView("animales/veterinario");
        mav.addObject("veterinarios", new ArrayList<Trabajador>()); 
        mav.addObject("animalesVeterinario", new ArrayList<Animal>()); 
        return mav;
    }
}