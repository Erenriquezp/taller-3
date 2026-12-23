# U3 · Retrieval Augmented Generation (RAG)

> §1 (sem. 9) entra en la **sumativa 1**. Orden del sílabo para el resto: §3–4 (sem. 10: carga, RAG, advisors) → §2 (sem. 11: memoria).

---

## 1. RAG y bases de datos vectoriales  [clase] [práctica 02.embeddings] [libro: Walls-AI, cap. 4.1–4.2] [libro: LangChain, cap. 4]
**Resumen.** RAG = **recuperar** los fragmentos de documentos más parecidos a la pregunta y **meterlos en el prompt** (stuffing selectivo, U2 §3) para que el LLM responda basándose en ese contexto. El parecido se mide entre embeddings (U1 §5, §12). Una **BD vectorial** guarda cada fragmento con su vector y responde búsquedas top-k por similitud.

**Conceptos clave.** RAG · indexación / consulta · chunk · embedding model · vector store · top-k · ANN · HNSW · score

**Explicación.**
```mermaid
flowchart LR
  subgraph Indexación["Indexación (una vez)"]
    D[Documentos] --> S[Chunks] --> E1[Embedding model] --> VS[(Vector store<br/>vector + texto + metadatos)]
  end
  subgraph Consulta["Consulta (cada pregunta)"]
    Q[Pregunta] --> E2[mismo embedding model] --> VS
    VS -->|top-k chunks| P[Prompt = instrucciones + chunks + pregunta] --> LLM
  end
```
- **Qué resuelve** [LangChain 4]: un LLM "a libro cerrado" alucina, tiene una fecha de corte, no puede citar fuentes y su context window no admite toda la base de conocimiento. RAG trae solo lo relevante, en el momento de la pregunta.
- **Componentes** [LangChain 4]: *knowledge base* (almacenamiento) · *retriever* (encuentra lo relevante) · *augmenter* (arma el prompt con lo recuperado) · *generator* (el LLM). Dos pipelines: **indexación** (procesar, trocear, embeber y guardar) y **consulta** (embeber la pregunta, recuperar, generar).
- **Mismo embedding model** para documentos y consultas: si no, los vectores no son comparables.
- **Se guarda el texto junto al vector**: el vector sirve para buscar, pero al prompt va el **texto** (un vector no se convierte de vuelta en texto). Los metadatos (fuente, página) sirven para filtrar y citar.
- **BD vectorial frente a BD tradicional** [LangChain 4]:
  | | BD tradicional | BD vectorial |
  |---|---|---|
  | Búsqueda | Coincidencia exacta, rangos (`edad > 30`) | Similitud (coseno, euclídea, producto punto) |
  | Índices | B-tree, hash | Vecinos más cercanos aproximados (**ANN**) |
- **Vector stores que soporta Spring AI** [clase]:
  | Uso | Store | Rasgo |
  |---|---|---|
  | Desarrollo y tests | `SimpleVectorStore` | En RAM, sin dependencias externas; se pierde al cerrar (en LangChain4j, `InMemoryEmbeddingStore`) |
  | Producción | **PgVector** · **Redis** | Extensiones de una BD que quizá ya tienes (PostgreSQL · Redis Stack) |
  | | **Qdrant** · **Milvus** · **Weaviate** · **Chroma** | BD vectoriales nativas y open source; Weaviate se consulta con GraphQL |
  | | **Pinecone** | Servicio gestionado en la nube |

  Todos implementan `VectorStore`: cambiar de uno a otro es cambiar dependencia y configuración, no el código.
- **Qdrant** [clase]: escrita en Rust; es la que usa Walls. Guarda *points* (vector + *payload*, los metadatos) en *collections*. Ofrece filtros sobre el payload, búsqueda híbrida (vectores + keywords, §4), **cuantización** (vectores comprimidos: menos memoria a cambio de algo de precisión), **replicación** (copias, para tolerar fallos) y **sharding** (repartir los datos entre nodos, para escalar). Puertos: 6333 REST y web UI (`/dashboard`), **6334 gRPC**, el que usa Spring AI.
- **Índices** [LangChain 4]: comparar con todos los vectores (*brute force*) es O(N·d): exacto pero inviable con millones. Los índices ANN cambian algo de exactitud (**recall**) por velocidad:
  | Índice | Idea | Nota |
  |---|---|---|
  | Brute force | Comparar con todos | 100 % recall; datasets pequeños |
  | **HNSW** | Grafo por capas de vecinos navegables | Estándar en producción; búsqueda ~O(log N); más memoria |
  | IVF | Agrupa en clusters y busca solo en los cercanos | Poca memoria |
  | LSH | Hashes que mandan vectores parecidos al mismo bucket | Bueno con datos que cambian |
  | PQ | Comprime los vectores (cuantización) | Muy poca memoria; se combina con IVF |
- **Escalas de similitud** (no confundir): coseno [−1, 1]; distancia coseno [0, 2] (menor = mejor); el *score* de LangChain4j = (coseno + 1)/2 en [0, 1] (coseno 0,9121 → score 0,956). Un umbral (`minScore`) se fija en la escala que use el store.
- **RAG frente a fine-tuning** [clase]:
  | | RAG | Fine-tuning |
  |---|---|---|
  | Qué cambia | El prompt; el modelo queda igual | Los **pesos** del modelo |
  | Actualizar | Reindexar el documento | Volver a entrenar |
  | Costo | Bajo; más tokens por llamada | Datos de entrenamiento, tiempo y cómputo |
  | Fuentes | Citables y auditables | No: el conocimiento queda disuelto en los pesos |
  | Riesgo | Recuperar mal → responder mal | **Catastrophic forgetting**: al aprender lo nuevo pierde capacidades previas |
  | Sirve para | Conocimiento específico y cambiante | Comportamiento: tono, formato, tarea concreta |
- **Limitaciones de RAG** [clase]: la respuesta depende de la calidad y relevancia de lo recuperado (*garbage in, garbage out*), y un documento privado indexado puede llegar a quien no debe si no se filtra por permisos.
- **RAG-Sequence y RAG-Token** [clase] [complemento: Lewis et al., 2020, el paper que acuñó "RAG"]: ambos recuperan los top-k documentos **una vez** a partir de la pregunta y combinan (marginalizan) las probabilidades que da cada documento.
  - *RAG-Sequence*: un **mismo documento** condiciona toda la respuesta; se combinan las probabilidades de secuencias completas.
  - *RAG-Token*: **cada token** puede apoyarse en un documento distinto; mezcla contenido de varios.

  > ⚠️ Las notas de clase dicen que RAG-Sequence usa "la información recuperada en cada paso"; según el paper, eso describe más bien a RAG-Token. Hoy lo habitual (Spring AI, LangChain) no es ninguno de los dos: se concatenan los chunks en un solo prompt.
- **Otra forma de dar contexto: tools** [clase] (U4 §1): RAG busca en **documentos** indexados y lo hace siempre, antes de llamar al modelo; una tool consulta **datos vivos** (hora, clima, una API) y la pide el modelo cuando la necesita.
- **Casos de uso** [clase]: chatbots empresariales (políticas, manuales, FAQ), asistentes legales o médicos, soporte técnico, análisis de contratos e informes, búsqueda semántica (por significado y no por palabra clave).
- **Cuándo RAG** [LangChain 4]: información actual o privada que el modelo no vio, conocimiento de dominio, respuestas verificables con fuente. Para tareas creativas o conversación general basta el LLM; con conocimiento estático y pequeño, prompt engineering o fine-tuning pueden ser más simples.

**Leer en el libro.** Walls-AI 4.1 (fig. 4.1) y 4.2 · LangChain cap. 4 *Components of a RAG system*, *When to implement RAG*, *Vector stores*, *Vector indexing strategies*.

**Preguntas de repaso.** 1.1 · 1.2 · 1.3 · 1.4 · 1.5 · 1.6 · 1.7 · 1.8

---

## 2. Memoria conversacional  [práctica 03.langchain4j, 06.chat-copilotkit] [libro: Walls-AI, cap. 5.1–5.3]
**Resumen.** La aplicación guarda los mensajes user y assistant en una **ChatMemory** y los reenvía en cada petición (U2 §4). En Spring AI la memoria se implementa como un **advisor**: un interceptor que modifica el prompt antes de enviarlo.

**Conceptos clave.** ChatMemory · MessageWindowChatMemory · eviction · advisor · conversation ID

**Explicación.**
```
Turno 2 envía:  [system] [user: "¿Qué es Java?"] [assistant: "Java es…"] [user: "¿Y quién lo creó?"]
                         └──────────── historial desde la ChatMemory ────────────┘
```
- **`MessageWindowChatMemory`**: ventana de los N mensajes más recientes (Spring AI: 20 por defecto). El system cuenta dentro de los N pero **nunca se desaloja**. Con `maxMessages(3)` (la práctica) solo quedan system + 2 mensajes y el modelo "olvida" enseguida.
- **Advisors de Spring AI** [libro 5.1–5.2]:
  | Advisor | Cómo mete el historial |
  |---|---|
  | `MessageChatMemoryAdvisor` | Como mensajes user/assistant separados |
  | `PromptChatMemoryAdvisor` | Como texto en el mensaje system (modelos sin roles) |
  | `VectorStoreChatMemoryAdvisor` | Recupera de un vector store solo los fragmentos del historial parecidos a la pregunta |
- Por defecto el repositorio de memoria está en RAM y **no sobrevive a un reinicio** → memoria persistente (sem. 12).
- **Conversation ID** [libro 5.3]: cada usuario o conversación tiene su propia memoria (Spring AI: `CONVERSATION_ID`, por defecto `"default"`; LangChain4j: `@MemoryId`).
- **Historial en el cliente** [práctica 05 + 06.chat-copilotkit]: la alternativa a la ChatMemory. El navegador guarda los mensajes y los manda todos en cada petición (AG-UI, U2 §7); el servidor queda **stateless** y no necesita conversation ID.
  | | ChatMemory (servidor) | Historial en el cliente |
  |---|---|---|
  | Qué viaja del navegador | Solo el mensaje nuevo + conversation ID | Toda la conversación |
  | Límite de tamaño | Ventana de N mensajes | Ninguno por defecto: crecen los tokens de entrada |
  | Confianza | El servidor controla el historial | El cliente puede falsificarlo, incluso añadir mensajes `system` (comprobado en la práctica): hay que filtrarlo |

  Usar las dos a la vez duplicaría el historial en el prompt.

**Leer en el libro.** Walls-AI 5.1–5.3 · 5.4 (persistente).

**Preguntas de repaso.** 2.1 · 2.2 · 2.3

---

## 3. Indexación: carga de documentos y chunking  [clase] [práctica 07.spring-rag] [libro: Walls-AI, cap. 4.3] [libro: LangChain, cap. 4]
**Resumen.** La fase **offline** de RAG es un ETL: leer (**DocumentReader**) → transformar (**DocumentTransformer**: limpiar, trocear, enriquecer) → escribir (**VectorStore**, que calcula los embeddings al guardar). El tamaño y el corte de los chunks deciden en buena parte la calidad del retrieval.

**Conceptos clave.** ETL · Document · DocumentReader · DocumentTransformer · TextSplitter · chunk size · overlap · metadatos · recursive / semantic chunking

**Explicación.**
```
OFFLINE (indexar)   archivo ─Reader─▶ Document ─limpiar─▶ ─Splitter─▶ chunks + metadatos ─VectorStore.add─▶ [embedding + texto]
ONLINE  (consultar) pregunta ─embedding─▶ similaritySearch(top-k, umbral, filtro) ─▶ prompt con los chunks ─▶ LLM      (§4)
```
- **`Document`** = id + texto + **metadatos** (mapa). Es la unidad que circula por todo el pipeline: el reader produce documentos, el splitter produce más documentos y la búsqueda los devuelve con su `score`.
- **Piezas de Spring AI** [clase] [libro 4.3]:
  | Interfaz | Implementaciones | Nota |
  |---|---|---|
  | `DocumentReader` | `TextReader`, `JsonReader`, `PagePdfDocumentReader`, `ParagraphPdfDocumentReader`, `TikaDocumentReader` | Page = un documento por página. Paragraph usa la tabla de contenidos del PDF y **falla si no la tiene**. Tika lee casi todo (PDF, Word, Excel…) |
  | `DocumentTransformer` | `TokenTextSplitter`, `KeywordMetadataEnricher`, `SummaryMetadataEnricher` | Los enrichers llaman a un LLM para añadir palabras clave o un resumen como metadatos |
  | `EmbeddingModel` | `OpenAiEmbeddingModel`, `OllamaEmbeddingModel`, `TransformersEmbeddingModel` (ONNX local) | Cambiar de modelo obliga a **reindexar todo** |
  | `VectorStore` | `SimpleVectorStore` (RAM), `PgVectorStore`, `RedisVectorStore`, `QdrantVectorStore`… | Misma API para todos |

  > ⚠️ Correcciones a las notas de clase: `QuestionAnswerAdvisor` es una **clase**, no una interfaz (no existe `QuestionAnswerAdvisorImpl`; la interfaz es `Advisor`); `CharacterTextSplitter` es de **LangChain**; no hay un `PdfDocumentReader` a secas.
- **Por qué trocear**: un documento entero gasta tokens y puede no caber; además, un solo vector para muchas ideas las promedia y no se parece a ninguna pregunta concreta. Un chunk **pequeño** es preciso, pero pierde contexto; uno **grande** conserva contexto, pero mete ruido y cuesta más. Orientación [LangChain 4]: preguntas de datos concretos, 100–300 tokens; razonamiento complejo, 500–1000.
- **Tope del embedding model** [complemento]: el chunk debe caber en su entrada máxima (e5: 512 tokens); lo que sobra se trunca y no se puede encontrar.
- **`TokenTextSplitter`** [libro 4.3]: 800 tokens por defecto; corta en el último signo de puntuación (mín. 350 caracteres) para no partir oraciones. No tiene **overlap** (repetir el final de un chunk al inicio del siguiente para no separar ideas contiguas).
- **Estrategias de chunking** [LangChain 4]:
  | Estrategia | Corta por | Cuándo |
  |---|---|---|
  | Fixed-size | Longitud fija | Prototipos; parte frases |
  | **Recursive character** | Párrafo → línea → oración → palabra, hasta que quepa | **Recomendada por defecto** |
  | Document-specific | Estructura (títulos de Markdown, funciones de código) | Documentos muy estructurados |
  | Semantic | Cambio de tema: compara embeddings de oraciones vecinas | Texto técnico complejo; cuesta embeddings extra |
  | Agent-based | Lo que decide un LLM | Experimental; caro y lento |
  | Multi-modal | Texto, tablas e imágenes por separado | Documentos mixtos |
- **Metadatos**: se ponen **antes** de guardar (fuente, título, permisos) porque después sirven para **filtrar** y **citar**. En Walls, un LLM deduce el título del juego a partir del primer chunk; sin ese filtro, la búsqueda devolvería reglas parecidas de otro juego.
- **Pipeline de Walls** [libro 4.3]: aplicación aparte que vigila una carpeta y compone funciones (`fileSupplier|documentReader|splitter|titleDeterminer|vectorStoreConsumer`) con Spring Cloud Function. Separar el cargador de la app que responde permite añadir documentos sin reiniciarla; ambas deben usar el mismo embedding model y la misma colección.

**En Java**
```java
List<Document> docs = new TikaDocumentReader(recurso).get();   // extraer
List<Document> chunks = splitter.apply(docs);            // transformar (hereda los metadatos)
vectorStore.add(chunks);                                 // cargar: calcula y guarda los embeddings
```

**Leer en el libro.** Walls-AI 4.3 (fig. 4.2, tabla 4.1) · LangChain cap. 4 *Document processing* y *Chunking strategies* (tabla 4.4).

**Preguntas de repaso.** 3.1 · 3.2 · 3.3 · 3.4 · 3.5

---

## 4. Consulta: retrieval, advisors de RAG y técnicas avanzadas  [clase] [libro: Walls-AI, cap. 4.4–4.6] [libro: LangChain, cap. 4]
**Resumen.** La fase **online** busca los chunks parecidos a la pregunta y los agrega al prompt. En Spring AI hay tres formas, de más control a menos código: a mano con `VectorStore`, con `RetrievalAugmentationAdvisor` (modular) o con `QuestionAnswerAdvisor` (una línea).

**Conceptos clave.** SearchRequest · top-k · similarity threshold · filter expression · QuestionAnswerAdvisor · RetrievalAugmentationAdvisor · query rewriting / translation / expansion · hybrid search · re-ranking · HyDE · MMR · CRAG

**Explicación.**
- **`SearchRequest`** [clase] [libro 4.4]: `vectorStore.similaritySearch(SearchRequest.builder().query(…).topK(5).similarityThreshold(0.7).build())` embebe el texto y devuelve los `Document` más parecidos.
  | Parámetro | Por defecto | Muy alto | Muy bajo |
  |---|---|---|---|
  | `topK` | 4 | Más tokens, costo y ruido | Falta la respuesta |
  | `similarityThreshold` | 0,0 (acepta todo) | Cero resultados: el LLM no puede responder | Entra contexto irrelevante |
  | `filterExpression` | — | Filtra por **metadatos**, p. ej. `gameTitle == 'burger_battle'` | |

  El umbral depende del embedding model: con e5, preguntas ajenas al tema dan hasta 0,81, así que 0,5 no filtraría nada (medido con estos apuntes como corpus).
- **El prompt cierra el círculo** [libro 4.4]: "responde solo con DOCUMENTS y sin conocimiento previo; si no está, di que no lo sabes". Sin esa instrucción el modelo rellena con lo que aprendió y alucina. Aun así, algunos modelos la ignoran.
- **`QuestionAnswerAdvisor`** [clase] [libro 4.5]: intercepta la llamada del `ChatClient` (los advisors actúan **antes** y **después**). Antes: busca con el texto del usuario, une los chunks y los agrega al **mensaje user** con su plantilla (`{query}` y `{question_answer_context}`). Después: deja los documentos recuperados en la respuesta (`RETRIEVED_DOCUMENTS`), con lo que se citan las fuentes. El filtro se pasa por petición con el parámetro `FILTER_EXPRESSION`.
- **`RetrievalAugmentationAdvisor`** = **modular RAG** [libro 4.6]: cada paso es una pieza que se cambia.
  ```
  pregunta ─▶ QueryTransformer(s) ─▶ QueryExpander ─▶ DocumentRetriever ─▶ DocumentJoiner ─▶ DocumentPostProcessor ─▶ QueryAugmenter ─▶ LLM
              └────── pre-retrieval ──────┘           └───── retrieval ─────┘    └─ post-retrieval ─┘
  ```
  | Pieza | Qué hace |
  |---|---|
  | `RewriteQueryTransformer` | Un LLM reescribe la pregunta más corta y enfocada |
  | `TranslationQueryTransformer` | La traduce al idioma de los documentos |
  | `MultiQueryExpander` | Lo contrario de reescribir: genera 3 variantes (+ la original) para encontrar lo que una sola redacción no encontraría |
  | `VectorStoreDocumentRetriever` | Busca en el vector store; `DocumentRetriever` es una interfaz, así que la fuente puede ser otra |

  Cada transformer o expander que usa LLM añade una llamada (latencia y costo). Si no recupera nada, por defecto pide al modelo que diga que la pregunta está fuera de su conocimiento.
- **Cuál elegir** [libro 4.6]: a mano = control total · `QuestionAnswerAdvisor` = lo más simple, poco flexible · `RetrievalAugmentationAdvisor` = punto medio.
- **RAG avanzado** [LangChain 4]: qué problema del RAG básico (*naive*) resuelve cada técnica.
  | Técnica | Idea | Resuelve |
  |---|---|---|
  | **Hybrid retrieval** | Vectorial (*dense*) + palabras clave BM25 (*sparse*), fusionados | Siglas, códigos y términos exactos |
  | **Re-ranking** | Recuperar muchos y reordenarlos con un modelo más preciso | Lo relevante quedó mal ubicado |
  | **HyDE** | Un LLM escribe una respuesta hipotética y se busca con **su** embedding | Pregunta y documento se redactan muy distinto |
  | **MMR** | Equilibra relevancia y **diversidad** | Chunks repetidos |
  | Contextual compression | Extraer de cada chunk solo lo pertinente | Ruido y tokens |
  | Source attribution | Citar `[1]`, `[2]` por afirmación | Verificabilidad |
  | Self-consistency checking | Contrastar la respuesta con el contexto recuperado | Alucinaciones (≠ self-consistency de prompting, U2 §2) |
  | **Corrective RAG (CRAG)** | Evaluar los documentos; si no sirven, descartarlos o buscar en otra fuente (web) | Retrieval malo |
  | Agentic RAG | Un agente decide qué, dónde y cuántas veces buscar | Tareas de varios pasos; más caro y difícil de depurar |
- **Diagnóstico de fallos** [LangChain 4, según Barnett et al., 2024]: falta el contenido → revisar la ingesta · está pero mal rankeado → mejor embedding, híbrido · no cabe en la ventana → mejor chunking · el LLM no lo extrae → mejorar el prompt · formato incorrecto → structured output · demasiado general o específico → query expansion · respuesta incompleta → MMR. La primera pregunta siempre es: **¿falló el retrieval o la generación?** Se responde mirando los chunks recuperados.

**En Java**
```java
var ragAdvisor = QuestionAnswerAdvisor.builder(vectorStore)
        .searchRequest(SearchRequest.builder().topK(4).similarityThreshold(0.82).build())
        .promptTemplate(new PromptTemplate(ragPrompt))
        .build();
ChatClient client = builder.defaultAdvisors(ragAdvisor).build();   // RAG en todas las llamadas
```

**Leer en el libro.** Walls-AI 4.4–4.6 (listados 4.2–4.5) · LangChain cap. 4 *Advanced RAG techniques* (tabla 4.5) y *Troubleshooting RAG systems*.

**Preguntas de repaso.** 4.1 · 4.2 · 4.3 · 4.4 · 4.5 · 4.6

---

## Anexo: prácticas (no entra en el examen teórico)
- **02.embeddings**: `BusquedaSemanticaMain` busca a mano (coseno contra cada documento, O(n)). `InMemoryEmbeddingStoreMain`: `store.add(id, embedding, TextSegment.from(texto))` y `EmbeddingSearchRequest.builder().queryEmbedding(…).maxResults(2).minScore(…)`. Resultado con e5: "Java es un lenguaje… orientado a objetos" score 0,9560 (coseno 0,9121). Cualquier BD vectorial de LangChain4j implementa `EmbeddingStore`, así que se cambia sin tocar el resto.
- **03.langchain4j `ChatMemoryMain`**: `MessageWindowChatMemory.builder().maxMessages(3)`; el retorno `Result<String>` da `content()` y `tokenUsage()` (los input tokens crecen cada turno). Si la ventana desaloja un mensaje con `tool_calls`, también desaloja sus resultados de tool.
- **07.spring-rag** (`SpringAiRagMain` es la app Spring, aún vacía; las pruebas son mains normales en `test/`). `VectorStoreMain`, la fase de indexación: lee el PDF de `resources/docs` con `TikaDocumentReader` (1 documento), lo trocea con `TokenTextSplitter` de 300 tokens (72 chunks), calcula los embeddings con `TransformersEmbeddingModel` (e5 en ONNX, 384 dimensiones) y los inserta en la colección `test-rag` de Qdrant. `VectorStoreSearchMain`, la consulta: embedding de la pregunta con el mismo modelo → `queryAsync` con `QueryFactory.nearest` y límite 3 → score y texto de cada chunk (los tres primeros, ~0,88).
  - *Ejecutar*: `VectorStoreMain` y luego `VectorStoreSearchMain` desde el IDE; la app, con `gradlew :07.spring-rag:bootRun` (puerto 8090). El modelo va en `resources/models` como `model.onnx` y `tokenizer.json` (no versionados; enlace en `modelo.txt`).
  - *Qdrant*: `docker compose up -d` dentro de `07.spring-rag`; panel en `localhost:6333/dashboard`; `docker compose down` lo detiene y conserva los datos (`down -v` los borra). El compose de clase era inválido (`-/qdrant…` sin espacio no es una lista) y ahora usa un volumen con nombre: Qdrant exige un sistema de archivos POSIX, que una carpeta de Windows no da.
  - *Inserción con el cliente nativo* (`io.qdrant:client`, por gRPC 6334), sin la abstracción `VectorStore`: cada punto lleva un id, el vector y un payload `text` con el chunk. La colección se crea antes, con tamaño **384** y distancia Cosine (si el tamaño no coincide con el modelo, Qdrant rechaza el punto). `upsert` = insertar o reemplazar: con los mismos ids (1–72), volver a ejecutar no duplica. `upsertAsync` devuelve un futuro: sin `.get()`, un error pasa inadvertido y el programa puede cerrar el cliente antes de terminar.
  - *Conectar Qdrant a Spring AI 2.1.0-M1* (alternativa con `VectorStore`) ⚠️ las notas de clase traen nombres antiguos o inexistentes:
    | En las notas | En 2.1.0-M1 |
    |---|---|
    | `spring-ai-qdrant-store-spring-boot-starter` (solo llegó a 1.0.0-M6) | `spring-ai-starter-vector-store-qdrant` |
    | `spring.ai.vectorstore.qdrant.dimensions=1536` | No existe: la dimensión sale del embedding model (e5: 384; 1536 es de OpenAI) |
    | — | `spring.ai.vectorstore.qdrant.initialize-schema=true`, o la colección no se crea |
    | `.topk(5)` | `.topK(5)` |

    `host`, `port` (6334) y `collection-name` sí son correctos. El starter exige un bean `EmbeddingModel` o la app no arranca: lo da `spring.ai.model.embedding: transformers`, con `spring.ai.embedding.transformer.onnx.model-uri` y `.tokenizer.uri` apuntando al e5 local. Los mains de prueba no usan ese bean: crean el modelo a mano.
  - *Metadatos del chunk*: `source` (del reader), `parent_document_id`, `chunk_index` y `total_chunks` (del splitter).
  - *Alternativa de clase*: `PagePdfDocumentReader` en lugar de Tika da un documento por página en vez de uno solo.
  - *Corregido*: dependencias mal escritas (son `spring-ai-pdf-document-reader` y `spring-ai-starter-model-transformers`); hay que fijar `spring.ai.model.embedding`, porque los starters de OpenAI y de Transformers crean cada uno su `EmbeddingModel`.
  - *Libro (1.0.3) frente a 2.1.0-M1*: `spring-ai-advisors-vector-store` ahora es `spring-ai-vector-store-advisor`; los constructores de `TokenTextSplitter` están deprecados (usar `builder()`).
- **08.pgvector-rag** (tarea): el mismo pipeline de 07 con **PGVector** en vez de Qdrant, sin Spring Boot ni `VectorStore`: JDBC (`org.postgresql:postgresql`) más `com.pgvector:pgvector`, que añade el tipo `PGvector`. Spring AI queda solo como librería para leer, trocear y calcular embeddings.
  - *Ejecutar*: `docker compose up -d` en `08.pgvector-rag` (PostgreSQL en el puerto **5433**, base `rag`), luego `VectorStoreMain` (72 filas) y `VectorStoreSearchMain`.
  - *Equivalencias Qdrant → PGVector*: colección → tabla con columna `VECTOR(384)`; punto → fila; payload → columnas normales; `upsert` → `INSERT … ON CONFLICT (id) DO UPDATE`; `nearest` + `limit` → `ORDER BY embedding <=> ? LIMIT 3`.
  - *Operadores*: `<=>` distancia coseno, `<->` euclidiana (L2), `<#>` producto interno negativo. Son **distancias** (menor = más parecido), por eso score = `1 - (embedding <=> ?)`. Con los mismos chunks y pregunta da los mismos scores que Qdrant (0,8858 · 0,8845 · 0,8837).
  - *Orden obligatorio*: `CREATE EXTENSION vector` antes de `PGvector.registerTypes(connection)`, porque el tipo aún no existe en la base. Sin índice la búsqueda es exacta (recorre toda la tabla); con muchos vectores se crea uno HNSW (aproximado).
