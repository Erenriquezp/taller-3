# U2 · Generación de Texto

---

## 1. Invocar un LLM desde Java: ChatModel  [práctica 03.langchain4j] [libro: Walls-AI, cap. 3.1]
**Resumen.** Un LLM remoto se consume por HTTP. `OpenAiChatModel` habla el protocolo de la API de OpenAI, que se volvió un estándar de facto: con solo cambiar `baseUrl` sirve para otros proveedores compatibles, como **Groq**, que es el que usa la clase. El modelo es `openai/gpt-oss-120b`, un modelo de pesos abiertos alojado en Groq.

**Conceptos clave.** provider · API compatible con OpenAI · base URL · API key · model name · maxTokens · log de request/response · stateless

**Explicación.**
```
Java (LangChain4j)                         Groq (https://api.groq.com/openai/v1)
OpenAiChatModel.chat("¿qué es…?") ──POST /chat/completions──▶ {"model": "openai/gpt-oss-120b",
                                                               "messages": [{"role": "user", …}],
                                                               "max_tokens": 1000}
              ◀──────── JSON: choices[0].message.content + usage (tokens) ────────
```
- **Builder** [práctica]: `baseUrl`, `apiKey`, `modelName`, `maxTokens` (tope de tokens **de salida**; si se alcanza, la respuesta se corta) y `logRequests/logResponses`, que imprimen el JSON enviado y recibido. Ese log es la forma más directa de ver los roles, el contexto y los tokens (Walls-AI usa Logbook para lo mismo, recuadro de 3.3).
- **El LLM no guarda estado** [libro: Walls-AI 5 (intro)]: cada `chat()` es una petición independiente. La "memoria" la simula el cliente reenviando el historial (U3 §2).
- **API key** [complemento]: es una credencial con costo asociado. Se lee de una variable de entorno (`GROQ_API_KEY`) y nunca se escribe en el código.

**LangChain4j ↔ Spring AI** [práctica + libro: Walls-AI 3, 4.2, 5.2]:
| Concepto | LangChain4j | Spring AI (Walls-AI) |
|---|---|---|
| Cliente de chat | `ChatModel` (`OpenAiChatModel`) · `chat(String)` | `ChatClient` · `prompt().user(…).call().content()` |
| Interfaz declarativa | `AiServices.create(Interfaz.class, model)` | No hay equivalente directo: se usa `ChatClient` con fluent API |
| Mensaje de sistema | `@SystemMessage("…")` | `.system(spec -> spec.text(…))` |
| Placeholders | `{{variable}}` + `@V("variable")` | `{variable}` + `.param("variable", valor)` (StringTemplate) |
| Plantilla en archivo | `@SystemMessage(fromResource = "…")` | `.st` en `resources/` + `@Value("classpath:…") Resource` |
| Salida estructurada | El método de la interfaz devuelve un `record`/POJO | `.call().entity(Answer.class)` |
| Streaming | `StreamingChatModel` + `StreamingChatResponseHandler` | `.stream().content()` → `Flux<String>` |
| Memoria | `MessageWindowChatMemory` en `AiServices.builder().chatMemory(…)` | `MessageChatMemoryAdvisor` + `MessageWindowChatMemory` |
| Vector store | `EmbeddingStore` (`InMemoryEmbeddingStore`) | `VectorStore` (Qdrant, pgvector, …) |
| Tools (U4 §1) | `@Tool` + `AiServices.builder().tools(obj)` | `@Tool` + `.defaultTools(obj)` / `.tools(obj)` |
| Configuración del modelo | Builder en código (`baseUrl`, `apiKey`, `modelName`) | `application.yml` (`spring.ai.openai.*`) + autoconfiguración (§6) |

**En Java** [práctica]:
```java
OpenAiChatModel chatModel = OpenAiChatModel.builder()
        .baseUrl("https://api.groq.com/openai/v1")
        .apiKey(System.getenv("GROQ_API_KEY"))
        .modelName("openai/gpt-oss-120b")
        .maxTokens(1000)
        .logRequests(true).logResponses(true)   // logback en el classpath para verlos
        .build();
String respuesta = chatModel.chat("¿Qué es LangChain4j?");
```

**Leer en el libro.** Walls-AI 3.1 (de la concatenación de strings a la plantilla) · cap. 1.2 *Choosing a model*.

**Preguntas de repaso.** 1.1 · 1.2

---

## 2. AI Services: prompt templates, roles y contexto  [práctica] [libro: Walls-AI, cap. 3.1–3.3]
**Resumen.** Un **AI Service** es una interfaz Java anotada: LangChain4j genera la implementación, que arma los mensajes, llama al modelo y convierte la respuesta al tipo de retorno. `@SystemMessage` define las instrucciones de la aplicación (rol *system*) y `@UserMessage` es la **plantilla** del mensaje del usuario, con placeholders `{{x}}` que se llenan con los parámetros anotados con `@V("x")`.

**Conceptos clave.** prompt template · placeholder · roles (system, user, assistant, tool) · prompt stuffing · hallucination · prompt engineering

**Explicación.**
- **Prompt template** [libro 3.1]: texto fijo con huecos que se rellenan en cada llamada. Evita armar el prompt concatenando strings y concentra el prompt en un solo lugar, más fácil de mantener y de mejorar con *prompt engineering* (darle un rol: "Eres un asistente…"; pedirle que diga "No sé" si no sabe).
- **Roles** [libro 3.3]: los LLM tipo chat reciben una **lista de mensajes**, cada uno con un rol:
  | Rol | Quién lo escribe | En la práctica |
  |---|---|---|
  | system | La aplicación: instrucciones de comportamiento | `@SystemMessage` |
  | user | El usuario (o la app en su nombre) | parámetro del método o `@UserMessage` |
  | assistant | El LLM: respuestas previas | lo agrega la memoria (U3 §2) |
  | tool | Resultados de herramientas | U4 |
  Separar las instrucciones (system) de la pregunta (user) suele dar mejores respuestas, y el efecto crece cuando los prompts se vuelven complejos. Si un proveedor no soporta el rol system, Spring AI pega su texto en el mensaje user (Walls-AI, nota de 3.3).
- **Cómo arma LangChain4j los mensajes** [práctica]:
  ```
  interface AsistenteProgramacion             @SystemMessage a nivel de interfaz → vale para todos sus métodos
    responderPregunta(String pregunta)        sin @UserMessage: el argumento ES el mensaje user
    @UserMessage("Responde: {{pregunta}} … contexto: {{contexto}}")
    consultar(@V("pregunta") …, @V("contexto") …)   plantilla: @V enlaza cada parámetro con su {{placeholder}}
  ```
  Petición resultante: `[{role: system, …instrucciones…}, {role: user, "Responde la pregunta: ¿qué es Springboot? …"}]`.
- **Prompt stuffing** [libro 3.2]: meter información extra en el prompt para que el LLM responda sobre algo que **no vio al entrenar**. Es un "examen a libro abierto". Es lo que hace `consultar(pregunta, contexto)`, y es el paso previo a RAG.
  - **Hallucination** [libro 3.1.2]: si el modelo no conoce el tema, puede inventar una respuesta convincente aunque el prompt diga "si no sabes, di No sé". Las salidas son entrenar un modelo, hacer fine-tuning o **dar contexto en el prompt**, que es lo más barato y lo único inmediato.
  - **Costo** [libro 3.2]: más contexto = más tokens de entrada. En el ejemplo del libro, 75 tokens sin contexto frente a 315 con un fragmento de reglas. Además puede no caber en la *context window* (GPT-4o: 128K). RAG (U3) resuelve esto metiendo **solo los fragmentos relevantes**.

**En Java** [práctica]:
```java
@SystemMessage("""
        Eres un asistente de programación… Si no sabes la respuesta, di "No sé"…
        Responde maximo con un párrafo de 5 lineas.""")
public interface AsistenteProgramacion {
    String responderPregunta(String pregunta);

    @UserMessage("""
            Responde la pregunta: {{pregunta}}
            Si no sabes la respuesta, utiliza el siguiente contexto para responder: {{contexto}}""")
    String consultar(@V("pregunta") String pregunta, @V("contexto") String contexto);
}

var asistente = AiServices.create(AsistenteProgramacion.class, chatModel);
asistente.consultar("¿Qué requisitos hay para obtener el título…?", contexto);
```

**Leer en el libro.** Walls-AI 3.1–3.3 (fig. 3.1–3.3). Prompt Engineering Guide (promptingguide.ai), que Walls recomienda. LangChain cap. 3 *Prompt engineering*.

**Preguntas de repaso.** 2.1 · 2.2 · 2.3 · 2.4

---

## 3. Salida estructurada (structured output)  [práctica] [libro: Walls-AI, cap. 3.4.2]
**Resumen.** Si el método de un AI Service devuelve un `record` en vez de `String`, LangChain4j obtiene del LLM un **JSON** con la forma de ese tipo y lo deserializa. Sirve para *extracción de información*: texto libre → objeto Java.

**Conceptos clave.** structured output · format instructions · JSON schema · output parser · extracción

**Explicación.** Hay dos mecanismos, y el framework elige uno:
1. **Instrucciones en el prompt** (lo que ocurre en la práctica): se añade al mensaje user `You must answer strictly in the following JSON format: {"nombre": (type: string), …}` y después se parsea la respuesta. Spring AI hace lo mismo con `.entity(Answer.class)` ("Your response should be in JSON format… Here is the JSON Schema…").
2. **JSON schema nativo** (`response_format` de la API): solo si el modelo declara la capacidad `RESPONSE_FORMAT_JSON_SCHEMA` (en `OpenAiChatModel`: `.supportedCapabilities(…)` y opcionalmente `.strictJsonSchema(true)`). El proveedor **obliga** al modelo a cumplir el esquema [complemento].
- **Por qué puede fallar** [libro 3.4.2]: con el mecanismo 1, el formato es solo una petición. Un modelo que no la cumple devuelve texto no-JSON y el parseo lanza una excepción. Los modelos grandes la cumplen mejor que los pequeños (Walls cita a Mistral 7B como ejemplo de modelo que no la cumple).
- **Listas** [libro]: en Spring AI, `entity(new ParameterizedTypeReference<List<String>>() {})`. Hace falta el `ParameterizedTypeReference` porque con *type erasure* `List<String>.class` no existe.
- En la práctica, la instrucción "Devuelve la información en formato JSON…" del `@UserMessage` es redundante: LangChain4j ya añade el formato.

**En Java** [práctica]:
```java
record Persona(String nombre, int edad, String ciudad) {}

interface Extractor {
    @UserMessage("Eres un extractor… extrae su nombre, edad y ciudad. {{texto}}")
    Persona extraerInformacionContacto(@V("texto") String texto);
}

Persona p = AiServices.builder(Extractor.class).chatModel(chatModel).build()
        .extraerInformacionContacto("Juan Pérez es un ingeniero de software de 30 años que vive en Madrid.");
// Persona[nombre=Juan Pérez, edad=30, ciudad=Madrid]
```

**Leer en el libro.** Walls-AI 3.4.2.

**Preguntas de repaso.** 3.1 · 3.2

---

## 4. Streaming de la respuesta  [práctica] [libro: Walls-AI, cap. 3.4.3]
**Resumen.** El modelo genera token a token (autorregresivo, U1 §5). Con streaming, el servidor envía cada fragmento apenas se genera, en lugar de esperar la respuesta completa. Mejora la **latencia percibida**: el usuario ve texto enseguida (efecto "está escribiendo").

**Conceptos clave.** streaming · callback · partial response · Flux · SSE (`text/event-stream`) · NDJSON

**Explicación.**
```
chatModel.chat(prompt, handler)  ── retorna de inmediato (asíncrono)
     │
     ├─ onPartialResponse("Lang")   ┐
     ├─ onPartialResponse("Chain")  │ llegan en otro hilo, a medida que se generan
     ├─ onPartialResponse("4j es…") ┘
     ├─ onCompleteResponse(ChatResponse)  ── respuesta completa + metadatos (tokens, finish reason)
     └─ onError(Throwable)
```
- **LangChain4j** [práctica]: `OpenAiStreamingChatModel` y un `StreamingChatResponseHandler` con tres callbacks. Como `chat()` no bloquea, `main` tiene que **esperar**: si no, podría terminar antes de que lleguen los fragmentos. La práctica usa un `AtomicInteger` que el handler decrementa al completar o fallar, y `main` hace polling con `Thread.sleep(100)`. Funciona; la alternativa idiomática es un `CountDownLatch` o un `CompletableFuture` que el handler completa [complemento].
- **Spring AI** [libro]: `.stream().content()` devuelve un `Flux<String>` (Project Reactor). En un endpoint web: `text/event-stream` (SSE; cada fragmento llega como `data:…`) o `application/ndjson` (un JSON por línea, sin prefijo).
- **Trade-off** [complemento]: con streaming no se puede validar ni parsear la respuesta completa (p. ej. JSON estructurado, §3) hasta el final.

**En Java** [práctica]:
```java
public class MyStreamingChatResponseHandler implements StreamingChatResponseHandler {
    public void onPartialResponse(String partial)        { System.out.print(partial); }
    public void onCompleteResponse(ChatResponse complete) { System.out.println(); count.getAndDecrement(); }
    public void onError(Throwable error)                  { System.err.println(error.getMessage()); count.getAndDecrement(); }
}
```

**Leer en el libro.** Walls-AI 3.4.3 · Walls-Spring 6e, capítulo de Reactor (Flux/Mono) si hace falta.

**Preguntas de repaso.** 4.1 · 4.2

---

## 5. Metadatos: uso de tokens  [práctica]
**Resumen.** Además del texto, la respuesta trae **metadatos**. El más usado es `TokenUsage`: tokens de entrada (prompt), de salida (completion) y total. Es lo que se factura y lo que hay que vigilar frente a la context window.

**Explicación.**
- En un AI Service, se declara el retorno como `Result<String>` en vez de `String`: `Result.content()` es la respuesta y `Result.tokenUsage()` el consumo [práctica `ChatMemoryMain`].
- Con memoria (U3 §2), los tokens de entrada **crecen en cada turno**, porque se reenvía el historial. Imprimir `tokenUsage()` en el chat de la práctica lo muestra.
- Otros metadatos: `finishReason` (p. ej. `LENGTH` si se cortó por `maxTokens`) y logprobs.

**Leer en el libro.** Walls-AI 3.5 *Working with response metadata*.

**Preguntas de repaso.** 5.1

---

## 6. Spring AI: primera aplicación (ChatClient + REST)  [clase] [práctica 04.spring-ai] [libro: Walls-AI, cap. 1.1–1.2]
**Resumen.** Spring AI es, en el fondo, una **abstracción de cliente** sobre los proveedores de LLM, integrada con Spring Boot: un *starter* trae las dependencias y la **autoconfiguración** crea un `ChatClient.Builder` listo para inyectar. La práctica expone `GET /chat?message=…` y reenvía el mensaje al modelo con `chatClient.prompt().user(message).call().content()`. El proveedor y el modelo se eligen solo en `application.yml`: el código no cambia.

**Conceptos clave.** Spring Boot starter · autoconfiguración · BOM · `ChatClient.Builder` · fluent API · `application.yml` · API compatible con OpenAI · modelos locales (Ollama, llama.cpp) · no determinismo

**Explicación.**
```
curl localhost:8090/chat?message=hola
   │
   ▼
ChatController (@RestController) ── ChatClient ── autoconfig. spring-ai-starter-model-openai
                                                     │  lee spring.ai.openai.* de application.yml
                                                     ▼
                                   POST {base-url}/chat/completions  → Groq (openai/gpt-oss-120b)
```
- **Build** [práctica + libro 1.1.1]: plugin de Spring Boot, `spring-ai-starter-model-openai` y el **BOM** `spring-ai-bom`, que fija una versión coherente para todos los módulos de Spring AI (por eso los starters van sin versión).
- **`ChatClient`** [libro 1.1.2]: se inyecta el `ChatClient.Builder` (creado por la autoconfiguración) y se llama a `build()`. Flujo fluido: `prompt()` empieza a definir el prompt; `user(…)` agrega un mensaje con rol user (`system(…)` para el rol system, §2); `call()` cierra la definición; `content()` envía y devuelve el texto. `entity(…)` en lugar de `content()` da salida estructurada (§3) y `stream()` en lugar de `call()`, streaming (§4).
- **Configuración** [práctica]: `server.port: 8090` y, bajo `spring.ai.openai`: `base-url`, `api-key` y `chat.model`.
  > ⚠️ **Errores corregidos en el `application.yml` de clase**: (1) `api-key: $(OPENAI_API_KEY)` no es sintaxis de Spring: el placeholder es `${VAR}`; con `$(…)` se enviaba literalmente ese texto como key. (2) Apuntaba a `https://api.openai.com/v1/` con el modelo `openai/gpt-oss-120b`, que es un identificador de **Groq**. Ahora usa Groq, como 03.langchain4j: `base-url: https://api.groq.com/openai/v1` y `api-key: ${GROQ_API_KEY}`.
- **API key** [libro 1.1.2]: nunca en el archivo versionado. Walls propone la variable `SPRING_AI_OPENAI_API_KEY`, que Spring Boot asocia a `spring.ai.openai.api-key` (*relaxed binding*); la práctica usa `${GROQ_API_KEY}` dentro del YAML. Ambas formas funcionan.
- **Versiones: libro frente a clase** [verificado en los jars de la práctica]:
  | | Walls-AI (libro) | Clase (04.spring-ai) |
  |---|---|---|
  | Spring Boot / Spring AI | 3.5.5 / 1.0.3 | 4.2.0 / **2.1.0-M1** (milestone, no estable) |
  | Starter web | `spring-boot-starter-web` | `spring-boot-starter-webmvc` |
  | Propiedad del modelo | `spring.ai.openai.chat.options.model` | `spring.ai.openai.chat.model` |
  | `base-url` | sin `/v1` (Spring AI añade `/v1/chat/completions`) | **con `/v1`**: el módulo usa el SDK oficial de OpenAI (`com.openai:openai-java`), que solo añade `/chat/completions` |
  > ⚠️ En Spring AI 2.x, `chat.options.model` sigue existiendo pero está marcada como **deprecada** (reemplazo: `chat.model`). Si copias configuración del libro, revisa estas propiedades.
- **API compatible con OpenAI** [libro 1.2, recuadro]: Groq, Gemini, vLLM, LiteLLM y Ollama exponen APIs casi compatibles con la de OpenAI, así que el starter de OpenAI sirve para todos cambiando `base-url`, key y modelo. Es lo mismo que hace `OpenAiChatModel` en LangChain4j (§1).
- **Modelos locales** [clase + libro 1.2.2]:
  - **llama.cpp** [clase]: su servidor HTTP (`llama-server`) expone una API compatible con OpenAI, así que se integra igual, apuntando `base-url` al servidor local [complemento: según la documentación de llama.cpp, escucha por defecto en el puerto 8080 y sirve `/v1/chat/completions`; verificar con la versión instalada]. Si ambos usan 8080 chocan con el puerto por defecto de Spring Boot: en la práctica la app va en 8090.
  - **Ollama** [libro]: tiene su propio starter (`spring-ai-starter-model-ollama`), no requiere API key y descarga modelos con `ollama pull gemma:2b`. El rendimiento depende del tamaño del modelo y del hardware.
  - Ventajas: gratis, sin enviar datos a terceros. Costo: hardware y calidad menor en modelos pequeños (ver §3, structured output con modelos pequeños).
- **Cómo elegir modelo** [libro 1.2]: precio (por tokens), context window, datos y fecha de entrenamiento, y capacidades (streaming, tools, U4 §1). Con Spring AI, cambiar de proveedor solo cambia el starter y la configuración.
- **No determinismo y pruebas** [libro 1.1.3–1.1.4]: la misma pregunta da respuestas distintas, así que no se puede hacer `assertEquals` sobre la respuesta del LLM. Walls prueba el servicio con **WireMock**: simula la API de OpenAI con un JSON fijo (`content: "Paris"`) y apunta `spring.ai.openai.base-url` al mock. Para evaluar respuestas reales: cap. 2 (evaluators).
- **GET con query param frente a POST con JSON** [complemento]: la práctica usa `GET /chat?message=` (fácil de probar en el navegador); el libro usa `POST /ask` con `{"question": "…"}` y devuelve un record `Answer`. Para prompts largos, POST evita los límites de la URL y la codificación de caracteres.
- **`static void main` sin `public`** [complemento]: Java 25 permite métodos `main` no públicos y sin `String[]` (JEP 512). `SpringMain` arranca bien con `./gradlew bootRun` (verificado).

**En Java** [práctica]:
```java
@RestController
public class ChatController {
    final ChatClient chatClient;
    public ChatController(ChatClient.Builder builder) {   // inyectado por la autoconfiguración
        this.chatClient = builder.build();
    }

    @GetMapping(path = "/chat")
    public String chat(@RequestParam String message) {
        return chatClient.prompt().user(message).call().content();
    }
}
```
```yaml
spring:
  ai:
    openai:
      base-url: https://api.groq.com/openai/v1
      api-key: ${GROQ_API_KEY}
      chat:
        model: openai/gpt-oss-120b
```
Ejecutar: `GROQ_API_KEY=… ./gradlew :04.spring-ai:bootRun` y `curl "localhost:8090/chat?message=hola"`.

**Leer en el libro.** Walls-AI 1.1 (proyecto, `ChatClient`, API key, test con WireMock) · 1.2 (elegir modelo, OpenAI/Azure, Ollama) · Walls-Spring 6e cap. 1 (Spring Boot) y cap. 7 (REST) si hace falta.

**Preguntas de repaso.** 6.1 · 6.2 · 6.3 · 6.4
