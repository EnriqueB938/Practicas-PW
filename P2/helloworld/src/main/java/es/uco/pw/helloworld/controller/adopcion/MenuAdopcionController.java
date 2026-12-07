package es.uco.pw.helloworld.controller.adopcion;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import jakarta.servlet.http.HttpSession;

/**
 * Controlador encargado de mostrar el menú principal de adopciones
 */
@Controller
@RequestMapping("/adopciones")
public class MenuAdopcionController 
{
    /**
     * Muestra la vista del menú de adopciones si el usuario tiene rol autorizado
     *
     * @param session Sesión HTTP actual
     * @return Nombre de la vista del menú o redirección al login
     */
    @GetMapping
    public String mostrarMenuAdopciones(HttpSession session) 
    {
        String rol = (String) session.getAttribute("rol");
        if (!"VETERINARIO".equals(rol) && !"ADMINISTRATIVO".equals(rol)) 
        {
            return "redirect:/login?seccion=adopciones";
        }
        return "adopciones/index";
    }
}