package ar.edu.unq.epersgeist.servicios.ia;

import ar.edu.unq.epersgeist.servicios.ia.tools.*;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ChatService {

    private final ChatClient chatClient;
    private final EspirituTools espirituTools;
    private final MediumTools mediumTools;
    private final EmbeddingService embeddingService;
    private final UbicacionTools ubicacionTools;
    private final BuscarIdPorNombreTool nameToIdTool;
    private final EstadisticaTools estadisticaTools;
    private final DescripcionTools descripcionTools;

    public ChatService(ChatClient chatClient, EspirituTools espirituTools, MediumTools mediumTools, UbicacionTools ubicacionTools, EmbeddingService embeddingService,  BuscarIdPorNombreTool nameToIdTool, EstadisticaTools estadisticaTools, DescripcionTools descripcionTools) {
        this.chatClient = chatClient;
        this.espirituTools = espirituTools;
        this.mediumTools = mediumTools;
        this.ubicacionTools = ubicacionTools;
        this.embeddingService = embeddingService;
        this.nameToIdTool = nameToIdTool;
        this.estadisticaTools = estadisticaTools;
        this.descripcionTools = descripcionTools;
    }

    public String preguntar(String mensaje) {
        String contexto = buscarContexto(mensaje);

        return chatClient.prompt()
                .tools(espirituTools, mediumTools, ubicacionTools, nameToIdTool, estadisticaTools, descripcionTools)
                .system(s -> s.param("contexto", contexto))
                .user(mensaje)
                .call()
                .content();
    }

    private String buscarContexto(String mensaje) {
        List<Document> documentos = embeddingService.buscarSimilares(mensaje, 5, 0.5);

        if (documentos.isEmpty()) return "No hay conocimiento adicional disponible.";

        return documentos.stream()
                .map(doc -> {
                    StringBuilder contextoBuilder = new StringBuilder();

                    if (doc.getMetadata() != null && !doc.getMetadata().isEmpty()) {
                        contextoBuilder.append("Atributos: ");
                        doc.getMetadata().forEach((clave, valor) ->
                                contextoBuilder.append("[").append(clave).append(": ").append(valor).append("] ")
                        );
                        contextoBuilder.append("\n");
                    }

                    contextoBuilder.append("Contenido: ").append(doc.getText());

                    return contextoBuilder.toString();
                })
                .collect(Collectors.joining("\n---\n"));
    }
}