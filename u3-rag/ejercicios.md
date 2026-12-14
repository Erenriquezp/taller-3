# U3 · Ejercicios y preguntas de repaso

Numeración = sección de `apuntes.md`. Responde antes de leer la solución.

## 1. RAG y bases de datos vectoriales
**1.1** Enumera las piezas de un sistema RAG y en qué pipeline se ejecuta cada una.
> Indexación (una vez): cargar documentos → trocear en chunks → embedding model → guardar vector + texto + metadatos en el vector store. Consulta (cada pregunta): embedding de la pregunta con el mismo modelo → búsqueda top-k → prompt con los chunks y la pregunta → LLM.

**1.2** ¿Qué limitaciones de un LLM "a libro cerrado" resuelve RAG? ¿Por qué no meter todos los documentos en el prompt?
> Alucinaciones, fecha de corte, no poder citar fuentes y no tener acceso a datos privados. Meterlo todo no cabe en la context window, encarece cada llamada y la respuesta suele estar en una fracción pequeña del material.

**1.3** ¿Por qué se guarda el texto junto al vector? ¿Por qué hay que usar el mismo embedding model para documentos y consultas?
> Al prompt va el texto: un vector no se convierte de vuelta en texto (los metadatos sirven además para filtrar y citar). Con modelos distintos, los vectores viven en espacios distintos y la similitud no tiene sentido.

**1.4** ¿En qué se diferencia una BD vectorial de una tradicional? ¿Qué es un índice ANN y qué sacrifica?
> La tradicional busca coincidencias exactas o rangos con B-trees o hashes; la vectorial busca por similitud entre vectores de alta dimensión. Un índice ANN (p. ej. HNSW) encuentra los vecinos más cercanos sin comparar con todos (~O(log N) frente a O(N·d)), a cambio de un poco de exactitud (recall < 100 %).

**1.5** El mismo documento da 0,9121 en una búsqueda y 0,9560 en otra. ¿Cuál está mal?
> Ninguno: el primero es el coseno y el segundo el score de LangChain4j, (cos + 1)/2. Un umbral se fija en la escala del store.

## 2. Memoria conversacional
**2.1** Con `MessageWindowChatMemory.maxMessages(3)` y un mensaje system, ¿qué recibe el modelo en la tercera pregunta?
> El system (nunca se desaloja), la última respuesta del asistente y la pregunta nueva: la ventana cuenta el system, así que solo caben 2 mensajes de conversación.

**2.2** Compara `MessageChatMemoryAdvisor`, `PromptChatMemoryAdvisor` y `VectorStoreChatMemoryAdvisor`.
> El primero envía el historial como mensajes separados; el segundo lo mete como texto en el system (modelos sin roles); el tercero guarda el historial en un vector store y recupera solo lo parecido a la pregunta actual (conversaciones muy largas).

**2.3** En un chat con CopilotKit + AG-UI el servidor no tiene ChatMemory y aun así el modelo recuerda tu nombre. ¿Por qué? ¿Qué riesgo tiene y qué pasa si además agregas un `MessageChatMemoryAdvisor`?
> El navegador guarda el historial y lo reenvía completo en cada petición; el servidor es stateless. Riesgo: el cliente puede alterar el historial o añadir mensajes `system`, y los tokens crecen sin límite si nadie recorta. Con el advisor, el historial llegaría duplicado al prompt.

## Ejercicios prácticos
- **E1** (02.embeddings): agrega 10 documentos a `InMemoryEmbeddingStoreMain` y prueba `minScore` 0,90, 0,93 y 0,95. Relaciónalo con el rango de cosenos de e5.
- **E2**: mini-RAG: recupera el top-2 del store y pásalo como contexto a un prompt con system + user.
- **E3** (03.langchain4j): en `ChatMemoryMain`, di tu nombre, haz dos preguntas y pregunta "¿cómo me llamo?" con `maxMessages(3)` y con `maxMessages(10)`.
