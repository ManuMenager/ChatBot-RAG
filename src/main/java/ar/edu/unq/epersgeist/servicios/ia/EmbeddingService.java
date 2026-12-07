package ar.edu.unq.epersgeist.servicios.ia;

import org.springframework.ai.document.Document;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class EmbeddingService {

    private final VectorStore vectorStore;
    private final SemanticChunker semanticChunker;

    public EmbeddingService(VectorStore vectorStore, SemanticChunker semanticChunker) {
        this.vectorStore = vectorStore;
        this.semanticChunker = semanticChunker;
    }

    /**
     * Recibe texto plano, genera su embedding via modelo de embedding y lo persiste en pgvector.
     * @param id        Id del documento a indexar
     * @param texto     Contenido a indexar.
     * @param metadata  Info extra (ej: {"tipo": "espiritu", "id": "42"}).
     */
    public void indexar(String id, String texto, Map<String, Object> metadata) {
        Document doc = new Document(id, texto, metadata != null ? metadata : Map.of());
        vectorStore.add(List.of(doc));
    }

    /**
     * Recibe texto plano, genera su embedding via modelo de embedding y lo persiste en pgvector.
     * @param texto     Contenido a indexar.
     * @param metadata  Info extra (ej: {"tipo": "espiritu", "id": "42"}).
     */
    public void indexar(String texto, Map<String, Object> metadata) {
        Document doc = new Document(texto, metadata != null ? metadata : Map.of());
        vectorStore.add(List.of(doc));
    }

    /**
     * Elimina el vector correspondiente al id pasado por parámetro
     * @param idDelEmbedding ID del vector a eliminar*/
    public void desindexar(Long idDelEmbedding) {
        String idUUID = this.generarVectorId(idDelEmbedding);
        this.vectorStore.delete(List.of(idUUID));
    }

    /**
     * Busca los documentos más similares semánticamente a la consulta.
     * @param consulta      Texto de búsqueda.
     * @param topK          Cantidad de resultados a devolver.
     * @param minSimilitud  Umbral mínimo de similitud (0.0 a 1.0).
     */
    public List<Document> buscarSimilares(String consulta, int topK, double minSimilitud) {
        return vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query(consulta)
                        .topK(topK)
                        .similarityThreshold(minSimilitud)
                        .build()
        );
    }

    /**
     * Busca documentos de conocimiento filtrando por nombre exacto de entidad en la metadata.
     * No depende de similitud semántica: es un filtro exacto, más confiable cuando ya se conoce el nombre.
     * @param nombreEntidad Nombre exacto tal como está guardado en la metadata "nombre_entidad".
     */
    public List<Document> buscarPorNombreEntidad(String nombreEntidad) {
        FilterExpressionBuilder b = new FilterExpressionBuilder();
        return vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query(nombreEntidad)
                        .topK(5)
                        .filterExpression(b.eq("nombre_entidad", nombreEntidad).build())
                        .build()
        );
    }

    /**
     * Recibe un id de una entidad la cual queremos indexar su descripción y devuelve el id en formato UUID string
     * @param entidadId El ID de la entidad a indexar su descripcion*/
    public String generarVectorId(Long entidadId) {
        return UUID.nameUUIDFromBytes(entidadId.toString().getBytes()).toString();
    }

    /**
     * Recibe un recurso, lo lee y lo fragmenta (chunking) para finalmente cada fragmento ser vectorizado y guardado en la base de datos vectorial.
     * @param recurso   recurso a indexar.
     * @param metadatos información extra del recurso a indexar.
     * */
    public void indexarRecursoSemantico(Resource recurso, Map<String, Object> metadatos) {
        try {
            TextReader reader = new TextReader(recurso);
            String textoCompleto = reader.get().getFirst().getText();

            List<Document> chunksSemanticos = semanticChunker.fragmentarSemanticamente(textoCompleto, 0.72);

            if (metadatos != null) {
                chunksSemanticos.forEach(chunk -> {
                    chunk.getMetadata().clear(); // Para borrar los metadatos agregados por TextReader al obtener el texto...
                    chunk.getMetadata().putAll(metadatos);
                });
            }

            System.out.println("[SERVICE] Guardando " + chunksSemanticos.size() + " bloques semánticos en pgvector...");
            vectorStore.add(chunksSemanticos);

        } catch (Exception e) {
            System.err.println("[SERVICE] ERROR crítico durante la indexación semántica:");
            e.printStackTrace();
        }
    }
    //    public void indexarRecurso(Resource recurso, Map<String, Object> metadatos) {
//        TextReader reader = new TextReader(recurso);
//
//        TokenTextSplitter splitter = new TokenTextSplitter();
//        List<Document> chunks = splitter.apply(reader.get());
//
//        if (metadatos != null) {
//            chunks.forEach(chunk -> {
//                chunk.getMetadata().clear(); // Primero le quito los metadatos que agrega el TextReader al hacer .get()...
//                chunk.getMetadata().putAll(metadatos);
//            });
//        }
//
//        vectorStore.add(chunks);
//    }
}
