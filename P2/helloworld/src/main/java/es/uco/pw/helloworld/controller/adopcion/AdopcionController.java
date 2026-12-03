package es.uco.pw.helloworld.controller.adopcion;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.support.SessionStatus;
import org.springframework.web.servlet.ModelAndView;

import jakarta.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.List;

import es.uco.pw.helloworld.model.domain.AdopcionDTO;
import es.uco.pw.helloworld.model.domain.FallecimientoDTO;
import es.uco.pw.helloworld.repository.AdopcionRepository;

@Controller
@RequestMapping("/adopciones")
public class AdopcionController {

    private AdopcionRepository adopcionRepository;

    public AdopcionController(AdopcionRepository adopcionRepository) {
        this.adopcionRepository = adopcionRepository;
    }

    private boolean tienePermiso(HttpSession session) {
        String rol = (String) session.getAttribute("rol");
        return "VETERINARIO".equals(rol) || "ADMINISTRATIVO".equals(rol);
    }

    @GetMapping
    public String mostrarMenuAdopciones(HttpSession session) {
        if (!tienePermiso(session)) {
            return "redirect:/login";
        }
        return "adopciones/index";
    }

    @GetMapping("/alta")
    public ModelAndView mostrarAlta(HttpSession session) {
        if (!tienePermiso(session)) {
            return new ModelAndView("redirect:/login");
        }
        ModelAndView mav = new ModelAndView("adopciones/alta");
        mav.addObject("adopcion", new AdopcionDTO());
        return mav;
    }

    @PostMapping("/alta")
    public String procesarAltaAdopcion(@ModelAttribute("adopcion") AdopcionDTO adopcion, org.springframework.validation.BindingResult result, SessionStatus sessionStatus, HttpSession session) {
        if (!tienePermiso(session)) {
            return "redirect:/login";
        }
        if (result.hasErrors()) {
            System.err.println("=== ERRORES EN EL FORMULARIO DE ADOPCIÓN: " + result.getAllErrors() + " ===");
            return "adopciones/alta";
        }

        boolean success = adopcionRepository.addAdopcion(adopcion);

        if (success) {
            System.out.println("=== ÉXITO: ADOPCIÓN GUARDADA EN MYSQL ===");
            sessionStatus.setComplete();
            return "redirect:/adopciones/listado";
        } else {
            System.err.println("=== ERROR AL GUARDAR LA ADOPCIÓN EN MYSQL ===");
            return "adopciones/alta";
        }
    }

    @GetMapping("/listado")
    public ModelAndView mostrarListadoAdopciones(HttpSession session) {
        if (!tienePermiso(session)) {
            return new ModelAndView("redirect:/login");
        }
        ModelAndView mav = new ModelAndView("adopciones/listado");
        
        List<AdopcionDTO> listaAdopciones = adopcionRepository.findAllAdopciones();
        
        if (listaAdopciones == null) {
            listaAdopciones = new ArrayList<>();
        }
        
        mav.addObject("adopciones", listaAdopciones);
        return mav;
    }

    @GetMapping("/fallecimiento")
    public ModelAndView mostrarFallecimiento(HttpSession session) {
        if (!tienePermiso(session)) {
            return new ModelAndView("redirect:/login");
        }
        ModelAndView mav = new ModelAndView("adopciones/fallecimiento");
        mav.addObject("fallecimiento", new FallecimientoDTO()); 
        return mav;
    }

    @PostMapping("/fallecimiento")
    public String procesarFallecimiento(@ModelAttribute("fallecimiento") FallecimientoDTO fallecimiento, org.springframework.validation.BindingResult result, SessionStatus sessionStatus, HttpSession session) {
        if (!tienePermiso(session)) {
            return "redirect:/login";
        }
        if (result.hasErrors()) {
            return "adopciones/fallecimiento";
        }

        boolean success = adopcionRepository.registrarFallecimiento(fallecimiento);

        if (success) {
            System.out.println("=== ÉXITO: FALLECIMIENTO REGISTRADO ===");
            sessionStatus.setComplete();
            return "redirect:/adopciones/listado";
        } else {
            System.err.println("=== ERROR AL REGISTRAR FALLECIMIENTO EN MYSQL ===");
            return "adopciones/fallecimiento";
        }
    }

    @GetMapping("/persona")
    public ModelAndView mostrarAdopcionesPersona(@RequestParam(name = "dni", required = false) String dni, HttpSession session) {
        if (!tienePermiso(session)) {
            return new ModelAndView("redirect:/login");
        }
        ModelAndView mav = new ModelAndView("adopciones/persona");
        List<AdopcionDTO> listaAdopciones = new ArrayList<>();
        
        if (dni != null && !dni.trim().isEmpty()) {
            listaAdopciones = adopcionRepository.findAdopcionesByDni(dni);
        }
        
        mav.addObject("adopciones", listaAdopciones); 
        return mav;
    }
}