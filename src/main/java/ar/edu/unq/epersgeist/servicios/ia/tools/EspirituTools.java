package ar.edu.unq.epersgeist.servicios.ia.tools;

import ar.edu.unq.epersgeist.modelo.Espiritu;
import ar.edu.unq.epersgeist.servicios.EspirituService;
import ar.edu.unq.epersgeist.servicios.ia.tools.DTOs.EspirituDTO;
import ar.edu.unq.epersgeist.servicios.impl.Direccion;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class EspirituTools {
    private final EspirituService espirituService;

    public EspirituTools(EspirituService espirituService) {
        this.espirituService = espirituService;
    }

    @Tool(description = """
            Consulta la base de datos y devuelve TODOS los espíritus que existen en el mundo de Epersgeist.
            INVOCAR ante cualquier pregunta que involucre: qué espíritus hay, existen, habitan, viven,
            moran o se encuentran en el mundo, independientemente de cómo esté redactada la pregunta.
            Devuelve nombre, tipo, nivel de conexión y ubicación de cada espíritu.
            Si la lista está vacía, no existen espíritus registrados.
          """)
    public List<EspirituDTO> obtenerEspiritus() {
        return espirituService.recuperarTodos()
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
            Consulta a la base de datos por el Espíritu que tiene el ID buscado.
            INVOCAR ante cualquier consulta relacionada al estado particular de un Espíritu, independientemente de cómo esté redactada la pregunta.
            Devuelve nombre, tipo, nivel de conexión y ubicación de cada espíritu.
            """)
    public EspirituDTO obtenerEspiritu(@ToolParam(description = "El ID del Espíritu buscado") Long espirituId) {
        Espiritu recuperado = espirituService.recuperar(espirituId);
        return new EspirituDTO(recuperado.getNombre(), recuperado.getTipo(), recuperado.getNivelDeConexion(), recuperado.getUbicacion().getNombre());
    }

    @Tool(description = """
        Consulta a la base de datos por los Espíritus de tipo Demonio, de forma paginada.
        Devuelve nombre, tipo, nivel de conexión y ubicación de cada espíritu.
        Si la lista está vacía, no existen Espíritus de tipo Demonio registrados para los parámetros dados.
        """)
    public List<EspirituDTO> espiritusDemoniacos(
            @ToolParam(description = "Número de página a consultar, empezando en 1. Si el usuario no especifica página, usar 1.", required = false)
            Integer page,

            @ToolParam(description = "Dirección de ordenamiento por nivel de conexión: ASCENDENTE o DESCENDENTE. Si el usuario no lo aclara, usar ASCENDENTE.", required = false)
            Direccion dir,

            @ToolParam(description = "Cantidad de espíritus a devolver por página. Si el usuario no especifica cantidad, usar 5.", required = false)
            Integer cant) {

        int paginaEfectiva = page != null ? page : 1;
        Direccion direccionEfectiva = dir != null ? dir : Direccion.ASCENDENTE;
        int cantidadEfectiva = cant != null ? cant : 5;

        return espirituService.espiritusDemoniacos(direccionEfectiva, paginaEfectiva, cantidadEfectiva).stream()
                .map(espiritu -> new EspirituDTO(espiritu.getNombre(),
                        espiritu.getTipo(),
                        espiritu.getNivelDeConexion(),
                        espiritu.getUbicacion().getNombre()))
                .toList();
    }

    @Tool(description = """
        Consulta a la base de datos por los Espíritus de tipo Angel, de forma paginada.
        Devuelve nombre, tipo, nivel de conexión y ubicación de cada espíritu.
        Si la lista está vacía, no existen Espíritus de tipo Angel registrados para los parámetros dados.
        """)
    public List<EspirituDTO> espiritusAngelicales(
            @ToolParam(description = "Número de página a consultar, empezando en 1. Si el usuario no especifica página, usar 1.", required = false)
            Integer page,

            @ToolParam(description = "Dirección de ordenamiento por nivel de conexión: ASCENDENTE o DESCENDENTE. Si el usuario no lo aclara, usar ASCENDENTE.", required = false)
            Direccion dir,

            @ToolParam(description = "Cantidad de espíritus a devolver por página. Si el usuario no especifica cantidad, usar 5.", required = false)
            Integer cant) {

        int paginaEfectiva = page != null ? page : 1;
        Direccion direccionEfectiva = dir != null ? dir : Direccion.ASCENDENTE;
        int cantidadEfectiva = cant != null ? cant : 5;

        return espirituService.espiritusAngelicales(direccionEfectiva, paginaEfectiva, cantidadEfectiva).stream()
                .map(espiritu -> new EspirituDTO(espiritu.getNombre(),
                        espiritu.getTipo(),
                        espiritu.getNivelDeConexion(),
                        espiritu.getUbicacion().getNombre()))
                .toList();
    }

}