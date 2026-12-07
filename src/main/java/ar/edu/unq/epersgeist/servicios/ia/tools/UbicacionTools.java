package ar.edu.unq.epersgeist.servicios.ia.tools;

import ar.edu.unq.epersgeist.servicios.UbicacionService;
import ar.edu.unq.epersgeist.servicios.ia.tools.DTOs.CaminoDTO;
import ar.edu.unq.epersgeist.servicios.ia.tools.DTOs.EspirituDTO;
import ar.edu.unq.epersgeist.servicios.ia.tools.DTOs.MediumDTO;
import ar.edu.unq.epersgeist.servicios.ia.tools.DTOs.UbicacionDTO;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class UbicacionTools {

    private final UbicacionService ubicacionService;

    public UbicacionTools(UbicacionService ubicacionService) {
        this.ubicacionService = ubicacionService;
    }

    @Tool(description = """
            Consulta la base de datos y devuelve TODAS las ubicaciones registradas en el mundo de Epersgeist.
            INVOCAR ante cualquier pregunta que involucre qué ubicaciones existen, cuáles son,
            listar ubicaciones o conocer las ubicaciones del mundo.
            Devuelve el nombre, el tipo y el nivel de energía de cada ubicación.
            Si la lista está vacía, no existen ubicaciones registradas.
          """)
    public List<UbicacionDTO> obtenerUbicaciones() {

        return ubicacionService.recuperarTodos()
                .stream()
                .map(u -> new UbicacionDTO(
                        u.getNombre(),
                        u.getTipo().name(),
                        u.getEnergia()
                ))
                .toList();
    }

    @Tool(description = """
            Consulta la base de datos y devuelve TODOS los espíritus que habitan una ubicación determinada.
            INVOCAR ante cualquier pregunta que involucre qué espíritus hay, viven, habitan,
            moran o se encuentran en una ubicación específica.
            Recibe el ID interno de la ubicación, obtenido previamente mediante la tool buscarIdPorNombre.
            Devuelve el nombre, el tipo, el nivel de conexión y la ubicación de cada espíritu.
            Si la lista está vacía, no existen espíritus registrados en esa ubicación.
          """)
    public List<EspirituDTO> espiritusEn(Long ubicacionId) {
        return ubicacionService.espiritusEn(ubicacionId)
                .stream()
                .map(e -> new EspirituDTO(
                        e.getNombre(),
                        e.getTipo(),
                        e.getNivelDeConexion(),
                        e.getUbicacion().getNombre()
                ))
                .toList();
    }

    @Tool(description = """
            Consulta la base de datos e indica si dos ubicaciones están conectadas.
            INVOCAR cuando el usuario pregunte si una ubicación está conectada con otra
            o si existe una conexión entre ambas.
            Recibe los IDs internos de ambas ubicaciones, obtenidos previamente mediante
            la tool buscarIdPorNombre.
            Devuelve true si existe conexión y false en caso contrario.
          """)
    public Boolean estanConectadas(Long idOrigen, Long idDestino) {
        return ubicacionService.estanConectadas(idOrigen, idDestino);
    }

    @Tool(description = """
            Consulta la base de datos y devuelve el costo de la conexión directa entre dos ubicaciones.
            INVOCAR cuando el usuario pregunte cuál es el costo de viajar,
            trasladarse o atravesar la conexión entre dos ubicaciones.
            Recibe los IDs internos de ambas ubicaciones, obtenidos previamente mediante la tool buscarIdPorNombre.
            Devuelve el costo exacto de la conexión.
          """)
    public Long obtenerCosto(Long idOrigen, Long idDestino) {
        return ubicacionService.obtenerCosto(idOrigen, idDestino);
    }

    @Tool(description = """
            Consulta la base de datos y devuelve TODOS los médiums de una ubicación que no poseen espíritus ligados.
            INVOCAR cuando el usuario pregunte qué médiums están libres, no tienen espíritus,
            o qué médiums sin espíritus hay en una ubicación.
            Recibe el ID interno de la ubicación, obtenido previamente mediante la tool buscarIdPorNombre.
            Devuelve el nombre, maná actual, maná máximo y ubicación de cada médium.
            Si la lista está vacía, no existen médiums en esa condición.
          """)
    public List<MediumDTO> mediumsSinEspiritusEn(Long ubicacionId) {

        return ubicacionService.mediumsSinEspiritusEn(ubicacionId)
                .stream()
                .map(m -> new MediumDTO(
                        m.getNombre(),
                        m.getMana(),
                        m.getManaMax(),
                        m.getUbicacion().getNombre()
                ))
                .toList();
    }

    @Tool(description = """
            Consulta la base de datos y devuelve TODAS las ubicaciones cuya energía supera un umbral determinado.
            INVOCAR cuando el usuario pregunte si la energía es superior a un valor o superan un determinado umbral de energía.
            Recibe un número entero entre 0 y 99 como umbral de energía.
            Devuelve el nombre, tipo y nivel de energía de cada ubicación encontrada.
            Si la lista está vacía, ninguna ubicación supera el umbral indicado.
          """)
    public List<UbicacionDTO> ubicacionesSobrecargadas(Integer umbral) {

        return ubicacionService.ubicacionesSobrecargadas(umbral)
                .stream()
                .map(u -> new UbicacionDTO(
                        u.nombre(),
                        u.tipo().name(),
                        u.energia()
                ))
                .toList();
    }

    @Tool(description = """
        Consulta la base de datos y devuelve el camino más corto (con menor cantidad de saltos/nodos)
        entre dos ubicaciones, sin considerar el costo de las conexiones.
        INVOCAR cuando el usuario pregunte por el camino, la ruta o el trayecto más corto, más rápido,
        con menos pasos, o cuando pregunte de forma genérica "cómo llego" o "qué caminos existen"
        SIN especificar que le interesa el costo o lo más barato/rentable.
        Si la pregunta del usuario es ambigua y no aclara si prioriza rapidez o costo, INVOCAR ESTA TOOL
        JUNTO CON 'caminoMasRentable' para poder comparar ambas opciones en la respuesta.
        Recibe los IDs internos de la ubicación de origen y destino, obtenidos previamente mediante la tool buscarIdPorNombre.
        Devuelve la secuencia completa de ubicaciones que forman el camino más corto.
        Si no existe un camino, no devuelve resultados.
      """)
    public Object caminoMasCorto(Long idOrigen, Long idDestino) {
        try {
            return ubicacionService.caminoMasCorto(idOrigen, idDestino)
                    .stream()
                    .map(u -> new CaminoDTO(
                            u.nombre(),
                            u.tipo().name()
                    ))
                    .toList();
        } catch (RuntimeException e) {
            return Map.of("error", e.getMessage());
        }
    }

    @Tool(description = """
        Consulta la base de datos y devuelve el camino más rentable (de menor costo total acumulado)
        entre dos ubicaciones, sin importar la cantidad de saltos/nodos que tenga.
        INVOCAR cuando el usuario pregunte por el camino, la ruta o el trayecto más rentable, más barato,
        económico o de menor costo entre dos ubicaciones.
        Si la pregunta del usuario es ambigua y no aclara si prioriza rapidez o costo, INVOCAR ESTA TOOL
        JUNTO CON 'caminoMasCorto' para poder comparar ambas opciones en la respuesta.
        Recibe los IDs internos de la ubicación de origen y destino, obtenidos previamente mediante la tool buscarIdPorNombre.
        Devuelve la secuencia completa de ubicaciones que forman el camino más rentable.
        Si no existe un camino, no devuelve resultados.
      """)
    public Object caminoMasRentable(Long idOrigen, Long idDestino) {
        try {
            return ubicacionService.caminoMasRentable(idOrigen, idDestino)
                    .stream()
                    .map(u -> new CaminoDTO(
                            u.nombre(),
                            u.tipo().name()
                    ))
                    .toList();
        } catch (RuntimeException e) {
            return Map.of("error", e.getMessage());
        }
    }
}