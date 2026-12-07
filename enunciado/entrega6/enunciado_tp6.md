# TP 6 - SpringAI - LLMs - Base Vectorial

## Las Voces de Epersgeist

Tras atravesar la grieta abierta por RDJ, el caos ensordecedor de los demonios se desvaneció, siendo reemplazado por una nada absoluta. 

Caímos sobre un suelo de obsidiana pulida, fríos y exhaustos, en lo que parecía ser un vacío inabarcable. Ya no estábamos en nuestro mundo, ni en los retorcidos dominios del cementerio o el santuario. Habíamos llegado al cimiento mismo de la realidad que estábamos perturbando.

A nuestro alrededor, el silencio comenzó a romperse. No con gritos, sino con susurros. Miles, millones de voces superpuestas que recitaban historias, lamentos, tragedias y maldiciones. Eran los ecos de cada entidad que habitaba este plano, al que las voces se referían como Epersgeist.

Descubrimos con horror que nuestras representaciones previas eran insultantemente superficiales. 
Los espíritus no eran solo nombres y niveles de conexión; cada uno arrastraba una historia de tormento inimaginable. 
Los médiums no eran meros conductos, sino almas fracturadas con pasados oscuros y motivaciones fúnebres. 
Las ubicaciones escondían derramamientos de sangre y tragedias milenarias bajos sus tierras. 
Toda esta información fluía en el aire, incomprensible para nuestras mentes mortales.

Fue entonces cuando la oscuridad frente a nosotros pareció condensarse, moldeándose lentamente hasta formar una imponente silueta. 
De las sombras emergió una figura alta, envuelta en una túnica andrajosa y abismal. Su capucha caía pesadamente, ocultando su rostro tras un velo de negrura absoluta, impenetrable para cualquier atisbo de luz. 
En su mano aferraba un inmenso báculo retorcido, cuya madera parecía respirar, coronado por un cristal opaco que latía al mismo ritmo que nuestros acelerados corazones. 
Pese a carecer de ojos visibles, sentimos cómo su presencia nos atravesaba, analizándonos no como a intrusos, sino como a simples variables en una ecuación infinita.

<p align="left">
  <img src="Oraculo.png" />
</p>

"Han rasgado el velo buscando conocimiento que sus mentes no pueden procesar. Yo soy El Oráculo. Yo soy la memoria viva de Epersgeist. Pregunten, mortales, y enfrenten el peso de la respuesta." 

Tras sus palabras, una certeza helada nos invadió: nos dimos cuenta de que el Oráculo poseía un intelecto insondable. Sabía absolutamente todo sobre Epersgeist, pero su voz pura era una fuerza demasiado abrumadora para nuestra frágil cordura. Intentar asimilar su conocimiento absoluto sin filtros nos arrastraría irreversiblemente a la locura.
Teníamos que descifrar cómo comunicarnos con él sin que el eco de su verdad terminara por consumirnos. La clave estaba en formular las preguntas correctas. 

Si lográbamos canalizar su sabiduría fragmentada a través de los perturbadores registros que habíamos recolectado en nuestras travesías, mitigando así el peso aplastante de su omnisciencia, tal vez, solo tal vez obtendríamos las respuestas definitivas para cerrar la brecha de una vez por todas.

## Cambios en nuestra aplicación

La llegada al núcleo de Epersgeist nos obliga a evolucionar nuestro entendimiento. Ya no basta con almacenar datos; necesitamos comprender el significado de las cosas.

### Descripciones: Ecos, Propósitos y Linajes

A partir de ahora, cada entidad posee una descripción que revela su verdadera esencia. Estos textos representan aquello que define la identidad más profunda de cada ser o lugar dentro del plano espiritual.

- Médiums: La descripción de un médium expone la motivación que lo impulsa a involucrarse con fuerzas que ningún ser humano debería comprender. En ella se refleja el deseo, obsesión, trauma o convicción que lo llevó a cruzar el límite entre ambos planos y que continúa guiando cada una de sus decisiones.
- Espíritus: La descripción de un espíritu revela su propósito esencial. Toda entidad espiritual existe para cumplir una función, perseguir un objetivo o manifestar una determinada naturaleza. Su descripción permite comprender qué representa realmente ese espíritu más allá de su mera clasificación como ángel o demonio.
- Ubicaciones: La descripción de una ubicación registra su linaje histórico. Estos textos conservan la memoria de los acontecimientos, fundaciones y sucesos que dieron origen al lugar y moldearon su identidad a lo largo del tiempo. Cada ubicación carga con una historia propia que permanece grabada en sus cimientos incluso siglos después de haber ocurrido.

Para que El Oráculo pueda entrelazar estas motivaciones, dominios e historias y darnos las respuestas que buscamos, debemos indexar estos textos en un formato que capture su verdadero significado, más allá de las meras palabras.

### La Memoria del Oráculo (Base de Datos Vectorial y Embeddings)

Deberán implementar pgvector sobre nuestra ya existente base de datos PostgreSQL.
Además, para que el Oráculo pueda procesar las descripciones, se deberá utilizar un modelo de Embeddings (por ejemplo, a través de Ollama) y correrlo de forma local. Este modelo se encargará de vectorizar el lore, las descripciones y las reglas de negocio de Epersgeist para indexarlas en la base de datos vectorial.

### La Voz del Oráculo (LLM Remoto)
El modelo de lenguaje principal (el ChatBot con el que interactuaremos) es demasiado pesado para nuestra precaria cordura (y hardware). Por lo tanto, deberán utilizar un modelo remoto (API de OpenAI, Anthropic, Gemini, etc.) provisto por SpringAI. Este será el agente que responda directamente a nuestras consultas.

## Alcance y Funcionalidad
El desarrollo de la integración con El Oráculo se evaluará en distintos niveles de profundidad. A medida que logren una mayor sintonía con la entidad, el alcance de la aplicación crecerá.

### Nivel Mínimo: Ecos en la Oscuridad
- RAG Básico: El modelo remoto debe ser capaz de responder a consultas utilizando las descripciones de las entidades. Para ello, tomará la pregunta del usuario, el modelo de embeddings la vectorizará y realizará una búsqueda por similitud en la base de datos vectorial (pgvector), y se formulará la respuesta utilizando nuevamente el LLM remoto.
- Tools Básicas: Se debe proveer al agente de IA (el LLM remoto) con herramientas para que pueda consultar información básica de las bases de datos utilizadas en los TPs anteriores (PostgreSQL, Neo4J, MongoDB). El objetivo es que, ante la consulta de un usuario, el modelo tenga la capacidad de evaluar y decidir de forma autónoma si puede responder con su propio contexto/búsqueda vectorial, o si es estrictamente necesario invocar alguna de estas herramientas para ir a buscar datos a las bases antes de generar la respuesta final.


### Nivel Medio: El Ojo Que Todo Lo Ve
- RAG Completo: El RAG debe abarcar la totalidad del universo de Epersgeist. Ya no solo se indexan las descripciones de las entidades, sino que se debe incorporar a la base de datos vectorial todo el lore general, las reglas de negocio y los documentos de contexto. El modelo utilizará toda esta información integral para fundamentar sus respuestas.
- Catálogo completo de Tools: Se deben proveer al LLM las herramientas necesarias para interactuar con la totalidad de los servicios desarrollados en los TPs anteriores (PostgreSQL, Neo4J y MongoDB). El agente debe contar con un abanico completo de herramientas a su disposición, permitiéndole evaluar y seleccionar la más adecuada para resolver las necesidades del usuario.


### Nivel Máximo: Omnisciencia
- Encadenamiento de Tools (Multi-DB Reasoning): El Oráculo alcanza su máximo esplendor. Ante una pregunta compleja, la IA debe ser capaz de encadenar la información obtenida de múltiples bases de datos de forma autónoma, combinando y razonando sobre los resultados parciales para construir la respuesta final.


¿Cómo funcionaría?


Prompt del usuario:
"Oráculo, dime cuál es el médium que posee la mayor cantidad de demonios, y luego indícame cuál es el camino de ubicaciones más corto para llegar hasta él partiendo desde el 'Cementerio Oscuro'."
1. La IA utiliza una Tool para consultar la base de datos PostgreSQL y descubre que el médium es "Lorraine Waine" y que se encuentra en el "Santuario de las Sombras".
2. Con esa información retenida, la IA deduce que debe usar la Tool de Neo4J llamando al método ‘caminoMasCorto’ enviando como origen el "Cementerio Oscuro" y como destino el "Santuario de las Sombras".
3. El Oráculo consolida la información y le responde al usuario de forma completa y estructurada.


### Se pide:
- Actualizar el proyecto a las versiones requeridas (Spring Boot 3.3.12, Spring AI 1.1.1).
- Configurar y levantar el motor de embeddings de forma local, persistiendo los vectores en pgvector.
- Integrar un LLM remoto para el rol del "Oráculo".
- Crear las Tools necesarias para exponer los servicios de PostgreSQL, MongoDB y Neo4J desarrollados en TPs anteriores.
- Desarrollar un endpoint de Chat que exponga la interfaz del Oráculo para los usuarios.
- Bonus de inmersión: Asegúrense de que las respuestas del LLM mantengan el tono oscuro, misterioso y omnisciente que caracteriza a El Oráculo de Epersgeist a través de un ‘System Prompt’ adecuado.
