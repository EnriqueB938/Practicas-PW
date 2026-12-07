package es.uco.pw.helloworld.controller.visita;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import jakarta.servlet.http.HttpSession;

/**
 * Controlador encargado de mostrar el menú principal de visitas escolares
 */
@Controller
@RequestMapping("/visitas")
public class MenuVisitaController 
{
    /**
     * Muestra la vista del menú de visitas si el usuario tiene rol autorizado
     *
     * @param session Sesión HTTP actual
     * @return Nombre de la vista del menú o redirección al login
     */
    @GetMapping
    public String mostrarMenu(HttpSession session) 
    {
        String rol = (String) session.getAttribute("rol");
        if (!"MONITOR".equals(rol) && !"ADMINISTRATIVO".equals(rol)) 
        {
            return "redirect:/login?seccion=visitas";
        }
        return "visitas/index";
    }
}