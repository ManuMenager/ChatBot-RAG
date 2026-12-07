package ar.edu.unq.epersgeist.servicios.ia.tools;

import ar.edu.unq.epersgeist.servicios.ia.EmbeddingService;
import org.springframework.ai.document.Document;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;


import java.util.List;

@Component
public class DescripcionTools {

    private final EmbeddingService embeddingService;

    public DescripcionTools(EmbeddingService embeddingService) {
        this.embeddingService = embeddingService;
    }

    @Tool(description = """
        Busca la descripción narrativa y cualitativa de una entidad (espíritu, medium o ubicación) \
        a partir de su nombre exacto. USAR SIEMPRE que el viajero pregunte qué sabés/conocés sobre una entidad, \
        pida su descripción, historia, naturaleza, características o cualquier información cualitativa sobre ella \
        (ej: "qué sabés de X", "contame sobre X", "descripción de X", "quién es X"). \
        Esta tool es la ÚNICA fuente válida de descripciones: no inventes ni completes con conocimiento propio. \
        Requiere el nombre exacto de la entidad; si no lo tenés confirmado, invocá primero 'buscarIdPorNombre'. \
        NO uses esta tool para preguntas generales o temáticas sobre categorías, roles, pecados o tipos \
        (ej: "qué roles tienen los ángeles", "qué pecados existen") donde no se menciona una entidad puntual por nombre; \
        esos casos se resuelven con el conocimiento general ya disponible en el contexto.""")
    public String buscarDescripcionPorNombre(String nombreEntidad) {
        List<Document> docs = embeddingService.buscarPorNombreEntidad(nombreEntidad);
        if (docs.isEmpty()) {
            return "No hay descripción registrada para esa entidad.";
        }
        return docs.get(0).getText();
    }
}
