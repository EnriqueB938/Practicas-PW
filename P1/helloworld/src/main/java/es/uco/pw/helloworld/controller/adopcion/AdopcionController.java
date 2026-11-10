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

    @GetMapping("/alta")
    public ModelAndView mostrarAltaAdopcion() {
        ModelAndView mav = new ModelAndView("adopciones/alta");
        mav.addObject("adopcion", new AdopcionForm());
        return mav;
    }

    @GetMapping("/listado")
    public ModelAndView mostrarListadoAdopciones() {
        ModelAndView mav = new ModelAndView("adopciones/listado");
        mav.addObject("adopciones", new ArrayList<Adopcion>());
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