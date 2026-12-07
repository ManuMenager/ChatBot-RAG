package ar.edu.unq.epersgeist.servicios;

import ar.edu.unq.epersgeist.modelo.Coordenada;
import ar.edu.unq.epersgeist.modelo.Espiritu;
import ar.edu.unq.epersgeist.modelo.Medium;
import ar.edu.unq.epersgeist.servicios.impl.Direccion;

import java.util.List;
import java.util.Optional;

public interface EspirituService {
    void guardar(Espiritu espiritu, Coordenada coordenada);
    Espiritu recuperar(Long espirituId);
    void eliminar(Espiritu espiritu);
    List<Espiritu> recuperarTodos();
    Medium conectar(Long espirituId, Long mediumId);
    void eliminarTodos();
    List<Espiritu> espiritusDemoniacos(Direccion direccion, int pagina, int cantidadPorPagina);
    List<Espiritu> espiritusAngelicales(Direccion direccion, int pagina, int cantidadPorPagina);
    Espiritu actualizar(Espiritu recuperado);
    void dominar(Long espirituDominanteId, Long espirituADominarId);
    Optional<Espiritu> recuperarPorNombre(String nombre);
}
