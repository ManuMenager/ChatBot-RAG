package ar.edu.unq.epersgeist.servicios.ia.tools;

import ar.edu.unq.epersgeist.modelo.Medium;
import ar.edu.unq.epersgeist.modelo.ReporteSantuarioMasCorrupto;
import ar.edu.unq.epersgeist.servicios.EstadisticaService;
import ar.edu.unq.epersgeist.servicios.ia.tools.DTOs.MediumNombreDTO;
import ar.edu.unq.epersgeist.servicios.ia.tools.DTOs.ReporteSantuarioCorruptoDTO;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class EstadisticaTools {

    private final EstadisticaService estadisticaService;

    public EstadisticaTools(EstadisticaService estadisticaService) {
        this.estadisticaService = estadisticaService;
    }

    @Tool(description = """
            Consulta cuál es el Santuario más corrupto del mundo de Epersgeist.
            INVOCAR ante cualquier pregunta sobre corrupción, el santuario más corrupto,
            qué santuario tiene más demonios o cuál es el más peligroso, independientemente
            de cómo esté redactada la pregunta.
            Devuelve el nombre del santuario, el Medium con más demonios en ese santuario
            (puede ser nulo si no hay ninguno), la cantidad de demonios totales y la cantidad
            de demonios libres (sin Medium asignado) en dicho santuario.
            Si no hay santuarios registrados, lanza un error indicándolo.
            """)
    public Object santuarioMasCorrupto() {
        try {
            ReporteSantuarioMasCorrupto reporte = estadisticaService.santuarioCorrupto();
            Medium medium = reporte.getMediumConMasDemonios();

            return new ReporteSantuarioCorruptoDTO(
                    reporte.getNombreSantuario(),
                    medium != null ? new MediumNombreDTO(medium.getNombre()) : null,
                    reporte.getTotalDemonios(),
                    reporte.getTotalDemoniosLibres()
            );
        } catch (RuntimeException e) {
            return Map.of("error", e.getMessage());
        }
    }

    @Tool(description = """
            Consulta la base de datos por las Ubicaciones consideradas "frías" en el mundo de Epersgeist.
            INVOCAR ante cualquier pregunta sobre ubicaciones frías, con baja actividad o poco nivel
            de conexión, independientemente de cómo esté redactada la pregunta.
            Devuelve una lista con los nombres de dichas ubicaciones.
            Si la lista está vacía, no existen ubicaciones frías registradas.
            """)
    public List<String> ubicacionesFrias() {
        return estadisticaService.ubicacionesFrias();
    }

    @Tool(description = """
            Consulta la base de datos por las Ubicaciones consideradas "conflictivas" en el mundo de Epersgeist.
            INVOCAR ante cualquier pregunta sobre ubicaciones conflictivas, con problemas, disputas
            o eventos negativos, independientemente de cómo esté redactada la pregunta.
            Devuelve una lista con los nombres de dichas ubicaciones.
            Si la lista está vacía, no existen ubicaciones conflictivas registradas.
            """)
    public List<String> ubicacionesConflictivas() {
        return estadisticaService.ubicacionesConflictivas();
    }

    @Tool(description = """
            Consulta la cantidad de sucesos ocurridos en el mundo de Epersgeist, agrupados por tipo.
            INVOCAR ante cualquier pregunta sobre estadísticas de sucesos, cuántos exorcismos,
            invocaciones demoníacas o sucesos desconocidos hubo, independientemente de cómo esté
            redactada la pregunta.
            Devuelve un mapa donde la clave es el tipo de suceso ("exorcismos", "invocaciones demoniacas"
            o "sucesos desconocidos") y el valor es la cantidad de veces que ocurrió.
            """)
    public Map<String, Integer> sucesos() {
        return estadisticaService.sucesos();
    }
}