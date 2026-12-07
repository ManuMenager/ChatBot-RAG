package ar.edu.unq.epersgeist.servicios.ia;

import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class SemanticChunker {

    private final EmbeddingModel embeddingModel;

    public SemanticChunker(EmbeddingModel embeddingModel) {
        this.embeddingModel = embeddingModel;
    }

    /**
     * Fragmenta un texto largo basándose en cambios de significado semántico.
     * @param textoCompleto El texto extraído del archivo.
     * @param umbralSimilitud Valor entre 0.0 y 1.0 (se recomienda 0.70 a 0.75 para empezar).
     */
    public List<Document> fragmentarSemanticamente(String textoCompleto, double umbralSimilitud) {
        System.out.println("[SEMANTIC-CHUNKER] Analizando texto completo...");

        // Separamos el texto en oraciones usando puntos seguidos de espacios
        String[] oraciones = textoCompleto.split("(?<=\\.)\\s+");
        if (oraciones.length == 0) return List.of();

        System.out.println("[SEMANTIC-CHUNKER] Se detectaron " + oraciones.length + " oraciones. Generando vectores...");

        // Generamos los embeddings de cada oración usando tu Ollama local
        List<float[]> embeddings = new ArrayList<>();
        for (String oracion : oraciones) {
            embeddings.add(embeddingModel.embed(oracion));
        }

        List<Document> chunksFinales = new ArrayList<>();
        StringBuilder chunkActual = new StringBuilder(oraciones[0]);

        // Comparamos el significado de oraciones consecutivas
        for (int i = 0; i < oraciones.length - 1; i++) {
            float[] vectorA = embeddings.get(i);
            float[] vectorB = embeddings.get(i + 1);

            double similitud = calcularSimilitudCoseno(vectorA, vectorB);

            // Si la similitud geométrica es menor al umbral, asumimos cambio de tema
            if (similitud < umbralSimilitud) {
                chunksFinales.add(new Document(chunkActual.toString().trim(), Map.of("estrategia", "semantica-ollama")));
                chunkActual = new StringBuilder(); // Iniciamos un nuevo bloque temático
            } else {
                chunkActual.append(" "); // Mantenemos la hilación en el mismo bloque
            }

            chunkActual.append(oraciones[i + 1]);
        }

        // Añadimos el último bloque remanente
        if (!chunkActual.isEmpty()) {
            chunksFinales.add(new Document(chunkActual.toString().trim(), Map.of("estrategia", "semantica-ollama")));
        }

        System.out.println("[SEMANTIC-CHUNKER] Fragmentación completada. Total de chunks generados: " + chunksFinales.size());
        return chunksFinales;
    }

    // Fórmula matemática de similitud del coseno para comparar la dirección de los vectores
    private double calcularSimilitudCoseno(float[] vectorA, float[] vectorB) {
        double dotProduct = 0.0;
        double normA = 0.0;
        double normB = 0.0;
        for (int i = 0; i < vectorA.length; i++) {
            dotProduct += vectorA[i] * vectorB[i];
            normA += Math.pow(vectorA[i], 2);
            normB += Math.pow(vectorB[i], 2);
        }
        return dotProduct / (Math.sqrt(normA) * Math.sqrt(normB));
    }
}