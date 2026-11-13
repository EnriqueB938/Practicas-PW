package es.uco.pw.helloworld.controller.visita;

import es.uco.pw.helloworld.model.domain.*;
import es.uco.pw.helloworld.repository.VisitaRepository;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.util.Arrays;
import java.util.List;

@Controller
@RequestMapping("/visitas")
public class VisitaController 
{
    private final VisitaRepository visitaRepository;
    private final List<String> DIAS_SEMANA = Arrays.asList("LUNES", "MARTES", "MIERCOLES", "JUEVES", "VIERNES");

    public VisitaController(VisitaRepository visitaRepository) 
    {
        this.visitaRepository = visitaRepository;
    }

    @GetMapping
    public String mostrarMenu() 
    {
        return "visitas/index"; 
    }

    @GetMapping("/centros")
    public ModelAndView mostrarAltaCentro() 
    {
        ModelAndView mav = new ModelAndView("visitas/centros");
        mav.addObject("centro", new CentroEducativoDTO());
        return mav;
    }

    @PostMapping("/centros")
    public String registrarCentro(@ModelAttribute("centro") CentroEducativoDTO centro) 
    {
        if (visitaRepository.guardarCentro(centro)) 
        {
            return "redirect:/visitas";
        }
        return "redirect:/visitas/centros?error=true";
    }

    @GetMapping("/solicitudes")
    public ModelAndView mostrarAltaSolicitud() 
    {
        ModelAndView mav = new ModelAndView("visitas/solicitudes");
        mav.addObject("solicitud", new SolicitudVisitaDTO());
        mav.addObject("centros", visitaRepository.obtenerCentros());
        return mav;
    }

    @PostMapping("/solicitudes")
    public String registrarSolicitud(@ModelAttribute("solicitud") SolicitudVisitaDTO solicitud) 
    {
        if (visitaRepository.guardarSolicitud(solicitud)) 
        {
            return "redirect:/visitas";
        }
        return "redirect:/visitas/solicitudes?error=true";
    }

    @GetMapping("/asignar")
    public ModelAndView mostrarAsignar() 
    {
        ModelAndView mav = new ModelAndView("visitas/asignar");
        mav.addObject("solicitudes", visitaRepository.obtenerSolicitudesPendientes());
        return mav;
    }

    @PostMapping("/asignar")
    public String procesarAsignacion(@RequestParam("solicitudId") Long solicitudId) 
    {
        List<SolicitudVisitaDTO> pendientes = visitaRepository.obtenerSolicitudesPendientes();
        SolicitudVisitaDTO solicitudActual = pendientes.stream().filter(s -> s.getId().equals(solicitudId)).findFirst().orElse(null);
        if (solicitudActual == null) 
            return "redirect:/visitas/asignar?error=notfound";

        List<String> diasOrdenados = DIAS_SEMANA.stream().filter(dia -> solicitudActual.getDiasPreferidos().contains(dia)).toList();
        for (String dia : diasOrdenados) 
        {
            List<Long> monitoresLibres = visitaRepository.obtenerMonitoresLibres(dia);
            if (!monitoresLibres.isEmpty()) 
            {
                visitaRepository.registrarAsignacion(solicitudId, monitoresLibres.get(0), dia);
                return "redirect:/visitas/asignar?exito=true";
            }
        }
        return "redirect:/visitas/asignar?error=sin_monitores";
    }

    @GetMapping("/finalizar")
    public ModelAndView mostrarFinalizar() 
    {
        ModelAndView mav = new ModelAndView("visitas/finalizar");
        mav.addObject("visitasActivas", visitaRepository.obtenerVisitasActivas());
        return mav;
    }

    @PostMapping("/finalizar")
    public String procesarFinalizacion(@RequestParam("asignacionId") Long asignacionId) 
    {
        visitaRepository.finalizarVisita(asignacionId);
        return "redirect:/visitas/finalizar?exito=true";
    }
}