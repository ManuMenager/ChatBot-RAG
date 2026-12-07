package ar.edu.unq.epersgeist.controller;
import ar.edu.unq.epersgeist.controller.DTOs.response.ReporteSantuarioResponse;
import ar.edu.unq.epersgeist.servicios.EstadisticaService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin
@RequestMapping("/estadisticas")
public class EstadisticaControllerREST {
    private final EstadisticaService estadisticaService;

    public EstadisticaControllerREST(EstadisticaService estadisticaService) {
        this.estadisticaService = estadisticaService;
    }

    @GetMapping({"/santuario-corrupto"})
    public ReporteSantuarioResponse santuarioCorrupto(){
        return ReporteSantuarioResponse.desdeModelo(estadisticaService.santuarioCorrupto());
    }

    @GetMapping("/ubicaciones-frias")
    public List<String> obtenerNombresUbicacionesFrias(){
        return estadisticaService.ubicacionesFrias();
    }

    @GetMapping("/ubicaciones-conflictivas")
    public List<String> obtenerUbicacionesConflictivas(){ return estadisticaService.ubicacionesConflictivas(); }

    @GetMapping("/sucesos")
    public Map<String, Integer> obtenerSucesos() {
        return estadisticaService.sucesos();
    }

    @PostMapping("/normalizar")
    public void normalizar(){
        estadisticaService.normalize();
    }
}