package ar.edu.unq.epersgeist.servicios;

import ar.edu.unq.epersgeist.modelo.*;
import ar.edu.unq.epersgeist.servicios.DTOs.UbicacionNeoDTO;
import ar.edu.unq.epersgeist.servicios.DTOs.UbicacionSQLDTO;

import java.util.List;
import java.util.Optional;

public interface UbicacionService {
    void guardar(Ubicacion ubicacion, List<Coordenada> coordenadas);
    Ubicacion recuperar(Long ubicacionId);
    void eliminar(Ubicacion ubicacion);
    List<Ubicacion> recuperarTodos();
    List<Espiritu> espiritusEn(Long ubicacionId);
    List<Medium> mediumsSinEspiritusEn(Long ubicacionId);
    void eliminarTodos();
    Ubicacion actualizar(Ubicacion ubicacion);
    void conectar(Long idOrigen, Long idDestino, Long costo);
    Boolean estanConectadas(Long idOrigen, Long idDestino);
    Long obtenerCosto(Long idOrigen, Long idDestino);
    List<UbicacionSQLDTO> ubicacionesSobrecargadas(Integer umbralDeEnergia);
    List<UbicacionNeoDTO> caminoMasCorto(Long idOrigen, Long idDestino);
    List<UbicacionNeoDTO> caminoMasRentable(Long idOrigen, Long idDestino);
    List<HarmonicResult> harmonicResult(List<Long> ids);
    Optional<Ubicacion> recuperarPorNombre(String nombre);
}

