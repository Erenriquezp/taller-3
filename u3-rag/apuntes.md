# U3 · Retrieval Augmented Generation (RAG)

---

## 1. Búsqueda semántica y embedding store  [práctica 02.embeddings] [libro: Walls-AI, cap. 4.1–4.2]
**Resumen.** RAG = **recuperar** los fragmentos de documentos más parecidos a la pregunta y **meterlos en el prompt** (prompt stuffing selectivo, U2 §2). El "parecido" se mide comparando embeddings (U1 §15). Un **vector store** (o embedding store) guarda cada fragmento junto con su vector y responde consultas top-k por similitud.

**Conceptos clave.** RAG · búsqueda semántica · vector store · top-k · score · cosine distance · chunk · document loader

**Explicación.**
```mermaid
flowchart LR
  subgraph Ingesta["Ingesta (una vez)"]
    D[Documentos] --> S[Splitter: chunks] --> E1[Embedding model] --> VS[(Vector store<br/>vector + texto + metadatos)]
  end
  subgraph Consulta["Consulta (cada pregunta)"]
    Q[Pregunta] --> E2[Embedding model] -->|vector de la pregunta| VS
    VS -->|top-k chunks| P[Prompt = instrucciones + chunks + pregunta] --> LLM --> R[Respuesta]
  end
```
- **Las 5 piezas de Walls-AI 4.1**: (1) cargar y partir los documentos en chunks (p. ej. con un máximo de tokens); (2) calcular el embedding de cada chunk; (3) guardarlos en el vector store; (4) calcular el embedding de la pregunta y buscar los chunks más cercanos; (5) poner los top-k en el prompt.
- **Por qué no basta con el stuffing de U2** [libro 4.1]: meter todos los documentos no cabe en la context window y encarece cada llamada. Además, la respuesta suele estar en una fracción pequeña del material.
- **Búsqueda "a mano"** [práctica `BusquedaSemanticaMain`]: se calcula el coseno de la consulta con cada documento y se queda el máximo. Es una búsqueda **lineal, O(n)**. Un vector store real usa índices aproximados (ANN, p. ej. HNSW) para no recorrer todo [complemento].
- **`InMemoryEmbeddingStore`** [práctica]: vector store de LangChain4j que vive en la RAM del proceso. Se pierde al terminar el programa y sirve para pruebas. Se reemplaza por una BD vectorial (Qdrant, pgvector, Chroma…) sin cambiar el resto del código, porque todas implementan `EmbeddingStore`. Walls-AI usa **Qdrant** en Docker.
  - `add(id, embedding, TextSegment)`: guarda el vector **y** el texto original. El vector sirve para buscar y el texto es lo que se mete en el prompt.
  - `EmbeddingSearchRequest.builder().queryEmbedding(…).maxResults(k).minScore(…)`: top-k con umbral opcional.
- **Score ≠ coseno**: `InMemoryEmbeddingStore` devuelve `score = (coseno + 1) / 2` (`RelevanceScore.fromCosineSimilarity`), que va de 0 a 1. En la práctica, el coseno 0,9121 sale como score **0,9560**. Por eso `BusquedaSemanticaMain` y `InMemoryEmbeddingStoreMain` muestran números distintos para el mismo documento. Un `minScore` se expresa en esta escala.
- **Cosine distance** [libro 4.2]: `1 − coseno`, rango [0, 2]. Algunos stores ordenan por distancia (menor = más parecido) en lugar de por similitud. Son tres escalas que conviene no confundir: similitud [−1, 1], score de LangChain4j [0, 1] y distancia [0, 2].

**En Java** [práctica, resultados reales con e5 y prefijos]:
```java
InMemoryEmbeddingStore<TextSegment> store = new InMemoryEmbeddingStore<>();
for (String doc : documentos)
    store.add("doc" + (store.size() + 1), model.embed("passage: " + doc).content(), TextSegment.from(doc));

var request = EmbeddingSearchRequest.builder()
        .queryEmbedding(model.embed("query: programacion orientada a objetos").content())
        .maxResults(2)                                        // top-k
        .build();
for (var m : store.search(request).matches())
    System.out.printf("%.4f %s%n", m.score(), m.embedded().text());
// 0.9560  Java es un lenguaje de programacion orientado a objetos   (coseno 0.9121)
// 0.9205  Los embeddings representan texto como vectores            (coseno 0.8410)
```

**Leer en el libro.** Walls-AI 4.1 (fig. 4.1) y 4.2 · LangChain cap. 4 *Components of a RAG system* y *From embeddings to search*.

**Preguntas de repaso.** 1.1 · 1.2 · 1.3 · 1.4

---

## 2. Memoria conversacional  [práctica 03.langchain4j] [libro: Walls-AI, cap. 5.1–5.3]
**Resumen.** Los LLM son **stateless**: cada petición empieza de cero. Para conversar, la aplicación guarda los mensajes user y assistant en una **ChatMemory** y los **reenvía en cada petición**. La memoria tiene un límite (ventana) para no disparar el costo ni desbordar la context window.

**Conceptos clave.** stateless · ChatMemory · MessageWindowChatMemory · ventana de mensajes · eviction · conversation ID · advisor

**Explicación.**
```
Turno 1 envía:  [system] [user: "¿Qué es Java?"]
Turno 2 envía:  [system] [user: "¿Qué es Java?"] [assistant: "Java es…"] [user: "¿Y quién lo creó?"]
                         └───────────── historial desde la ChatMemory ─────────────┘
```
- **Sin memoria**, "¿Y quién lo creó?" no tiene referente: el LLM no sabe a qué se refiere "lo" [libro 5.1, ejemplo "Is it ever orange?"].
- **`MessageWindowChatMemory`** [práctica]: ventana deslizante de N mensajes. Si no hay espacio, desaloja el más antiguo.
  - El **SystemMessage cuenta** dentro de los N, pero **nunca se desaloja**: se elimina siempre el mensaje siguiente al system.
  - Si se desaloja un `AiMessage` que pedía tools, también se borran sus `ToolExecutionResultMessage` huérfanos (U4).
  - Con `maxMessages(3)` (la práctica) caben system + 2 mensajes: al enviar la pregunta nueva solo queda la respuesta anterior, sin la pregunta que la originó, y el modelo "olvida" casi de inmediato. Sirve para **ver** la eviction; para conversar, usar ~10–20.
- **Coste creciente** [libro 5.2.2 + práctica]: cada turno reenvía el historial, así que los tokens de entrada crecen. `Result<String>.tokenUsage()` lo muestra en la práctica.
- **Spring AI** [libro 5.1–5.2]: la memoria se implementa como **advisor**, un interceptor que modifica el prompt antes de enviarlo:
  | Advisor | Cómo mete el historial |
  |---|---|
  | `MessageChatMemoryAdvisor` | Como mensajes user/assistant separados (igual que LangChain4j) |
  | `PromptChatMemoryAdvisor` | Como texto dentro del mensaje system (sección MEMORY), para modelos sin roles |
  | `VectorStoreChatMemoryAdvisor` | Guarda el historial en un vector store y recupera solo los fragmentos parecidos a la pregunta (RAG sobre la conversación) |
  Por defecto, `MessageWindowChatMemory` usa un `ChatMemoryRepository` en memoria (un `Map`), que **no sobrevive a un reinicio** → memoria persistente en la sem. 12.
  Por defecto, la ventana es de los 20 mensajes más recientes [libro 5.2.3]; se cambia con `maxMessages(…)` al definir el bean `ChatMemory`.
- **Conversation ID** [libro 5.3]: con varios usuarios, cada conversación necesita su propia memoria. Spring AI la indexa con `CONVERSATION_ID` (por defecto `"default"`). En LangChain4j, el equivalente es `chatMemoryProvider(id -> …)` más un parámetro `@MemoryId` [complemento].

**En Java** [práctica]:
```java
@SystemMessage("Responde de manera concisa y clara a las preguntas que se te hagan.")
interface MiChat {
    Result<String> chat(String mensaje);          // Result: contenido + tokenUsage + finishReason
}

ChatMemory memory = MessageWindowChatMemory.builder().maxMessages(3).build();
MiChat chat = AiServices.builder(MiChat.class).chatModel(chatModel).chatMemory(memory).build();

Result<String> r = chat.chat("¿Qué es Java?");
System.out.println(r.tokenUsage() + " " + r.content());
```

**Leer en el libro.** Walls-AI 5.1–5.3 (fig. 5.1; JSON de los prompts en 5.2.2) · 5.4 (memoria persistente) · LangChain cap. 3 *Understanding memory mechanisms*.

**Preguntas de repaso.** 2.1 · 2.2 · 2.3
