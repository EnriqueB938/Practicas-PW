package es.uco.pw.helloworld.controller.trabajador;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import jakarta.servlet.http.HttpSession;

/**
 * Controlador encargado de mostrar el menú principal de la vista trabajadores
 */
@Controller
@RequestMapping("/trabajadores")
public class MenuTrabajadorController 
{
    /**
     * Muestra la vista del menú de trabajadores si el usuario es administrativo
     *
     * @param session Sesión HTTP actual
     * @return Nombre de la vista del menú o redirección al login
     */
    @GetMapping
    public String mostrarMenu(HttpSession session) 
    {
        String rol = (String) session.getAttribute("rol");
        if (!"ADMINISTRATIVO".equals(rol)) 
        {
            return "redirect:/login?seccion=trabajadores";
        }
        return "trabajadores/index";
    }
}