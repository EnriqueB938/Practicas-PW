package es.uco.pw.helloworld.controller.adopcion;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

import es.uco.pw.helloworld.model.domain.AdopcionDTO;
import es.uco.pw.helloworld.repository.AdopcionRepository;
import jakarta.servlet.http.HttpSession;

/**
 * Controlador encargado de mostrar el listado completo de adopciones
 */
@Controller
@RequestMapping("/adopciones/listado")
public class ListadoAdopcionController {

    private final AdopcionRepository adopcionRepository;

    /**
     * Constructor del controlador de listado de adopciones
     *
     * @param adopcionRepository Repositorio para consultar las adopciones
     */
    public ListadoAdopcionController(AdopcionRepository adopcionRepository) 
    {
        this.adopcionRepository = adopcionRepository;
    }

    /**
     * Muestra el listado general de adopciones registradas
     *
     * @param session Sesión HTTP actual
     * @return Vista con la lista de adopciones o redirección al login
     */
    @GetMapping
    public ModelAndView mostrarListadoAdopciones(HttpSession session) 
    {
        String rol = (String) session.getAttribute("rol");
        if (!"VETERINARIO".equals(rol) && !"ADMINISTRATIVO".equals(rol)) 
        {
            return new ModelAndView("redirect:/login?seccion=adopciones");
        }
        ModelAndView mav = new ModelAndView("adopciones/listado");

        List<AdopcionDTO> listaAdopciones = adopcionRepository.findAllAdopciones();
        if (listaAdopciones == null) 
        {
            listaAdopciones = new ArrayList<>();
        }

        mav.addObject("adopciones", listaAdopciones);
        return mav;
    }
}
