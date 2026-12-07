package es.uco.pw.helloworld.controller.adopcion;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import es.uco.pw.helloworld.model.domain.AdopcionDTO;
import es.uco.pw.helloworld.repository.AdopcionRepository;
import jakarta.servlet.http.HttpSession;

/**
 * Controlador encargado de consultar las adopciones realizadas a través de un DNI
 */
@Controller
@RequestMapping("/adopciones/persona")
public class ConsultaAdopcionPersonaController 
{
    private final AdopcionRepository adopcionRepository;
    /**
     * Constructor del controlador de consulta de adopciones por persona
     *
     * @param adopcionRepository Repositorio para buscar adopciones por DNI
     */
    public ConsultaAdopcionPersonaController(AdopcionRepository adopcionRepository) 
    {
        this.adopcionRepository = adopcionRepository;
    }

    /**
     * Muestra el buscador y los resultados de adopciones asociadas a un DNI
     *
     * @param dni     DNI del adoptante a buscar
     * @param session Sesión HTTP actual
     * @return Vista con el listado filtrado de adopciones
     */
    @GetMapping
    public ModelAndView mostrarAdopcionesPersona(@RequestParam(name = "dni", required = false) String dni,HttpSession session) 
    {
        String rol = (String) session.getAttribute("rol");
        if (!"VETERINARIO".equals(rol) && !"ADMINISTRATIVO".equals(rol)) 
        {
            return new ModelAndView("redirect:/login?seccion=adopciones");
        }
        ModelAndView mav = new ModelAndView("adopciones/persona");
        List<AdopcionDTO> listaAdopciones = new ArrayList<>();

        if (dni != null && !dni.trim().isEmpty()) 
        {
            listaAdopciones = adopcionRepository.findAdopcionesByDni(dni);
        }
        mav.addObject("adopciones", listaAdopciones);
        return mav;
    }
}