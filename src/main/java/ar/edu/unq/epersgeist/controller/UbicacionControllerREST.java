package ar.edu.unq.epersgeist.controller;

import ar.edu.unq.epersgeist.controller.DTOs.request.HarmonicResultRequest;
import ar.edu.unq.epersgeist.controller.DTOs.request.UbicacacionUpdateEnergyRequest;
import ar.edu.unq.epersgeist.controller.DTOs.request.UbicacionConnectRequest;
import ar.edu.unq.epersgeist.controller.DTOs.request.UbicacionRequest;
import ar.edu.unq.epersgeist.controller.DTOs.response.ConnectionStatusResponse;
import ar.edu.unq.epersgeist.controller.DTOs.response.EspirituResponse;
import ar.edu.unq.epersgeist.controller.DTOs.response.MediumResponse;
import ar.edu.unq.epersgeist.controller.DTOs.response.UbicacionResponse;
import ar.edu.unq.epersgeist.servicios.excepciones.UmbralInvalidoException;
import ar.edu.unq.epersgeist.modelo.HarmonicResult;
import ar.edu.unq.epersgeist.modelo.Ubicacion;
import ar.edu.unq.epersgeist.servicios.DTOs.UbicacionNeoDTO;
import ar.edu.unq.epersgeist.servicios.DTOs.UbicacionSQLDTO;
import ar.edu.unq.epersgeist.servicios.UbicacionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin
@RequestMapping("/ubicaciones")
public class UbicacionControllerREST {

    private final UbicacionService ubicacionService;

    public UbicacionControllerREST(UbicacionService ubicacionService) {
        this.ubicacionService = ubicacionService;
    }

    @PostMapping("/")
    public ResponseEntity<UbicacionResponse> crearUbicacion(@RequestBody UbicacionRequest requestUbicacion) {
        Ubicacion ubicacionACrear = requestUbicacion.aModelo();
        ubicacionService.guardar(ubicacionACrear, requestUbicacion.coordenadas());
        UbicacionResponse response = UbicacionResponse.desdeModelo(ubicacionService.recuperar(ubicacionACrear.getId()));
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/")
    public List<UbicacionResponse> obtenerTodasLasUbicaciones() {
        return ubicacionService.recuperarTodos().stream().map(UbicacionResponse::desdeModelo).toList();
    }

    @GetMapping("/sobrecargadas")
    public List<UbicacionSQLDTO> obtenerTodasLasUbicacionesQueSuperanElUmbral(@RequestParam Integer umbralDeEnergia) {
        return ubicacionService.ubicacionesSobrecargadas(umbralDeEnergia);
    }

    @GetMapping("/{id}")
    public UbicacionResponse obtenerUbicacion(@PathVariable Long id) {
        return UbicacionResponse.desdeModelo(ubicacionService.recuperar(id));
    }

    @GetMapping("/{id}/espiritus")
    public List<EspirituResponse> obtenerEspiritus(@PathVariable Long id) {
        return ubicacionService.espiritusEn(id).stream()
                .map(EspirituResponse::desdeModelo).toList();
    }

    @GetMapping("/{id}/mediums-sin-espiritus")
    public List<MediumResponse> obtenerMediumsSinEspiritus(@PathVariable Long id) {
        return ubicacionService.mediumsSinEspiritusEn(id).stream()
                .map(MediumResponse::desdeModelo).toList();
    }

    @PostMapping("/conexiones")
    public UbicacionResponse conectarUbicaciones(@RequestBody UbicacionConnectRequest request){
        Long idOrigen = request.idOrigen();
        Long idDestino = request.idDestino();
        Long costo = request.costo();
        ubicacionService.conectar(idOrigen, idDestino, costo);
        Ubicacion origenConectada = ubicacionService.recuperar(idOrigen);
        return UbicacionResponse.desdeModelo(origenConectada);
    }

    @PutMapping("/{id}")
    public UbicacionResponse actualizarEnergia(@PathVariable Long id, @RequestBody UbicacacionUpdateEnergyRequest request) {
        Ubicacion ubicacion = ubicacionService.recuperar(id);
        ubicacion.setEnergia(request.energia());
        Ubicacion actualizada = ubicacionService.actualizar(ubicacion);
        return UbicacionResponse.desdeModelo(actualizada);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarUbicacion(@PathVariable Long id) {
        Ubicacion ubicacion = ubicacionService.recuperar(id);
        ubicacionService.eliminar(ubicacion);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{idOrigen}/estan-conectadas/{idDestino}")
    public ConnectionStatusResponse estanConectadas(@PathVariable Long idOrigen, @PathVariable Long idDestino) {
        Boolean estanConectadas = ubicacionService.estanConectadas(idOrigen, idDestino);
        return new ConnectionStatusResponse(estanConectadas);
    }

    @GetMapping("/{idOrigen}/camino-mas-corto/{idDestino}")
    public List<UbicacionNeoDTO> caminoMasCorto(@PathVariable Long idOrigen, @PathVariable Long idDestino) {
        return this.ubicacionService.caminoMasCorto(idOrigen, idDestino);
    }

    @GetMapping("/{idOrigen}/camino-mas-rentable/{idDestino}")
    public List<UbicacionNeoDTO> caminoMasRentable(@PathVariable Long idOrigen, @PathVariable Long idDestino) {
        return this.ubicacionService.caminoMasRentable(idOrigen, idDestino);
    }

    @PostMapping("/centralidad")
    public List<HarmonicResult> harmonicResult(@RequestBody HarmonicResultRequest request) {
        return this.ubicacionService.harmonicResult(request.ids());
    }
}
