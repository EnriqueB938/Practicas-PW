package es.uco.pw.helloworld.controller.trabajador;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class TrabajadorController {
    @GetMapping("/trabajadores")
    public String altaTrabajador() {
        return "trabajadores/index";
    }
}