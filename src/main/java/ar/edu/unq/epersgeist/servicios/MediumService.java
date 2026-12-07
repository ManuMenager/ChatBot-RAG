package ar.edu.unq.epersgeist.servicios;

import ar.edu.unq.epersgeist.modelo.Coordenada;
import ar.edu.unq.epersgeist.modelo.Espiritu;
import ar.edu.unq.epersgeist.modelo.Medium;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface MediumService {
    void guardar(Medium medium, Coordenada coordenada);
    Medium recuperar(Long mediumId);
    void eliminar(Medium medium);
    void descansar(Long mediumId);
    void exorcizar(Long idMediumExorcista, Long idMediumAExorcizar);
    List<Espiritu> espiritus(Long mediumId);
    Espiritu invocar(Long mediumId, Long espirituId);
    void eliminarTodos();
    List<Medium> recuperarTodos();
    Medium actualizar(Medium recuperado);
    void mover(Long mediumId, double latitud, double longitud);
    Optional<Medium> recuperarPorNombre(String nombre);
    List<Espiritu> espiritusAngelicales(Long idMediumExorcista);
    List<Espiritu> espiritusDemoniacos(Long idMediumAExorcizar);
    boolean existeConNombre(String nombreBuscado);
    List<Medium> mediumsConMasDemoniosEn(String nombreSantuario, Pageable pageable);
    List<Medium> mediumsConMasAngelesEn(String nombreSantuario, Pageable pageable);
    boolean existeMediumEnUbicacion(Long ubicacionId);
    List<Medium> mediumsConMasDemonios(Pageable pageable);
    List<Medium> mediumsConMasAngeles(Pageable pageable);
}
