package es.uco.pw.helloworld.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import jakarta.servlet.http.HttpSession;

import es.uco.pw.helloworld.repository.TrabajadorRepository;
import es.uco.pw.helloworld.model.domain.TrabajadorDTO;

/**
 * Controlador que gestiona el inicio y cierre de sesión
 * de los trabajadores mediante HttpSession.
 */
@Controller
public class LoginController {

    private final TrabajadorRepository trabajadorRepository;

    /**
     * Constructor del controlador de login.
     *
     * @param trabajadorRepository Repositorio de trabajadores para validar credenciales.
     */
    public LoginController(TrabajadorRepository trabajadorRepository) 
    {
        this.trabajadorRepository = trabajadorRepository;
    }

    /**
     * Muestra el formulario de inicio de sesión.
     *
     * @param seccion Sección a la que intenta acceder el usuario.
     * @param model   Modelo para pasar atributos a la vista.
     * @return Nombre de la vista de login.
     */
    @GetMapping("/login")
    public String mostrarLogin(@RequestParam(required = false) String seccion, Model model) 
    {
        model.addAttribute("seccion", seccion);
        return "login";
    }

    /**
     * Procesa las credenciales introducidas, guarda el rol en sesión y redirige
     * a la sección solicitada si el trabajador tiene permisos.
     *
     * @param dni      DNI del trabajador.
     * @param password Contraseña del trabajador.
     * @param seccion  Sección de destino tras el login.
     * @param session  Sesión HTTP actual.
     * @return Redirección a la sección correspondiente o de vuelta al login con error.
     */
    @PostMapping("/login")
    public String procesarLogin(@RequestParam String dni, @RequestParam String password, @RequestParam(required = false) String seccion, HttpSession session) 
    {
        TrabajadorDTO trabajador = trabajadorRepository.validarLogin(dni, password);

        if (trabajador == null) 
        {
            return redirigirConError(seccion);
        }

        String rol = trabajador.getCategoria();

        if (seccion != null && !seccion.isEmpty() && !tienePermiso(rol, seccion)) 
        {
            return redirigirConError(seccion);
        }

        session.setAttribute("usuarioLogueado", trabajador.getNombre());
        session.setAttribute("rol", rol);

        if (seccion != null && !seccion.isEmpty()) 
        {
            return "redirect:/" + seccion;
        }
        return "redirect:/";
    }

    /**
     * Cierra la sesión activa eliminando todos los atributos almacenados.
     *
     * @param session Sesión HTTP actual.
     * @return Redirección a la página de inicio.
     */
    @GetMapping("/logout")
    public String cerrarSesion(HttpSession session) 
    {
        session.invalidate();
        return "redirect:/";
    }

    /**
     * Comprueba si un rol tiene permiso para acceder a una vista concreta.
     *
     * @param rol     Categoría del trabajador (ADMINISTRATIVO, VETERINARIO, MONITOR).
     * @param seccion Nombre de la sección solicitada.
     * @return true si tiene acceso, false en caso contrario.
     */
    private boolean tienePermiso(String rol, String seccion) 
    {
        if ("ADMINISTRATIVO".equals(rol)) 
        {
            return true;
        }
        if ("VETERINARIO".equals(rol)) 
        {
            return "animales".equals(seccion) || "adopciones".equals(seccion);
        }
        if ("MONITOR".equals(rol)) 
        {
            return "visitas".equals(seccion);
        }
        return false;
    }

    /**
     * Redirecciona al login en caso de que las credenciales den error y no salta de seccion/vista.
     *
     * @param seccion Sección original solicitada.
     * @return Cadena de redirección hacia el formulario de login con error.
     */
    private String redirigirConError(String seccion) 
    {
        if (seccion != null && !seccion.isEmpty()) 
        {
            return "redirect:/login?error=true&seccion=" + seccion;
        }
        return "redirect:/login?error=true";
    }
}