package ar.edu.unq.epersgeist.controller;

import ar.edu.unq.epersgeist.controller.DTOs.request.*;
import ar.edu.unq.epersgeist.controller.DTOs.response.EspirituResponse;
import ar.edu.unq.epersgeist.controller.DTOs.response.MediumResponse;
import ar.edu.unq.epersgeist.modelo.Medium;
import ar.edu.unq.epersgeist.modelo.Ubicacion;
import ar.edu.unq.epersgeist.servicios.MediumService;
import ar.edu.unq.epersgeist.servicios.UbicacionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import ar.edu.unq.epersgeist.controller.DTOs.response.ExorciseResponse;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin
@RequestMapping("/mediums")
final public class MediumControllerREST {

    private final MediumService mediumService;
    private final UbicacionService ubicacionService;
  
    public MediumControllerREST(MediumService mediumService, UbicacionService ubicacionService) {
        this.mediumService = mediumService;
        this.ubicacionService = ubicacionService;
    }

    @PostMapping("/")
    public ResponseEntity<MediumResponse> crearMedium(@RequestBody MediumRequest req){
        Ubicacion ubicacion = ubicacionService.recuperar(req.ubicacionId());
        Medium medium = req.aModelo(ubicacion);
        mediumService.guardar(medium, req.coordenada());
        MediumResponse response = MediumResponse.desdeModelo(medium);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public MediumResponse obtenerMedium(@PathVariable Long id){
        return MediumResponse.desdeModelo(mediumService.recuperar(id));
    }

    @PostMapping("/invocaciones")
    public EspirituResponse invocarEspirituEnUbicacionDelMedium(@RequestBody MediumAndEspirituRequest dtoInvocar) {
        Long idMedium = dtoInvocar.mediumId();
        Long idEspiritu = dtoInvocar.espirituId();
        return EspirituResponse.desdeModelo(mediumService.invocar(idMedium, idEspiritu));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarMedium(@PathVariable Long id) {
        Medium mediumAEliminar = mediumService.recuperar(id);
        mediumService.eliminar(mediumAEliminar);
        return ResponseEntity.noContent().build();
    }
  
    @PostMapping("/exorcismos")
    public ExorciseResponse realizarExorcismo(@RequestBody ExorciseMediumRequest req) {
        mediumService.exorcizar(req.mediumExorcistaId(), req.mediumAExorcizarId());
        Medium exorcista = mediumService.recuperar(req.mediumExorcistaId());
        Medium exorcizado = mediumService.recuperar(req.mediumAExorcizarId());
        return ExorciseResponse.desdeModelo(exorcista, exorcizado);
    }

    @PostMapping("/{id}/descansar")
    public MediumResponse descansar(@PathVariable Long id) {
        mediumService.descansar(id);
        Medium mediumDescansado = mediumService.recuperar(id);
        return MediumResponse.desdeModelo(mediumDescansado);
    }

    @PostMapping("/movimientos")
    public MediumResponse moverMedium(@RequestBody MoveMediumRequest req) {
        mediumService.mover(req.mediumId(), req.latitud(), req.longitud());
        return MediumResponse.desdeModelo(mediumService.recuperar(req.mediumId()));
    }

    @GetMapping("/{id}/espiritus")
    public List<EspirituResponse> recuperarEspiritus(@PathVariable Long id) {
        Medium medium = mediumService.recuperar(id);
        return medium.getEspiritus().stream()
                .map(EspirituResponse::desdeModelo).toList();
    }

    @GetMapping("/")
    public List<MediumResponse> obtenerMediums() {
        return mediumService.recuperarTodos().stream().map(MediumResponse::desdeModelo).toList();
    }
}
