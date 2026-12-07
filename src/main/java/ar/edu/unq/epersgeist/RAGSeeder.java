package ar.edu.unq.epersgeist.config;

import ar.edu.unq.epersgeist.servicios.ia.EmbeddingService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class RAGSeeder implements CommandLineRunner {

    private final EmbeddingService embeddingService;

    @Value("classpath:datos/reglas_negocio.txt")
    private Resource archivoTexto;

    @Override
    public void run(String... args) throws Exception {
        System.out.println("====================================================");
        System.out.println("[RAG-Seeder] Iniciando proceso de carga e indexación...");
        System.out.println("====================================================");

        if (!archivoTexto.exists()) {
            System.err.println("[RAG-Seeder] ERROR: El archivo 'datos/conocimiento.txt' no existe en resources.");
            return;
        }

        try {
            Map<String, Object> metadatos = new HashMap<>();
            metadatos.put("categoria", "regla_negocio");

            System.out.println("[RAG-Seeder] Leyendo recurso, fragmentando y enviando a pgvector...");

            embeddingService.indexarRecursoSemantico(archivoTexto, metadatos);

            System.out.println("[RAG-Seeder] ¡ÉXITO! El archivo fue vectorizado correctamente.");
            System.out.println("====================================================");

        } catch (Exception e) {
            System.err.println("[RAG-Seeder] ERROR CRÍTICO durante la inicialización de datos:");
            e.printStackTrace();
            System.err.println("====================================================");
        }
    }
}