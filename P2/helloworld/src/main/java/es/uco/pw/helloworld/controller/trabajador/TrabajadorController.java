package es.uco.pw.helloworld.controller.trabajador;

import es.uco.pw.helloworld.model.domain.TrabajadorDTO;
import es.uco.pw.helloworld.repository.TrabajadorRepository;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import java.util.List;

@Controller
@RequestMapping("/trabajadores")
public class TrabajadorController {

    private TrabajadorRepository trabajadorRepository;

    public TrabajadorController(TrabajadorRepository trabajadorRepository) {
        this.trabajadorRepository = trabajadorRepository;
    }

    @GetMapping
    public String mostrarMenu() {
        return "trabajadores/index"; 
    }
    
    @GetMapping("/alta")
    public ModelAndView mostrarAlta() 
    {
        ModelAndView mav = new ModelAndView("trabajadores/alta");
        mav.addObject("trabajador", new TrabajadorDTO());
        return mav;
    }

    @PostMapping("/alta")
    public String registrarTrabajador(@ModelAttribute("trabajador") TrabajadorDTO trabajadorDTO) 
    {
        if (trabajadorRepository.existeTrabajador(trabajadorDTO.getDni())) 
        {
            return "redirect:/trabajadores/alta?error=dni_existe"; 
        }

        boolean guardado = trabajadorRepository.guardarTrabajador(trabajadorDTO);
        
        if (guardado) 
        {
            return "redirect:/trabajadores/listado";
        } 
        else 
        {
            return "trabajadores/alta";
        }
    }
    
    @GetMapping("/listado")
    public ModelAndView mostrarListado(@RequestParam(value = "categoria", required = false) String categoria) 
    {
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

    @GetMapping("/disponibilidad")
    public ModelAndView mostrarDisponibilidad() 
    {
        ModelAndView mav = new ModelAndView("trabajadores/disponibilidad");
        mav.addObject("monitores", trabajadorRepository.obtenerMonitores());
        return mav;
    }

    @PostMapping("/disponibilidad")
    public String guardarDisponibilidad(
            @RequestParam("monitorId") Long monitorId, 
            @RequestParam(value = "dias", required = false) List<String> dias) 
    {
        if (dias != null && !dias.isEmpty()) 
        {
            boolean todosCubiertos = trabajadorRepository.contarDiasCubiertos() == 5;
            if (!todosCubiertos) 
            {
                for (String dia : dias) 
                {
                    if (trabajadorRepository.estaDiaOcupado(dia)) 
                    {
                        return "redirect:/trabajadores/disponibilidad?error=dias_vacantes_pendientes";
                    }
                }
            }
        }
        boolean guardado = trabajadorRepository.guardarDisponibilidad(monitorId, dias);
        if (guardado) 
        {
            return "redirect:/trabajadores/monitores-dia";
        } 
        else 
        {
            return "redirect:/trabajadores/disponibilidad?error=true";
        }
    }

    @GetMapping("/monitores-dia")
    public ModelAndView mostrarMonitoresDia(@RequestParam(value = "dia", required = false) String dia) 
    {
        ModelAndView mav = new ModelAndView("trabajadores/monitores-dia");
        if (dia != null && !dia.isEmpty()) 
        {
            mav.addObject("monitores", trabajadorRepository.obtenerMonitoresPorDia(dia));
        } 
        else 
        {
            mav.addObject("monitores", List.of());
        }
        return mav;
    }
}