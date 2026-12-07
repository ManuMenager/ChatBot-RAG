package ar.edu.unq.epersgeist.servicios.ia.tools;

import ar.edu.unq.epersgeist.modelo.Medium;
import ar.edu.unq.epersgeist.servicios.MediumService;
import ar.edu.unq.epersgeist.servicios.ia.tools.DTOs.EspirituDTO;
import ar.edu.unq.epersgeist.servicios.ia.tools.DTOs.MediumDTO;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class MediumTools {

    private final MediumService mediumService;

    public MediumTools(MediumService mediumService) {
        this.mediumService = mediumService;
    }

    @Tool(description = """
            Consulta la base de datos y devuelve TODOS los mediums que existen en el mundo de Epersgeist.
            INVOCAR ante cualquier pregunta que involucre: qué mediums hay, existen, habitan, viven,
            moran o se encuentran en el mundo, independientemente de cómo esté redactada la pregunta.
            Devuelve nombre, mana actual, mana máximo y ubicación de cada medium.
            Si la lista está vacía, no existen mediums registrados.
          """)
    public List<MediumDTO> obtenerMediums() {
        return mediumService.recuperarTodos()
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
            Consulta a la base de datos por el Medium que tiene el ID buscado.
            INVOCAR ante cualquier consulta relacionada al estado particular de un Medium, independientemente de cómo esté redactada la pregunta.
            Devuelve nombre, mana, mana máximo y ubicación del medium.
            """)
    public MediumDTO recuperar(@ToolParam(description = "El ID del Medium buscado") Long mediumId) {
        Medium recuperado = mediumService.recuperar(mediumId);
        return new MediumDTO(recuperado.getNombre(), recuperado.getMana(), recuperado.getManaMax(), recuperado.getUbicacion().getNombre());
    }

    @Tool(description = """
            Consulta a la base de datos y devuelve todos los espíritus a los que un medium dado tiene conectados.
            INVOCAR ante cualquier pregunta que involucre: qué espíritus tiene conectados, a qué espíritus está ligado o qué espíritus invoco un medium.
            Devuelve nombre, tipo, nivel de conexión y ubicación de cada espíritu conectado al medium.
            Si la lista está vacía, el medium no tiene espíritus conectados.
            """)
    public List<EspirituDTO> espiritus(@ToolParam(description = "El ID del Medium buscado") Long mediumId) {
        return mediumService.espiritus(mediumId)
                .stream()
                .map(e -> new EspirituDTO(
                        e.getNombre(),
                        e.getTipo(),
                        e.getNivelDeConexion(),
                        e.getUbicacion().getNombre()
                ))
                .collect(Collectors.toList());
    }

    @Tool(description = """
            Consulta los espíritus de tipo Ángel conectados a un medium específico.
            INVOCAR para saber con qué ángeles cuenta un medium (generalmente el exorcista).
            Devuelve nombre, tipo, nivel de conexión y ubicación de cada espíritu angelical.
            """)
    public List<EspirituDTO> espiritusAngelicalesDe(@ToolParam(description = "El ID del medium exorcista") Long idMediumExorcista) {
        return mediumService.espiritusAngelicales(idMediumExorcista)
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
            Consulta los espíritus de tipo Demonio conectados a un medium específico.
            INVOCAR para saber qué demonios poseen o están conectados a un medium (generalmente el que va a ser exorcizado).
            Devuelve nombre, tipo, nivel de conexión y ubicación de cada espíritu demoníaco.
            """)
    public List<EspirituDTO> espiritusDemoniacosDe(@ToolParam(description = "El ID del medium a exorcizar") Long idMediumAExorcizar) {
        return mediumService.espiritusDemoniacos(idMediumAExorcizar)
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
            Verifica si existe en el mundo de Epersgeist un medium con el nombre exacto indicado.
            Devuelve true si el medium existe, o false en caso contrario.
            """)
    public boolean existeConNombre(@ToolParam(description = "El nombre exacto del medium a buscar") String nombreBuscado) {
        return mediumService.existeConNombre(nombreBuscado);
    }

    @Tool(description = """
            Busca un top o ranking de los mediums con mayor cantidad de demonios en una ubicación específica.
            INVOCAR cuando se pida los mediums más corruptos o con más demonios en un lugar.
            Devuelve nombre, mana actual, mana máximo y ubicación de cada medium.
            """)
    public List<MediumDTO> mediumsConMasDemoniosEn(
            @ToolParam(description = "El nombre de la ubicación") String nombreUbicacion,
            @ToolParam(description = "La cantidad máxima de mediums a devolver (ej. 5 para un top 5)") int limite) {

        return mediumService.mediumsConMasDemoniosEn(nombreUbicacion, org.springframework.data.domain.PageRequest.of(0, limite))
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
            Busca un top o ranking de los mediums con mayor cantidad de ángeles en una ubicación específica.
            INVOCAR cuando se pida los mediums más puros o con más ángeles en un lugar.
            Devuelve nombre, mana actual, mana máximo y ubicación de cada medium.
            """)
    public List<MediumDTO> mediumsConMasAngelesEn(
            @ToolParam(description = "El nombre de la ubicación") String nombreUbicacion,
            @ToolParam(description = "La cantidad máxima de mediums a devolver (ej. 5 para un top 5)") int limite) {

        return mediumService.mediumsConMasAngelesEn(nombreUbicacion, org.springframework.data.domain.PageRequest.of(0, limite))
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
            Verifica si hay al menos un medium presente en la ubicación indicada por ID.
            Devuelve true si hay algún medium allí, o false en caso contrario.
            """)
    public boolean existeMediumEnUbicacion(@ToolParam(description = "El ID de la ubicación a consultar") Long ubicacionId) {
        return mediumService.existeMediumEnUbicacion(ubicacionId);
    }

    @Tool(description = """
        Busca un top o ranking de los mediums con mayor cantidad de demonios en TODO el mundo de Epersgeist,
        sin filtrar por ubicación. INVOCAR cuando se pida el/los medium/s más corrupto/s o con más demonios
        sin especificar un lugar particular.
        Devuelve nombre, mana actual, mana máximo y ubicación de cada medium.
        """)
    public List<MediumDTO> mediumsConMasDemonios(
            @ToolParam(description = "La cantidad máxima de mediums a devolver (ej. 5 para un top 5, 1 para el máximo)") int limite) {
        return mediumService.mediumsConMasDemonios(PageRequest.of(0, limite))
                .stream()
                .map(m -> new MediumDTO(m.getNombre(), m.getMana(), m.getManaMax(), m.getUbicacion().getNombre()))
                .toList();
    }

    @Tool(description = """
        Busca un top o ranking de los mediums con mayor cantidad de demonios en TODO el mundo de Epersgeist,
        sin filtrar por ubicación. INVOCAR cuando se pida el/los medium/s con más angeles
        sin especificar un lugar particular.
        Devuelve nombre, mana actual, mana máximo y ubicación de cada medium.
        """)
    public List<MediumDTO> mediumsConMasAngeles(
            @ToolParam(description = "La cantidad máxima de mediums a devolver (ej. 5 para un top 5, 1 para el máximo)") int limite) {
        return mediumService.mediumsConMasAngeles(PageRequest.of(0, limite))
                .stream()
                .map(m -> new MediumDTO(m.getNombre(), m.getMana(), m.getManaMax(), m.getUbicacion().getNombre()))
                .toList();
    }
}
