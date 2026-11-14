package es.uco.pw.helloworld.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import jakarta.servlet.http.HttpSession;


import es.uco.pw.helloworld.repository.TrabajadorRepository;
import es.uco.pw.helloworld.model.domain.TrabajadorDTO;

@Controller
public class LoginController {

    private final TrabajadorRepository trabajadorRepository;

    public LoginController(TrabajadorRepository trabajadorRepository) 
    {
        this.trabajadorRepository = trabajadorRepository;
    }

    @GetMapping("/login")
    public String mostrarLogin() 
    {
        return "login";
    }

    @PostMapping("/login")
    public String procesarLogin(@RequestParam String dni, @RequestParam String password, @RequestParam(required = false) String seccion, jakarta.servlet.http.HttpSession session) 
    {
        TrabajadorDTO trabajador = trabajadorRepository.validarLogin(dni, password);
        if (trabajador != null) 
        {
            session.setAttribute("rol", trabajador.getCategoria());
            if (seccion != null && !seccion.isEmpty()) 
            {
                return "redirect:/" + seccion; 
            }
            return "redirect:/"; 
        } 
        else 
        {
            return "redirect:/login?error=true";
        }
    }

    @GetMapping("/logout")
    public String cerrarSesion(jakarta.servlet.http.HttpSession session) 
    {
        session.invalidate();
        return "redirect:/";
    }
}