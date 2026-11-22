# U3 · Ejercicios y preguntas de repaso

Numeración = sección de `apuntes.md`. Intenta responder antes de leer la solución.

## 1. Búsqueda semántica y embedding store
**1.1** Enumera las piezas de un sistema RAG y en qué momento se ejecuta cada una (ingesta o consulta).
> Ingesta: document loader → splitter (chunks) → embedding model → vector store. Consulta: embedding de la pregunta → búsqueda top-k en el vector store → prompt con los chunks + la pregunta → LLM.

**1.2** El mismo documento da 0,9121 en `BusquedaSemanticaMain` y 0,9560 en `InMemoryEmbeddingStoreMain`. ¿Cuál está mal?
> Ninguno. El primero es el coseno y el segundo el *relevance score* de LangChain4j, `(cos + 1)/2 = (0,9121 + 1)/2 = 0,956`. Un `minScore` se fija en la escala del score.

**1.3** ¿Por qué se guarda el texto (`TextSegment`) junto al vector, si la búsqueda solo usa el vector?
> Porque lo que se mete en el prompt es el **texto**: el vector no se puede volver a convertir en texto. El segmento también puede llevar metadatos (fuente, página) para filtrar o citar.

**1.4** ¿Qué limitación tiene buscar comparando la consulta con todos los vectores, y cómo la resuelve una BD vectorial?
> Es O(n) por consulta: no escala a millones de chunks. Las BD vectoriales usan índices de vecinos más cercanos aproximados (p. ej. HNSW), que encuentran casi siempre los mismos top-k mucho más rápido, a cambio de una pequeña pérdida de exactitud.

## 2. Memoria conversacional
**2.1** ¿Dónde vive la "memoria" de un chatbot: en el LLM o en la aplicación? ¿Cómo funciona?
> En la aplicación. El LLM es stateless. La app guarda los mensajes user y assistant y los reenvía en cada petición, de modo que el modelo "relee" la conversación cada vez.

**2.2** Con `MessageWindowChatMemory.maxMessages(3)` y un `@SystemMessage`, ¿qué mensajes recibe el modelo cuando haces la tercera pregunta?
> El system (nunca se desaloja), la última respuesta del asistente y la pregunta nueva. La ventana es de 3 *contando* el system, así que solo caben 2 mensajes de conversación.

**2.3** Compara `MessageChatMemoryAdvisor` y `PromptChatMemoryAdvisor` de Spring AI. ¿Cuándo usarías `VectorStoreChatMemoryAdvisor`?
> El primero envía el historial como mensajes user/assistant separados. El segundo lo mete como texto en el mensaje system, para modelos sin soporte de roles. El de vector store sirve para conversaciones muy largas: recupera solo los fragmentos del historial parecidos a la pregunta actual, en vez de una ventana de los últimos N.

## Ejercicios prácticos
- **E1** (02.embeddings): agrega 10 documentos a `InMemoryEmbeddingStoreMain` y prueba `minScore` con valores 0,90, 0,93 y 0,95. ¿Cuántos resultados devuelve cada uno? Relaciónalo con el rango de cosenos de e5.
- **E2**: combina las dos prácticas en un mini-RAG: recupera el top-2 del store y pásalo como `contexto` a `AsistenteProgramacion.consultar(pregunta, contexto)`.
- **E3** (03.langchain4j): en `ChatMemoryMain`, di tu nombre, haz dos preguntas más y pregunta "¿cómo me llamo?" con `maxMessages(3)` y con `maxMessages(10)`. Anota los input tokens en cada turno.
