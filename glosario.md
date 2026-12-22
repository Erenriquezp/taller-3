# Glosario

| Término (EN) | Definición breve | Unidad |
|---|---|---|
| Advisor (Spring AI) | Interceptor del `ChatClient` que modifica el prompt antes de enviarlo (memoria, RAG) | U3 |
| A2A (*Agent to Agent*) | Protocolo abierto (origen: Google) para que los agentes se coordinen entre sí | U2/U4 |
| AG-UI | *Agent–User Interaction Protocol*: protocolo abierto de eventos tipados (ciclo de vida, texto, tools, estado) entre un agente y la interfaz; suele ir por POST + SSE | U2 |
| Agent | Sin definición única: flujo que usa un LLM para lograr un objetivo (Walls); para Anthropic, el que planifica sus pasos con autonomía | U2/U4 |
| AI Service (LangChain4j) | Interfaz Java anotada (`@SystemMessage`, `@UserMessage`, `@V`) cuya implementación genera el framework: arma los mensajes, llama al modelo y convierte la respuesta al tipo de retorno | U2 |
| ANN / HNSW | *Approximate nearest neighbor*: índice de una BD vectorial que encuentra los vectores más cercanos sin comparar con todos, a cambio de algo de exactitud (recall). HNSW = grafo por capas, el estándar | U3 |
| API compatible con OpenAI | API HTTP que imita la de OpenAI (`/chat/completions`, mismo JSON); permite usar el mismo cliente con Groq, Ollama, vLLM o llama.cpp cambiando la URL base | U2 |
| Attention / self-attention | Mecanismo que pondera la importancia de cada token respecto de los demás en la secuencia; capta dependencias lejanas y resuelve ambigüedad | U1 |
| Attention score (ω) | Producto punto query·key, sin normalizar | U1 |
| Attention weight (α) | Score normalizado con softmax; los pesos de una fila suman 1 y se recalculan con cada entrada | U1 |
| Augmented LLM | LLM con retrieval, tools y memoria; bloque básico de los sistemas con agentes (Anthropic) | U2/U4 |
| Autoconfiguración (Spring Boot) | Beans que Spring Boot crea solo según las dependencias del classpath y las propiedades; p. ej. el `ChatClient.Builder` del starter de Spring AI | U2 |
| Autoregressive model | Modelo que usa sus salidas previas como entrada para predecir la siguiente (GPT) | U1 |
| BERT | *Bidirectional Encoder Representations from Transformers*: solo encoder, entrenado con masked word prediction; orientado a comprensión y clasificación | U1 |
| BOM (bill of materials) | Dependencia que fija versiones coherentes para un conjunto de módulos (`spring-ai-bom`); los starters se declaran sin versión | U2 |
| Byte pair encoding (BPE) | Tokenización por subpalabras: fusiona iterativamente los pares más frecuentes; vocabulario fijo (GPT-2: 50 257), sin palabras desconocidas | U1 |
| Catastrophic forgetting | Al hacer fine-tuning con datos nuevos, el modelo pierde capacidades que ya tenía; riesgo que RAG evita porque no toca los pesos | U3 |
| Causal (masked) attention | Atención donde cada token solo ve los anteriores; los scores futuros se ponen a −∞ antes del softmax | U1 |
| Chain of Thought (CoT) | Técnica de prompting: pedir el razonamiento paso a paso antes de la respuesta; mejora matemáticas y lógica | U2 |
| ChatClient (Spring AI) | Cliente fluido para chat: `prompt().system(…).user(…).call().content()`; se construye desde el `ChatClient.Builder` autoconfigurado | U2 |
| ChatMemory | Almacén de los mensajes user/assistant que la app reenvía en cada petición para simular memoria; `MessageWindowChatMemory` conserva los últimos N | U3 |
| Chunk | Fragmento de un documento que se indexa en el vector store | U3 |
| Chunk overlap | Tokens del final de un chunk que se repiten al inicio del siguiente para no separar una idea en el borde | U3 |
| CNN | Red convolucional: aplica filtros sobre ventanas locales; paraleliza, pero necesita muchas capas para relacionar tokens lejanos | U1 |
| Context vector (z) | Embedding enriquecido: suma ponderada (por α) de los values de toda la secuencia | U1 |
| Context window | Cantidad máxima de tokens (entrada + salida) que el modelo procesa en una petición; límite del prompt stuffing (GPT-4o: 128K) | U1/U2 |
| Contextual embedding | Vector de un token que depende de las palabras que lo rodean | U1 |
| CopilotKit | Librería de React con componentes de chat listos (`CopilotChat`) que hablan AG-UI con el backend | U2 |
| Corrective RAG (CRAG) | RAG que evalúa los documentos recuperados y, si no sirven, los descarta o busca en otra fuente (p. ej. la web) | U3 |
| Cosine similarity | a·b / (\|a\|\|b\|), rango [−1, 1]; con vectores normalizados es igual al producto punto. Distancia coseno = 1 − similitud | U1/U3 |
| Cross-entropy | Promedio negativo de los log-probs de los tokens correctos; la loss con que se entrena un LLM | U2 |
| Cuantización de vectores | Comprimir los vectores (menos bits por dimensión) para gastar menos memoria a cambio de algo de precisión | U3 |
| Decoder | Parte del transformer que genera la salida token a token | U1 |
| Deep learning | ML con redes neuronales de muchas capas; aprende las features sin extracción manual | U1 |
| DocumentReader / DocumentTransformer (Spring AI) | Interfaces del ETL de RAG: leer un archivo como `Document` (texto + metadatos) y transformarlo (limpiar, trocear, enriquecer) | U3 |
| Dropout | Anulación aleatoria de unidades o pesos de atención durante el entrenamiento, contra el overfitting; los que sobreviven se escalan por 1/(1−p) | U1 |
| Embedding | Mapeo de objetos discretos (palabras, documentos, imágenes) a vectores continuos donde la cercanía refleja similitud | U1 |
| Embedding layer | Matriz entrenable vocab_size × d; el embedding de un token es la fila de su ID (lookup) | U1 |
| Embedding model | Red (normalmente un encoder) que convierte un texto completo en un vector de dimensión fija; p. ej. multilingual-e5-small, 384 dimensiones | U1/U3 |
| Emergent behavior | Capacidad no entrenada explícitamente que surge de la escala (p. ej. traducción en GPT) | U1 |
| Encoder | Parte del transformer que convierte el input completo en vectores con contexto | U1 |
| ETL (en RAG) | Extraer, transformar y cargar: leer documentos → limpiar y trocear → guardar embeddings en el vector store | U3 |
| Few-shot | Resolver una tarea a partir de unos pocos ejemplos dados en el input | U1 |
| Fine-tuning | Entrenamiento adicional de un modelo preentrenado con datos etiquetados (instruction / classification) | U1 |
| finish_reason | Motivo de fin de la respuesta: `stop` (terminó), `length` (cortada por max tokens), `tool_calls` (pide ejecutar tools) | U2/U4 |
| Foundation (base) model | Modelo resultante del pretraining; base para el fine-tuning | U1 |
| Frequency penalty | Opción de generación (−2 a 2 en OpenAI) que resta probabilidad a un token en proporción a cuántas veces ya apareció; Groq aún no la soporta | U2 |
| GenAI | IA que crea contenido nuevo (texto, imagen, audio) con redes profundas | U1 |
| GPT | *Generative Pretrained Transformer*: solo decoder, next-word prediction, unidireccional | U1 |
| Greedy decoding | Elegir siempre el token más probable (argmax); determinista y propenso a repetir | U2 |
| Hallucination | Respuesta inventada pero convincente cuando el modelo no tiene la información | U2 |
| Hidden state | Estado interno que una RNN actualiza en cada paso; en encoder-decoder, el final resume toda la entrada | U1 |
| Hybrid retrieval | Fusionar búsqueda vectorial (dense) y por palabras clave como BM25 (sparse); recupera también siglas y términos exactos | U3 |
| HyDE | *Hypothetical Document Embeddings*: un LLM escribe una respuesta hipotética y se busca con el embedding de esa respuesta | U3 |
| llama.cpp / llama-server | Motor en C/C++ para ejecutar LLMs localmente; `llama-server` expone una API HTTP compatible con OpenAI | U2 |
| LLM | Red neuronal profunda entrenada con texto masivo para predecir el siguiente token; "large" = parámetros y datos | U1 |
| Logits | Puntuaciones sin normalizar que el modelo da a cada token del vocabulario; softmax(logits/T) da las probabilidades del siguiente token | U1/U2 |
| Logprobs | Logaritmo de la probabilidad que el modelo asignó a cada token generado (0 = seguro); `top_logprobs` da las alternativas. Miden la confianza | U2 |
| Max tokens / max completion tokens | Tope de tokens de salida; al alcanzarlo la respuesta se corta (`finish_reason = length`). En OpenAI/Groq, `max_tokens` está deprecado en favor de `max_completion_tokens` | U2 |
| Mean pooling | Promediar los vectores de todos los tokens para obtener un solo vector por frase | U1 |
| MMR | *Maximal Marginal Relevance*: elegir documentos relevantes para la pregunta y a la vez distintos entre sí | U3 |
| Modular RAG | RAG con pasos intercambiables (transformar la pregunta, recuperar, posprocesar, aumentar); en Spring AI, `RetrievalAugmentationAdvisor` | U3 |
| Multi-head attention | Varias atenciones en paralelo con sus propias Wq, Wk y Wv; las salidas se concatenan y se proyectan (out_proj) | U1 |
| NLP | Procesamiento de lenguaje natural | U1 |
| Ollama | Herramienta para ejecutar modelos abiertos en local, gratis y sin API key; Spring AI tiene un starter propio | U2 |
| ONNX | Formato abierto de modelos entrenados; permite ejecutarlos en Java con ONNX Runtime | U1 |
| Parameters (weights) | Valores ajustables de la red, optimizados en el entrenamiento | U1 |
| Payload (Qdrant) | Metadatos JSON guardados con cada vector (*point*); permiten filtrar la búsqueda | U3 |
| Perplexity | e^(cross-entropy): cuántos tokens "duda" el modelo en cada paso; menor es mejor | U2 |
| Positional embedding | Vector de posición sumado al token embedding; absoluto (GPT, aprendido) o relativo | U1 |
| Presence penalty | Opción de generación que resta una cantidad fija a todo token que ya apareció al menos una vez; empuja a temas nuevos. Groq aún no la soporta | U2 |
| Pretraining | Entrenamiento inicial con texto sin etiquetas, prediciendo el siguiente token | U1 |
| Prompt engineering | Mejorar un prompt o plantilla para una tarea concreta (rol, few-shot, CoT, formato); prompt design = prompts generales | U2 |
| Prompt stuffing | Meter información adicional (contexto) en el prompt para que el LLM responda sobre lo que no aprendió | U2 |
| Prompt template | Prompt con placeholders que se rellenan en cada llamada (`{{x}}` en LangChain4j, `{x}` en Spring AI) | U2 |
| Qdrant | BD vectorial open source escrita en Rust: points en collections, REST en 6333 y gRPC en 6334 | U3 |
| Query / Key / Value | Proyecciones de cada embedding con Wq, Wk y Wv: lo que busca, con qué se le encuentra, qué aporta | U1 |
| Query expansion | Generar varias redacciones de la pregunta y buscar con todas (`MultiQueryExpander`) | U3 |
| QuestionAnswerAdvisor (Spring AI) | Advisor que busca en el vector store con la pregunta y agrega los chunks al mensaje user antes de llamar al LLM | U3 |
| RAG | *Retrieval-Augmented Generation*: recuperar información externa relevante y dársela al LLM en el prompt al generar | U1/U3 |
| Re-ranking | Reordenar con un modelo más preciso los documentos ya recuperados | U3 |
| Relevance score (LangChain4j) | (coseno + 1)/2, rango [0, 1]; es el `score()` de `EmbeddingMatch` | U3 |
| RNN | Red recurrente que procesa la secuencia token a token arrastrando un hidden state | U1 |
| Roles (system / user / assistant / tool) | Tipo de cada mensaje del prompt: instrucciones de la app, pregunta del usuario, respuesta del modelo, resultado de una herramienta | U2 |
| Scaled dot-product attention | softmax(QKᵀ/√d_k)·V; el escalado evita la saturación del softmax | U1 |
| Self-consistency | Generar varias respuestas con temperature alta y quedarse con la más frecuente | U2 |
| Self-supervised learning | Aprendizaje donde las etiquetas salen del propio dato (la siguiente palabra) | U1 |
| Semantic chunking | Trocear donde cambia el tema, comparando embeddings de oraciones vecinas | U3 |
| Sharding / replicación | Repartir los datos entre nodos para escalar / copiarlos en varios nodos para tolerar fallos | U3 |
| Similarity threshold | Similitud mínima para que un documento se devuelva; depende del embedding model | U3 |
| SimpleLoggerAdvisor (Spring AI) | Advisor que registra en DEBUG cada request y response del `ChatClient` | U2 |
| SimpleVectorStore (Spring AI) | `VectorStore` en memoria, sin dependencias externas; para prototipos y tests | U3 |
| Sliding window (memoria) | Enviar solo los N mensajes más recientes del historial; acota el costo pero olvida lo antiguo (≠ elegir por relevancia, que es RAG) | U2/U3 |
| Softmax | e^xi / Σ e^xj: convierte scores en pesos positivos que suman 1 | U1 |
| Special tokens | Tokens de control: `<\|endoftext\|>` (separa documentos), `<\|unk\|>` (fuera del vocabulario) | U1 |
| SSE (*Server-Sent Events*) | Respuesta HTTP abierta (`text/event-stream`) por la que el servidor envía bloques `data:`; un solo sentido (WebSocket es bidireccional) | U2 |
| Stateless (LLM) | El modelo no recuerda peticiones anteriores; cada llamada es independiente | U2/U3 |
| Stop sequence | Texto que, al generarse, detiene la generación; no se incluye en la respuesta (máx. 4 en OpenAI/Groq) | U2 |
| Streaming | Recibir la respuesta fragmento a fragmento mientras se genera | U2 |
| StringTemplate (`.st`) | Motor de plantillas que usa Spring AI para los prompt templates (`{variable}`); valida por defecto que no falten variables | U2 |
| Structured output | Pedir la respuesta como JSON con un esquema y convertirla a un objeto Java | U2 |
| Temperature | Divide los logits antes del softmax: T < 1 concentra la probabilidad en el más probable, T > 1 la aplana. Rango 0–2 en OpenAI/Groq | U2 |
| Token | Unidad básica de texto que procesa el modelo (palabra, subpalabra, signo) | U1 |
| Token ID | Entero que identifica un token en el vocabulario | U1 |
| Token usage | Metadato con los tokens de entrada, salida y total de una llamada; base del costo | U2 |
| Tokenization | Dividir texto en tokens | U1 |
| Tool / function calling | El LLM recibe la descripción de funciones (nombre, descripción, JSON Schema) y pide ejecutarlas; la app las ejecuta y le reenvía el resultado (mensaje `tool`). El LLM nunca ejecuta código | U4 |
| Tool definition | Nombre + descripción + JSON Schema de parámetros de una tool; es lo único que el LLM ve para decidir usarla | U4 |
| Top-k (retrieval) | Número de resultados más similares que devuelve el vector store (≠ top-k sampling, u2 §5) | U3 |
| Top-k sampling | Muestrear solo entre los k tokens más probables (los demás a −∞ y se renormaliza). No existe en la API de OpenAI | U2 |
| Top-p (nucleus sampling) | Muestrear solo entre el conjunto mínimo de tokens cuya probabilidad acumulada llega a p; el número de candidatos se adapta | U2 |
| Transformer | Arquitectura encoder-decoder basada en atención ("Attention Is All You Need", 2017) | U1 |
| Vector store / embedding store | BD que guarda vectores + texto + metadatos y busca por similitud (Qdrant, pgvector, `InMemoryEmbeddingStore`) | U3 |
| Vocabulary | Mapeo token único → token ID | U1 |
| Word2Vec | Método de embeddings estáticos (un vector por palabra) basado en predecir el contexto | U1 |
| Zero-shot | Resolver una tarea sin ejemplos previos | U1 |
