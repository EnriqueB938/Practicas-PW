package es.uco.pw.helloworld.controller.adopcion;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdopcionController {
    @GetMapping("/adopciones")
    public String nuevaAdopcion() {
        return "adopciones/index";
    }
}