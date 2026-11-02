package es.uco.pw.helloworld.controller.animal;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AnimalController {
    @GetMapping("/animales")
    public String altaAnimal() {
        return "animales/index"; 
    }
}
