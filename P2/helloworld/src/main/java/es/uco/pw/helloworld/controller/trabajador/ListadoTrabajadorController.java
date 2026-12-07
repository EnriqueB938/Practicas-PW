package es.uco.pw.helloworld.controller.trabajador;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import es.uco.pw.helloworld.model.domain.TrabajadorDTO;
import es.uco.pw.helloworld.repository.TrabajadorRepository;
import jakarta.servlet.http.HttpSession;

/**
 * Controlador encargado de mostrar el listado de trabajadores con un filtro opcional por categoría
 */
@Controller
@RequestMapping("/trabajadores/listado")
public class ListadoTrabajadorController 
{
    private final TrabajadorRepository trabajadorRepository;
    /**
     * Constructor del controlador de listado de trabajadores
     *
     * @param trabajadorRepository Repositorio para consultar trabajadores
     */
    public ListadoTrabajadorController(TrabajadorRepository trabajadorRepository) 
    {
        this.trabajadorRepository = trabajadorRepository;
    }

    /**
     * Muestra todos los trabajadores o los filtra por categoría
     *
     * @param categoria Categoría por la que filtrar
     * @param session   Sesión HTTP actual
     * @return Vista con la lista de trabajadores o redirección al login
     */
    @GetMapping
    public ModelAndView mostrarListado(@RequestParam(value = "categoria", required = false) String categoria, HttpSession session) 
    {
        String rol = (String) session.getAttribute("rol");
        if (!"ADMINISTRATIVO".equals(rol)) 
        {
            return new ModelAndView("redirect:/login?seccion=trabajadores");
        }
        ModelAndView mav = new ModelAndView("trabajadores/listado");
        List<TrabajadorDTO> trabajadores;
        if (categoria != null && !categoria.isEmpty()) 
        {
            trabajadores = trabajadorRepository.obtenerPorCategoria(categoria);
        } 
        else 
        {
            trabajadores = trabajadorRepository.obtenerTodos();
        }
        mav.addObject("trabajadores", trabajadores);
        return mav;
    }
}
