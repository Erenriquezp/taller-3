# U3 · Retrieval Augmented Generation (RAG)

> §1 (sem. 9) entra en la **sumativa 1**. §2 (sem. 11) se adelantó en código; repasar después.

---

## 1. RAG y bases de datos vectoriales  [práctica 02.embeddings] [libro: Walls-AI, cap. 4.1–4.2] [libro: LangChain, cap. 4]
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
  Ejemplos: Qdrant (el de Walls, en Docker), pgvector, Chroma, Milvus, Pinecone. En la práctica, `InMemoryEmbeddingStore` vive en RAM y se pierde al terminar el programa.
- **Índices** [LangChain 4]: comparar con todos los vectores (*brute force*) es O(N·d): exacto pero inviable con millones. Los índices ANN cambian algo de exactitud (**recall**) por velocidad:
  | Índice | Idea | Nota |
  |---|---|---|
  | Brute force | Comparar con todos | 100 % recall; datasets pequeños |
  | **HNSW** | Grafo por capas de vecinos navegables | Estándar en producción; búsqueda ~O(log N); más memoria |
  | IVF | Agrupa en clusters y busca solo en los cercanos | Poca memoria |
  | LSH | Hashes que mandan vectores parecidos al mismo bucket | Bueno con datos que cambian |
  | PQ | Comprime los vectores (cuantización) | Muy poca memoria; se combina con IVF |
- **Escalas de similitud** (no confundir): coseno [−1, 1]; distancia coseno [0, 2] (menor = mejor); el *score* de LangChain4j = (coseno + 1)/2 en [0, 1] (coseno 0,9121 → score 0,956). Un umbral (`minScore`) se fija en la escala que use el store.
- **Cuándo RAG** [LangChain 4]: información actual o privada que el modelo no vio, conocimiento de dominio, respuestas verificables con fuente. Para tareas creativas o conversación general basta el LLM; con conocimiento estático y pequeño, prompt engineering o fine-tuning pueden ser más simples.

**Leer en el libro.** Walls-AI 4.1 (fig. 4.1) y 4.2 · LangChain cap. 4 *Components of a RAG system*, *When to implement RAG*, *Vector stores*, *Vector indexing strategies*.

**Preguntas de repaso.** 1.1 · 1.2 · 1.3 · 1.4 · 1.5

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

## Anexo: prácticas (no entra en el examen teórico)
- **02.embeddings**: `BusquedaSemanticaMain` busca a mano (coseno contra cada documento, O(n)). `InMemoryEmbeddingStoreMain`: `store.add(id, embedding, TextSegment.from(texto))` y `EmbeddingSearchRequest.builder().queryEmbedding(…).maxResults(2).minScore(…)`. Resultado con e5: "Java es un lenguaje… orientado a objetos" score 0,9560 (coseno 0,9121). Cualquier BD vectorial de LangChain4j implementa `EmbeddingStore`, así que se cambia sin tocar el resto.
- **03.langchain4j `ChatMemoryMain`**: `MessageWindowChatMemory.builder().maxMessages(3)`; el retorno `Result<String>` da `content()` y `tokenUsage()` (los input tokens crecen cada turno). Si la ventana desaloja un mensaje con `tool_calls`, también desaloja sus resultados de tool.
