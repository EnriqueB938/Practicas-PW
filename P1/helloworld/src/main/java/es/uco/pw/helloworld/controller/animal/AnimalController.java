package es.uco.pw.helloworld.controller.animal;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.support.SessionStatus;
import org.springframework.web.servlet.ModelAndView;

import es.uco.pw.helloworld.model.domain.AnimalDTO;
import es.uco.pw.helloworld.model.domain.IngresoDTO;
import es.uco.pw.helloworld.model.domain.RecintoDTO;
import es.uco.pw.helloworld.model.domain.VeterinarioDTO;
import es.uco.pw.helloworld.repository.AnimalRepository;
import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/animales")
public class AnimalController {

    private AnimalRepository animalRepository;

    public AnimalController(AnimalRepository animalRepository) {
        this.animalRepository = animalRepository;
    }

    private boolean tienePermiso(HttpSession session) {
        String rol = (String) session.getAttribute("rol");
        return "VETERINARIO".equals(rol) || "ADMINISTRATIVO".equals(rol);
    }

    @GetMapping
    public String mostrarMenuAnimales(HttpSession session) {
        if (!tienePermiso(session)) {
            return "redirect:/login";
        }
        return "animales/index";
    }

    @GetMapping("/alta")
    public ModelAndView mostrarAlta(HttpSession session) {
        if (!tienePermiso(session)) {
            return new ModelAndView("redirect:/login");
        }
        ModelAndView mav = new ModelAndView("animales/alta");
        mav.addObject("animal", new AnimalDTO());
        mav.addObject("recintos", animalRepository.findAllRecintos());
        return mav;
    }

    @PostMapping("/alta")
    public ModelAndView procesarAltaAnimal(
            @ModelAttribute AnimalDTO animal,
            @RequestParam("recintoId") String recintoId,
            BindingResult result,
            SessionStatus sessionStatus,
            HttpSession session) {
        if (!tienePermiso(session)) {
            return new ModelAndView("redirect:/login");
        }
        if (!result.hasErrors() && animalRepository.addAnimal(animal, recintoId)) {
            sessionStatus.setComplete();
            return new ModelAndView("redirect:/animales/listado");
        }

        ModelAndView mav = new ModelAndView("animales/alta");
        mav.addObject("recintos", animalRepository.findAllRecintos());
        return mav;
    }

    @GetMapping("/listado")
    public ModelAndView mostrarListado(HttpSession session) {
        if (!tienePermiso(session)) {
            return new ModelAndView("redirect:/login");
        }
        ModelAndView mav = new ModelAndView("animales/listado");

        List<AnimalDTO> listaAnimales = animalRepository.findAllAnimals();
        if (listaAnimales == null) {
            listaAnimales = new ArrayList<>();
        }

        mav.addObject("animales", listaAnimales);
        return mav;
    }

    @GetMapping("/recintos")
    public ModelAndView mostrarRecintos(HttpSession session) {
        if (!tienePermiso(session)) {
            return new ModelAndView("redirect:/login");
        }
        ModelAndView mav = new ModelAndView("animales/recintos");
        List<RecintoDTO> listaRecintos = animalRepository.findAllRecintos();
        mav.addObject("recintos", listaRecintos);
        return mav;
    }

    @GetMapping("/recintos/{id}")
    public ModelAndView mostrarAnimalesPorRecinto(@PathVariable("id") Long id, HttpSession session) {
        if (!tienePermiso(session)) {
            return new ModelAndView("redirect:/login");
        }
        ModelAndView mav = new ModelAndView("animales/listado");
        mav.addObject("animales", animalRepository.findAnimalesByRecinto(id));
        return mav;
    }

    @GetMapping("/hospital")
    public ModelAndView mostrarHospital(HttpSession session) {
        if (!tienePermiso(session)) {
            return new ModelAndView("redirect:/login");
        }
        ModelAndView mav = new ModelAndView("animales/hospital");
        mav.addObject("ingresos", animalRepository.findAllHospitalizados());
        return mav;
    }

    @GetMapping("/veterinario")
    public ModelAndView mostrarVeterinario(
            @RequestParam(value = "veterinarioId", required = false) Long veterinarioId,
            HttpSession session) {
        if (!tienePermiso(session)) {
            return new ModelAndView("redirect:/login");
        }
        ModelAndView mav = new ModelAndView("animales/veterinario");
        mav.addObject("veterinarios", animalRepository.findAllVeterinarios());

        List<AnimalDTO> animales = new ArrayList<>();
        if (veterinarioId != null) {
            animales = animalRepository.findAnimalesByVeterinario(veterinarioId);
        }
        mav.addObject("animalesVeterinario", animales);

        return mav;
    }

    @GetMapping("/historial")
    public ModelAndView mostrarHistorialClinico(HttpSession session) {
        if (!tienePermiso(session)) {
            return new ModelAndView("redirect:/login");
        }
        ModelAndView mav = new ModelAndView("animales/historial-clinico");

        mav.addObject("ingreso", new IngresoDTO());
        mav.addObject("ingresos", animalRepository.findAllIngresos());

        List<VeterinarioDTO> listaVeterinarios = animalRepository.findAllVeterinarios();
        mav.addObject("veterinarios", listaVeterinarios);

        return mav;
    }

    @PostMapping("/ingreso")
    public ModelAndView guardarIngreso(@ModelAttribute("ingreso") IngresoDTO ingresoDTO, HttpSession session) {
        if (!tienePermiso(session)) {
            return new ModelAndView("redirect:/login");
        }
        if (animalRepository.saveIngreso(ingresoDTO)) {
            return new ModelAndView("redirect:/animales/historial");
        }

        ModelAndView mav = new ModelAndView("animales/historial-clinico");
        mav.addObject("ingresos", animalRepository.findAllIngresos());
        mav.addObject("veterinarios", animalRepository.findAllVeterinarios());
        return mav;
    }
}