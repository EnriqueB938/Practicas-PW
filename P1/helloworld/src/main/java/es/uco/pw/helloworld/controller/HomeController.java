package es.uco.pw.helloworld.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home(Model model) {
        // "mensaje" es la clave que leeremos en la plantilla HTML
        model.addAttribute("mensaje", "¡Hola! Mi entorno Spring Boot está funcionando correctamente.");
        
        // Retorna el nombre de la plantilla sin la extensión (home.html)
        return "home";
    }
}