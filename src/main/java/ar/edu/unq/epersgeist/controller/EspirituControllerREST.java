package ar.edu.unq.epersgeist.controller;

import ar.edu.unq.epersgeist.controller.DTOs.request.CrearEspirituRequest;
import ar.edu.unq.epersgeist.controller.DTOs.request.DominacionEspirituRequest;
import ar.edu.unq.epersgeist.controller.DTOs.response.EspirituResponse;
import ar.edu.unq.epersgeist.controller.DTOs.request.MediumAndEspirituRequest;
import ar.edu.unq.epersgeist.controller.DTOs.response.MediumResponse;
import ar.edu.unq.epersgeist.modelo.Espiritu;
import ar.edu.unq.epersgeist.modelo.Ubicacion;
import ar.edu.unq.epersgeist.servicios.EspirituService;
import ar.edu.unq.epersgeist.servicios.UbicacionService;
import ar.edu.unq.epersgeist.servicios.impl.Direccion;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@CrossOrigin
@RequestMapping("/espiritus")
final public class EspirituControllerREST {
    private final EspirituService espirituService;
    private final UbicacionService ubicacionService;

    public EspirituControllerREST(EspirituService espirituService, UbicacionService ubicacionService) {
        this.espirituService = espirituService;
        this.ubicacionService = ubicacionService;
    }

    @GetMapping("/")
    public Set<EspirituResponse> obtenerTodosLosEspiritus() {
        return espirituService.recuperarTodos().stream()
                .map(EspirituResponse::desdeModelo)
                .collect(Collectors.toSet());
    }

    @GetMapping("/{id}")
    public EspirituResponse obtenerEspiritu(@PathVariable Long id) {
        return EspirituResponse.desdeModelo(espirituService.recuperar(id));
    }

    @PostMapping("/")
    public ResponseEntity<EspirituResponse> crearEspiritu(@RequestBody CrearEspirituRequest request) {
        Ubicacion ubicacion = ubicacionService.recuperar(request.ubicacionId());
        Espiritu espiritu = request.aModelo(ubicacion);
        espirituService.guardar(espiritu, request.coordenada());
        EspirituResponse response = EspirituResponse.desdeModelo(espiritu);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/conexiones")
    public MediumResponse conectarAlMediumConElEspiritu(@RequestBody MediumAndEspirituRequest dtoConectar) {
        Long idDelMediumAConectar = dtoConectar.mediumId();
        Long idDelEspirituAConectar = dtoConectar.espirituId();
        return MediumResponse.desdeModelo(espirituService.conectar(idDelEspirituAConectar, idDelMediumAConectar));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarEspiritu(@PathVariable Long id) {
        Espiritu espirituRecuperado = espirituService.recuperar(id);
        espirituService.eliminar(espirituRecuperado);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/demoniacos")
    public List<EspirituResponse> obtenerEspiritusDemoniacos(@RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "ASCENDENTE") Direccion dir, @RequestParam(defaultValue = "5") Integer cant){
        return espirituService.espiritusDemoniacos(dir, page, cant).stream().map(EspirituResponse::desdeModelo).toList();
    }

    @PostMapping("/dominaciones")
    public ResponseEntity<Void> dominarEspiritu(@RequestBody DominacionEspirituRequest request) {
        espirituService.dominar(request.espirituDominanteId(), request.espirituADominarId());
        return ResponseEntity.noContent().build();
    }
}
