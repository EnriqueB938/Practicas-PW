package es.uco.pw.helloworld.controller.adopcion;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.support.SessionStatus;
import org.springframework.web.servlet.ModelAndView;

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

    @GetMapping
    public String mostrarMenuAdopciones() {
        return "adopciones/index";
    }

    @GetMapping("/alta")
    public ModelAndView mostrarAlta() {
        // Corregido al nombre real del archivo HTML
        ModelAndView mav = new ModelAndView("adopciones/alta");
        mav.addObject("adopcion", new AdopcionDTO());
        return mav;
    }

    @PostMapping("/alta")
    public String procesarAltaAdopcion(@ModelAttribute("adopcion") AdopcionDTO adopcion, org.springframework.validation.BindingResult result, SessionStatus sessionStatus) {
        if (result.hasErrors()) {
            System.err.println("=== ERRORES EN EL FORMULARIO DE ADOPCIÓN: " + result.getAllErrors() + " ===");
            return "adopciones/alta"; // Corregido al nombre real
        }

        boolean success = adopcionRepository.addAdopcion(adopcion);

        if (success) {
            System.out.println("=== ÉXITO: ADOPCIÓN GUARDADA EN MYSQL ===");
            sessionStatus.setComplete();
            return "redirect:/adopciones/listado";
        } else {
            System.err.println("=== ERROR AL GUARDAR LA ADOPCIÓN EN MYSQL ===");
            return "adopciones/alta"; // Corregido al nombre real
        }
    }

    @GetMapping("/listado")
    public ModelAndView mostrarListado() {
        ModelAndView mav = new ModelAndView("adopciones/listado");
        
        List<AdopcionDTO> listaAdopciones = adopcionRepository.findAllAdopciones();
        
        if (listaAdopciones == null) {
            listaAdopciones = new ArrayList<>();
        }
        
        mav.addObject("adopciones", listaAdopciones);
        return mav;
    }

    @GetMapping("/fallecimiento")
    public ModelAndView mostrarFallecimiento() {
        ModelAndView mav = new ModelAndView("adopciones/fallecimiento");
        mav.addObject("fallecimiento", new FallecimientoDTO()); 
        return mav;
    }

    @PostMapping("/fallecimiento")
    public String procesarFallecimiento(@ModelAttribute("fallecimiento") FallecimientoDTO fallecimiento, org.springframework.validation.BindingResult result, SessionStatus sessionStatus) {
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
    public ModelAndView mostrarAdopcionesPersona() {
        ModelAndView mav = new ModelAndView("adopciones/persona");
        mav.addObject("adopciones", new ArrayList<AdopcionDTO>()); 
        return mav;
    }

    @GetMapping("/alta")
    public ModelAndView mostrarAltaAdopcion() {
        ModelAndView mav = new ModelAndView("adopciones/alta");
        mav.addObject("adopcion", new AdopcionForm());
        return mav;
    }

    @GetMapping("/listado")
    public ModelAndView mostrarListadoAdopciones() {
        ModelAndView mav = new ModelAndView("adopciones/listado");
        mav.addObject("adopciones", new ArrayList<AdopcionDTO>());
        return mav;
    }

    public static class AdopcionForm {

        private String dniAdoptante;
        private String nombre;
        private String apellidos;
        private String direccion;
        private String fechaNacimiento;
        private String telefono;
        private String codigoAnimal;

        public String getDniAdoptante() {
            return dniAdoptante;
        }

        public void setDniAdoptante(String dniAdoptante) {
            this.dniAdoptante = dniAdoptante;
        }

        public String getNombre() {
            return nombre;
        }

        public void setNombre(String nombre) {
            this.nombre = nombre;
        }

        public String getApellidos() {
            return apellidos;
        }

        public void setApellidos(String apellidos) {
            this.apellidos = apellidos;
        }

        public String getDireccion() {
            return direccion;
        }

        public void setDireccion(String direccion) {
            this.direccion = direccion;
        }

        public String getFechaNacimiento() {
            return fechaNacimiento;
        }

        public void setFechaNacimiento(String fechaNacimiento) {
            this.fechaNacimiento = fechaNacimiento;
        }

        public String getTelefono() {
            return telefono;
        }

        public void setTelefono(String telefono) {
            this.telefono = telefono;
        }

        public String getCodigoAnimal() {
            return codigoAnimal;
        }

        public void setCodigoAnimal(String codigoAnimal) {
            this.codigoAnimal = codigoAnimal;
        }
    }
}