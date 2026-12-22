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

**1.6** Una empresa quiere un asistente que responda sobre políticas internas que cambian cada mes y que cite el documento. ¿RAG o fine-tuning? ¿Cuándo elegirías lo contrario?
> RAG: se reindexa el documento cambiado, no se tocan los pesos y los metadatos permiten citar. Con fine-tuning habría que reentrenar cada mes, no hay fuentes y existe riesgo de catastrophic forgetting. Fine-tuning conviene para cambiar el comportamiento (tono, formato, una tarea fija), no para añadir datos cambiantes.

**1.7** Diferencia RAG-Sequence de RAG-Token.
> Ambos recuperan los top-k documentos una vez. RAG-Sequence genera la respuesta completa condicionada por un mismo documento y combina las probabilidades de las secuencias; RAG-Token combina en cada token, así que cada uno puede apoyarse en un documento distinto.

**1.8** ¿Cuándo usarías `SimpleVectorStore`, PgVector y Qdrant? ¿Qué cambia en el código al pasar de uno a otro? ¿Qué aportan la cuantización y el sharding?
> `SimpleVectorStore`: prototipos y tests (RAM, sin servicios). PgVector: ya usas PostgreSQL y quieres vectores y datos en la misma BD. Qdrant: muchos vectores, con filtros y búsqueda híbrida. El código no cambia, porque todos implementan `VectorStore`; cambian dependencia y configuración. Cuantización: menos memoria a cambio de algo de precisión. Sharding: repartir los datos entre nodos para escalar.

## 2. Memoria conversacional
**2.1** Con `MessageWindowChatMemory.maxMessages(3)` y un mensaje system, ¿qué recibe el modelo en la tercera pregunta?
> El system (nunca se desaloja), la última respuesta del asistente y la pregunta nueva: la ventana cuenta el system, así que solo caben 2 mensajes de conversación.

**2.2** Compara `MessageChatMemoryAdvisor`, `PromptChatMemoryAdvisor` y `VectorStoreChatMemoryAdvisor`.
> El primero envía el historial como mensajes separados; el segundo lo mete como texto en el system (modelos sin roles); el tercero guarda el historial en un vector store y recupera solo lo parecido a la pregunta actual (conversaciones muy largas).

**2.3** En un chat con CopilotKit + AG-UI el servidor no tiene ChatMemory y aun así el modelo recuerda tu nombre. ¿Por qué? ¿Qué riesgo tiene y qué pasa si además agregas un `MessageChatMemoryAdvisor`?
> El navegador guarda el historial y lo reenvía completo en cada petición; el servidor es stateless. Riesgo: el cliente puede alterar el historial o añadir mensajes `system`, y los tokens crecen sin límite si nadie recorta. Con el advisor, el historial llegaría duplicado al prompt.

## 3. Indexación: carga y chunking
**3.1** Nombra las etapas del ETL de RAG y la abstracción de Spring AI de cada una.
> Extraer: `DocumentReader`. Transformar: `DocumentTransformer` (limpiar, `TokenTextSplitter`, enrichers). Cargar: `VectorStore`, que calcula los embeddings con el `EmbeddingModel` y los guarda con el texto y los metadatos.

**3.2** ¿Qué se pierde con chunks demasiado grandes y con chunks demasiado pequeños?
> Grandes: el vector promedia varias ideas (retrieval impreciso), entra ruido y se gastan más tokens; si superan la entrada del embedding model, se truncan. Pequeños: son precisos, pero pierden contexto y pueden partir una idea en dos.

**3.3** ¿Para qué sirve el overlap? ¿Qué diferencia a recursive character de semantic chunking?
> Repite el final de un chunk al inicio del siguiente para que una idea en el borde no quede separada. Recursive corta por separadores de texto (párrafo, línea, oración) hasta que el trozo cabe; semantic compara embeddings de oraciones vecinas y corta donde cambia el tema, con más costo.

**3.4** ¿Por qué `ParagraphPdfDocumentReader` puede fallar con un PDF que `PagePdfDocumentReader` lee bien? ¿Cuándo usarías Tika?
> Paragraph depende de la tabla de contenidos del PDF y lanza una excepción si no existe; Page solo corta por página. Tika, cuando los documentos llegan en varios formatos (PDF, Word, Excel…).

**3.5** Cambias el embedding model de la aplicación, pero no reindexas. ¿Qué pasa?
> Si la dimensión es distinta, la búsqueda falla. Si coincide, es peor: no hay error, pero los vectores viven en espacios distintos y los resultados no tienen sentido. Hay que reindexar todo.

## 4. Consulta, advisors y RAG avanzado
**4.1** ¿Qué hace `QuestionAnswerAdvisor` antes y después de la llamada al LLM?
> Antes: busca en el vector store con el texto del usuario y agrega los chunks al mensaje user mediante su plantilla. Después: adjunta a la respuesta los documentos recuperados, lo que permite mostrar las fuentes.

**4.2** Compara RAG a mano, `QuestionAnswerAdvisor` y `RetrievalAugmentationAdvisor`.
> A mano (`similaritySearch` + plantilla): control total y más código. `QuestionAnswerAdvisor`: una línea, pero solo vector store y sin tratar la pregunta. `RetrievalAugmentationAdvisor`: modular; permite cambiar el retriever y añadir reescritura, traducción, expansión y posproceso.

**4.3** `RewriteQueryTransformer` y `MultiQueryExpander` parecen opuestos. ¿Por qué ambos pueden mejorar el retrieval? ¿Qué cuestan?
> Reescribir quita el ruido de una pregunta larga y su embedding queda más enfocado; expandir busca con varias redacciones y encuentra documentos que la original no alcanzaba. Cada uno añade una llamada al LLM (latencia y tokens), y expandir multiplica además las búsquedas.

**4.4** Un usuario busca el código de error "E-4031" y RAG devuelve textos sobre otros errores. ¿Qué técnica aplicas y por qué? ¿Y si el documento correcto sale en el puesto 15?
> Hybrid retrieval: BM25 encuentra la coincidencia exacta que el embedding, que capta significado, no distingue. Si sale en el puesto 15: recuperar más candidatos y aplicar re-ranking.

**4.5** ¿Qué pasa si el umbral de similitud es muy alto? ¿Por qué no sirve copiar el 0,5 del libro con e5?
> Pueden volver cero documentos y el LLM se queda sin contexto. Cada modelo reparte los cosenos en un rango distinto: e5 da ~0,75–0,81 incluso a textos sin relación, así que 0,5 deja pasar todo. Se calibra midiendo preguntas del tema y ajenas.

**4.6** El asistente RAG da una respuesta equivocada. ¿Cómo sabes si el problema es el retrieval o la generación?
> Mirando los chunks recuperados. Si la respuesta no está en ellos, falla el retrieval (ingesta, chunking, embedding, top-k, umbral). Si está y el LLM no la usó, falla la generación (prompt, modelo, demasiado ruido).

## Ejercicios prácticos
- **E1** (02.embeddings): agrega 10 documentos a `InMemoryEmbeddingStoreMain` y prueba `minScore` 0,90, 0,93 y 0,95. Relaciónalo con el rango de cosenos de e5.
- **E2**: mini-RAG: recupera el top-2 del store y pásalo como contexto a un prompt con system + user.
- **E3** (03.langchain4j): en `ChatMemoryMain`, di tu nombre, haz dos preguntas y pregunta "¿cómo me llamo?" con `maxMessages(3)` y con `maxMessages(10)`.
- **E4** (07.spring-rag): cambia `withChunkSize` a 100, 300 y 800 y compara el número de chunks y dónde se corta el texto. ¿Por qué 800 es mala idea con e5?
