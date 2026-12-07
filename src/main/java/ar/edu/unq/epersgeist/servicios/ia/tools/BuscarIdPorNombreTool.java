package ar.edu.unq.epersgeist.servicios.ia.tools;

import ar.edu.unq.epersgeist.servicios.EspirituService;
import ar.edu.unq.epersgeist.servicios.MediumService;
import ar.edu.unq.epersgeist.servicios.UbicacionService;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
public class BuscarIdPorNombreTool {

    private final MediumService mediumService;
    private final EspirituService espirituService;
    private final UbicacionService ubicacionService;

    public BuscarIdPorNombreTool(MediumService mediumService, EspirituService espirituService, UbicacionService ubicacionService) {
        this.mediumService = mediumService;
        this.espirituService = espirituService;
        this.ubicacionService = ubicacionService;
    }

    @Tool(description = """
            DEBES INVOCAR ESTA TOOL SIEMPRE QUE EL USUARIO MENCIONE EL NOMBRE DE UN MEDIUM, ESPÍRITU O UBICACIÓN.
            Su propósito es traducir el nombre de la entidad a su identificador interno (ID).
            Sin este ID, no puedes obtener detalles específicos de la base de datos relacional.
            Tipos válidos: 'medium', 'espiritu', 'ubicacion'.
            """)
    public String buscarIdPorNombre(
            @ToolParam(description = "Tipo de entidad: 'medium', 'espiritu' o 'ubicacion'") String tipo,
            @ToolParam(description = "Nombre exacto de la entidad a buscar") String nombre
    ) {
        return switch (tipo.toLowerCase().trim()) {
            case "medium" -> mediumService.recuperarPorNombre(nombre)
                    .map(m -> "ID del Medium '" + nombre + "': " + m.getId())
                    .orElse("No se encontró ningún Medium con nombre '" + nombre + "'.");

            case "espiritu" -> espirituService.recuperarPorNombre(nombre)
                    .map(e -> "ID del Espiritu '" + nombre + "': " + e.getId())
                    .orElse("No se encontró ningún Espiritu con nombre '" + nombre + "'.");

            case "ubicacion" -> ubicacionService.recuperarPorNombre(nombre)
                    .map(u -> "ID de la Ubicacion '" + nombre + "': " + u.getId())
                    .orElse("No se encontró ninguna Ubicacion con nombre '" + nombre + "'.");

            default -> "Tipo de entidad no reconocido: '" + tipo + "'. Usar 'medium', 'espiritu' o 'ubicacion'.";
        };
    }
}
