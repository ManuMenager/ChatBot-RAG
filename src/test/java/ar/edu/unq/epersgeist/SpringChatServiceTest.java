package ar.edu.unq.epersgeist;

import ar.edu.unq.epersgeist.servicios.ia.ChatService;
import ar.edu.unq.epersgeist.servicios.ia.EmbeddingService;
import ar.edu.unq.epersgeist.servicios.ia.tools.EspirituTools;
import ar.edu.unq.epersgeist.servicios.ia.tools.MediumTools;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SpringChatServiceTest {

    @Mock(answer = Answers.RETURNS_DEEP_STUBS)
    private ChatClient chatClient;

    @Mock
    private EspirituTools espirituTools;

    @Mock
    private MediumTools mediumTools;

    @Mock
    private EmbeddingService embeddingService;

    @InjectMocks
    private ChatService chatService;

    @Test
    void preguntar_conContextoDeEspirituEncontrado_inyectaMetadataYDevuelveRespuesta() {
        String mensajeUsuario = "¿Qué sabes del Haheuiah?";
        Map<String, Object> metadataFalsa = Map.of(
                "categoria", "descripcion",
                "nombre_entidad", "Haheuiah"
        );
        Document docFalso = new Document("Serafina. Susurra melodías celestiales...", metadataFalsa);

        when(embeddingService.buscarSimilares(mensajeUsuario, 5, 0.5))
                .thenReturn(List.of(docFalso));

        when(chatClient.prompt()
                .tools(any(), any(), any(), any(), any(), any())
                .system(any(Consumer.class))
                .user(mensajeUsuario)
                .call()
                .content()
        ).thenReturn("Respuesta mística simulada del Oráculo.");

        String respuesta = chatService.preguntar(mensajeUsuario);
        assertEquals("Respuesta mística simulada del Oráculo.", respuesta);
        verify(embeddingService).buscarSimilares(mensajeUsuario, 5, 0.5);
    }

    @Test
    void preguntar_conContextoDeMediumEncontrado_inyectaMetadataYDevuelveRespuesta() {
        String mensajeUsuario = "¿Qué sabes de Uri?";
        Map<String, Object> metadataFalsa = Map.of(
                "categoria", "descripcion",
                "nombre_entidad", "Uri"
        );
        Document docFalso = new Document("Vidente. Posee una sensibilidad innata para percibir presencias del más allá.", metadataFalsa);

        when(embeddingService.buscarSimilares(mensajeUsuario, 5, 0.5))
                .thenReturn(List.of(docFalso));

        when(chatClient.prompt()
                .tools(any(), any(), any(), any(), any(), any())
                .system(any(Consumer.class))
                .user(mensajeUsuario)
                .call()
                .content()
        ).thenReturn("Respuesta mística simulada del Oráculo.");

        String respuesta = chatService.preguntar(mensajeUsuario);
        assertEquals("Respuesta mística simulada del Oráculo.", respuesta);
        verify(embeddingService).buscarSimilares(mensajeUsuario, 5, 0.5);
    }

    @Test
    void preguntar_sinContextoEncontrado_noFallaYDevuelveRespuesta() {
        String mensajeUsuario = "Hablame de las milanesas";

        when(embeddingService.buscarSimilares(mensajeUsuario, 5, 0.5))
                .thenReturn(List.of());

        when(chatClient.prompt()
                .tools(any(), any(), any(), any(), any(), any())
                .system(any(Consumer.class))
                .user(mensajeUsuario)
                .call()
                .content()
        ).thenReturn("Las sombras no revelan nada sobre eso viajero.");

        String respuesta = chatService.preguntar(mensajeUsuario);

        assertEquals("Las sombras no revelan nada sobre eso viajero.", respuesta);
        verify(embeddingService).buscarSimilares(mensajeUsuario, 5, 0.5);
    }
}