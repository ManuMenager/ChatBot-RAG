# 🔮 El Oráculo de Epersgeist — Chatbot RAG con Tool Calling

Chatbot en español que responde preguntas sobre un universo ficticio (espíritus, médiums y ubicaciones) combinando **RAG sobre una base vectorial** con **tool calling sobre tres bases de datos distintas**. El modelo decide por su cuenta cuándo le alcanza con el conocimiento indexado y cuándo tiene que consultar datos reales, y puede **encadenar varias consultas** para resolver preguntas complejas.

> Proyecto grupal (5 integrantes) desarrollado en la Universidad Nacional de Quilmes para la materia *Estrategias de Persistencia*. Este README se centra en la parte de IA (Entrega 6); la base del backend viene de las entregas 1 a 5.

**Stack:** Java 21 · Spring Boot 3.3.12 · Spring AI 1.1.1 · Gemini (LLM remoto) · Ollama + `nomic-embed-text` (embeddings locales) · PostgreSQL + pgvector · Neo4j · MongoDB · React + Vite

---

## Ejemplo de uso

> **Usuario:** Oráculo, dime cuál es el médium que posee la mayor cantidad de demonios, y luego indícame el camino de ubicaciones más corto para llegar hasta él partiendo desde el "Cementerio Oscuro".

Qué hace el sistema por debajo, sin intervención del código:

1. El LLM llama a una tool que consulta **PostgreSQL** y obtiene el médium con más demonios y su ubicación.
2. Con ese resultado, llama a `buscarIdPorNombre` para resolver los IDs de origen y destino.
3. Llama a `caminoMasCorto` sobre **Neo4j** (grafo de ubicaciones).
4. Consolida todo en una única respuesta, con el tono del Oráculo.

Eso es **multi-DB reasoning**: el modelo planifica y encadena herramientas de bases distintas.

---

## Arquitectura del chatbot

```
                        GET /ai/preguntar?mensaje=...
  React (Vite) ───────────────────────────────────────►  ChatController
                                                              │
                                                         ChatService
                                  ┌───────────────────────────┴───────────────────────────┐
                                  ▼                                                       ▼
                    1) Recuperación (RAG)                                    2) Generación + Tools
          EmbeddingService.buscarSimilares(top 5, ≥ 0.5)            ChatClient (Gemini) con system prompt
                                  │                                  + contexto recuperado inyectado
                     Ollama (nomic-embed-text, local)                              │
                                  │                                   decide qué tools invocar (0..N veces)
                       PostgreSQL + pgvector                         ┌─────────────┼──────────────┐
                     (tabla epersgeist_conocimiento)                 ▼             ▼              ▼
                                                                PostgreSQL       Neo4j         MongoDB
                                                              (entidades)   (grafo/caminos)  (estadísticas)
```

### Flujo de una pregunta

1. **Recuperación semántica:** la pregunta se vectoriza con el modelo de embeddings local y se buscan los 5 fragmentos más similares en pgvector (similitud coseno, umbral 0.5).
2. **Inyección de contexto:** los fragmentos (con su metadata) se pasan al *system prompt* del LLM.
3. **Generación con tools:** Gemini recibe la pregunta, el contexto y el catálogo de tools. Si el contexto no alcanza o se necesitan datos exactos, invoca tools y puede encadenarlas.
4. **Respuesta en personaje:** el system prompt fuerza el tono místico y oscuro del Oráculo.

---

## Qué hay en el proyecto de IA

### RAG y base vectorial
- **pgvector sobre PostgreSQL** (reutiliza la base existente): índice **HNSW**, distancia **coseno**, 768 dimensiones, tabla `epersgeist_conocimiento`.
- **Embeddings 100 % locales** con Ollama (`nomic-embed-text`): los textos no salen de la máquina para indexarse.
- **Chunking semántico propio** ([`SemanticChunker`](src/main/java/ar/edu/unq/epersgeist/servicios/ia/SemanticChunker.java)): en lugar de cortar por cantidad de tokens, vectoriza cada oración y abre un nuevo fragmento cuando la similitud coseno entre oraciones consecutivas cae por debajo de un umbral (0.72). Cada chunk conserva un tema coherente.
- **Indexación de dos fuentes:**
  - Reglas de negocio y lore general ([`reglas_negocio.txt`](src/main/resources/datos/reglas_negocio.txt)), cargadas al iniciar por `RAGSeeder`.
  - Descripciones de espíritus, médiums y ubicaciones: se indexan **automáticamente al crear la entidad** y se eliminan del índice al borrarla, con metadata (`nombre_entidad`, etc.), manteniendo la base vectorial sincronizada con las bases de datos.
- **Búsqueda híbrida:** además de similitud semántica, hay búsqueda por **filtro exacto de metadata** (`buscarPorNombreEntidad`) cuando ya se conoce el nombre de la entidad, que es más confiable que depender solo de la similitud.
- Endpoint `POST /conocimiento/indexar` para agregar conocimiento en caliente.

### Tool calling (catálogo de herramientas)
Las tools son componentes Spring con métodos anotados con `@Tool` / `@ToolParam`, que delegan en los servicios del dominio. Cada descripción le explica al modelo **cuándo** invocarla.

| Clase | Base | Qué expone |
|---|---|---|
| `EspirituTools` | PostgreSQL | Listado y consulta de espíritus, demoníacos/angelicales con paginación y orden por nivel de conexión |
| `MediumTools` | PostgreSQL | Mediums, sus espíritus (angelicales/demoníacos), rankings por cantidad de ángeles o demonios (global o por ubicación) |
| `UbicacionTools` | PostgreSQL + Neo4j | Ubicaciones, conexiones, costos, **camino más corto**, **camino más rentable**, ubicaciones sobrecargadas |
| `EstadisticaTools` | MongoDB + PostgreSQL | Santuario más corrupto, ubicaciones frías y conflictivas, conteo de sucesos por tipo |
| `DescripcionTools` | pgvector | Descripción de una entidad por nombre exacto (filtro de metadata) |
| `BuscarIdPorNombreTool` | PostgreSQL | Resuelve el ID de un médium, espíritu o ubicación a partir de su nombre; es el "puente" que permite encadenar tools |

Los resultados se devuelven como DTOs livianos para no gastar contexto del modelo.

### Prompt engineering ([`ChatConfig`](src/main/java/ar/edu/unq/epersgeist/configuration/ChatConfig.java))
El system prompt define reglas para reducir alucinaciones:
- **Fuentes de verdad separadas:** datos duros (existencia, estadísticas, niveles, coordenadas) solo de las tools; descripciones cualitativas solo del contexto recuperado.
- **Verificar antes de afirmar:** ante una entidad con nombre propio, primero se confirma que existe.
- **Respuesta honesta ante falta de información**, en vez de inventar.
- **Formato:** números exactos, listas con una entidad por línea, foco en la entidad preguntada.
- **Personaje:** tono oscuro, místico y omnisciente; nunca menciona tools ni bases de datos.

### Frontend ([`oraculo-epersgeist/`](oraculo-epersgeist))
Interfaz en **React 19 + Vite** que consume `GET /ai/preguntar` y muestra la respuesta con efecto de escritura progresiva.

---

## Decisiones de diseño

- **Dos modelos con roles distintos:** embeddings locales (baratos, privados, sin latencia de red) y LLM remoto (Gemini) para razonar. Se puede intercambiar el chat por un modelo local de Ollama cambiando la configuración (ver `application.properties`).
- **Una sola base para datos relacionales y vectoriales:** pgvector evita sumar otro motor.
- **Tools sobre servicios, no sobre repositorios:** reutilizan las reglas de negocio ya testeadas en vez de duplicar queries.
- **Separación RAG vs tools:** lo cualitativo viene del RAG y lo cuantitativo de las bases, así el modelo no "adivina" números.

---

## Cómo correrlo

### Requisitos
- Java 21
- PostgreSQL con la extensión **pgvector**, Neo4j y MongoDB
- [Ollama](https://ollama.com) con el modelo de embeddings
- Una API key de Gemini
- Node 18+ (solo para el frontend)

### Backend
```bash
# 1. Modelo de embeddings local
ollama pull nomic-embed-text

# 2. Variables de entorno
export GEMINI_API_KEY=tu_api_key
# opcionales (valores por defecto en application.properties):
# NEO_URL, NEO_USER, NEO_PASSWORD

# 3. Levantar la aplicación
./gradlew bootRun
```
Las credenciales y URLs de PostgreSQL, Neo4j y MongoDB se configuran en [`application.properties`](src/main/resources/application.properties). Al iniciar se crea el esquema vectorial y se indexan las reglas de negocio.

### Frontend
```bash
cd oraculo-epersgeist
npm install
npm run dev
```

### Probar el chat
```bash
curl "http://localhost:8080/ai/preguntar?mensaje=¿Cuál es el santuario más corrupto?"
```

### Tests
```bash
./gradlew test
```
Incluye tests de `ChatService` (`SpringChatServiceTest`) y tests de los servicios del dominio sobre los que se apoyan las tools.

---

## Estructura relevante

```
src/main/java/ar/edu/unq/epersgeist/
├── configuration/     ChatConfig (ChatClient + system prompt), EmbeddingConfig (pgvector)
├── controller/        ChatController (/ai), EmbeddingController (/conocimiento), REST del dominio
├── servicios/ia/      ChatService, EmbeddingService, SemanticChunker
├── servicios/ia/tools/  Tools expuestas al LLM + DTOs
├── persistencia/dao/  sql/ (JPA), neo/ (grafo), mongo/ (documentos)
└── modelo/            Espiritu (Angel/Demonio), Medium, Ubicacion (Santuario/Cementerio)
oraculo-epersgeist/    Frontend React
enunciado/             Consignas de cada entrega
```

## Contexto del dominio (entregas previas)

El chatbot se apoya en un backend con persistencia poliglota construido a lo largo de la cursada:

| Entrega | Tema |
|---|---|
| 1 | JDBC |
| 2 | ORM con Hibernate |
| 3 | ORM con Spring Data JPA |
| 4 | Neo4j: grafo de ubicaciones y caminos |
| 5 | MongoDB: estadísticas y datos de sensores |
| 6 | **Spring AI, LLMs y base vectorial (este chatbot)** |

Consignas completas en [`enunciado/`](enunciado).

## Qué aprendí / qué demuestra este proyecto

- Diseñar un pipeline **RAG** completo: chunking, embeddings, indexación, recuperación y generación.
- Implementar **function calling** con Spring AI y lograr que el modelo encadene herramientas de varias bases.
- Reducir alucinaciones con diseño de prompts y separación de fuentes de verdad.
- Integrar **persistencia poliglota** (SQL, grafo, documentos y vectorial) detrás de una sola interfaz conversacional.
- Trabajo en equipo con Git Flow, tests y código mantenible.
