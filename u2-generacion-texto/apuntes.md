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
- **API key** [complemento]: es una credencial con costo asociado. Se lee de una variable de entorno (`GROQ_API_KEY`) y nunca se escribe en el código. Se crea en https://console.groq.com/keys.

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
- **Tipos de prompt** [clase]: **simple** (una sola pregunta directa, que el modelo responde con lo que aprendió al entrenar) y **con contexto** (se le añade información para que responda con más precisión o sobre algo que no conoce: el *prompt stuffing* de más abajo).
- **Prompt template** [libro 3.1]: texto fijo con huecos que se rellenan en cada llamada. Evita armar el prompt concatenando strings y concentra el prompt en un solo lugar, más fácil de mantener y de mejorar con *prompt engineering* (darle un rol: "Eres un asistente…"; pedirle que diga "No sé" si no sabe).
- **Roles** [libro 3.3]: los LLM tipo chat reciben una **lista de mensajes**, cada uno con un rol:
  | Rol | Quién lo escribe | LangChain4j | Spring AI [clase] |
  |---|---|---|---|
  | system | La aplicación: instrucciones de comportamiento, reglas y límites | `@SystemMessage` | `SystemMessage` · `.system(…)` |
  | user | El usuario (o la app en su nombre) | parámetro del método o `@UserMessage` | `UserMessage` · `.user(…)` |
  | assistant | El LLM: respuestas previas | lo agrega la memoria (U3 §2) | `AssistantMessage` |
  | tool | Resultados de herramientas | U4 §1 | `ToolResponseMessage` |
  > ⚠️ Las notas de clase listan solo system, user y assistant; el libro (3.3) y la API incluyen también **tool** (U4 §1).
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
- Otros metadatos: `finishReason` (p. ej. `LENGTH` si se cortó por `maxTokens`), id y modelo de la respuesta, y logprobs (probabilidad de cada token generado).
- **Spring AI** [libro 3.5 + clase]: en vez de `content()`, `call().chatResponse()` devuelve el `ChatResponse` completo; `call().responseEntity(Answer.class)` devuelve a la vez la entidad (§3) y el `ChatResponse`. Los metadatos están en `chatResponse.getMetadata()`: `getUsage()` → `getPromptTokens()`, `getCompletionTokens()`, `getTotalTokens()`. Sirven para monitoreo, logging y estimar costos (cap. 9: observabilidad).
  ```java
  ChatResponse r = chatClient.prompt().user(pregunta).call().chatResponse();
  Usage u = r.getMetadata().getUsage();
  log.info("tokens: prompt={}, generation={}, total={}", u.getPromptTokens(), u.getCompletionTokens(), u.getTotalTokens());
  String texto = r.getResult().getOutput().getText();
  ```
- **No todos los proveedores reportan uso** [libro 3.5]: Walls señala que Ollama (local) y Mistral no lo devuelven; OpenAI, Anthropic y Google sí. Groq sí devuelve `usage` [complemento].
- **Logprobs** [complemento, doc. de Groq consultada el 2026-12-05]: hay que pedirlos (`logprobs: true`) y **Groq no los soporta**: responde 400 si se envían.

**Leer en el libro.** Walls-AI 3.5 *Working with response metadata* (listado 3.9).

**Preguntas de repaso.** 5.1 · 5.2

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
  > ⚠️ En Spring AI 2.x, **todas** las `spring.ai.openai.chat.options.*` siguen existiendo pero están **deprecadas**: el reemplazo es la misma propiedad sin `options` (`chat.model`, `chat.temperature`, `chat.top-p`, `chat.max-tokens`…), verificado en los metadatos de configuración del jar 2.1.0-M1. Si copias configuración del libro, revisa estas propiedades.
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

---

## 7. Prompt templates en Spring AI: archivos `.st`, system y user  [clase] [práctica 05.spring-prompt] [libro: Walls-AI, cap. 3.1–3.3]
**Resumen.** La práctica separa el prompt del código: el mensaje system (rol, reglas y el sílabo como contexto) y el user (`La pregunta es: {pregunta}`) viven en archivos StringTemplate (`.st`) bajo `resources/prompts/`, se inyectan como `Resource` y se rellenan con `.param(…)`. Expone `POST /chat` con `{"message": "…"}`. Un `SimpleLoggerAdvisor` registra cada request y response.

**Conceptos clave.** StringTemplate (`.st`) · `{placeholder}` · `@Value("classpath:…") Resource` · `.system(spec -> …)` / `.user(spec -> …)` · `.param()` · `defaultAdvisors` · `SimpleLoggerAdvisor` · prompt con contexto · "No tengo información al respecto"

**Explicación.**
```
POST /chat {"message": "¿Qué temas tiene la unidad 1?"}
   │
ChatController ── system-prompt.st (sin params: va tal cual) ──────────▶ SystemMessage
               └─ user-prompt.st "La pregunta es: {pregunta}" + param ─▶ UserMessage "La pregunta es: ¿Qué temas…?"
                              │
                SimpleLoggerAdvisor (DEBUG: request/response) ─▶ OpenAiChatModel ─▶ Groq
```
JSON enviado, capturado con un servidor simulado [verificado]: `messages: [{role: system, content: "Eres un asistente virtual…SILABOS…"}, {role: user, content: "La pregunta es: …"}]`, sin `temperature` (se usa el valor por defecto del proveedor; en el libro aparece `0.7` porque así lo configuró Spring AI 1.0).
- **Plantilla como archivo** [libro 3.1.2]: `.st` es StringTemplate, no Smalltalk. El nombre de carpeta y archivo es libre. `text()` acepta `String` o `Resource`, así que pasar de una constante a un archivo no cambia el código de la llamada.
- **Placeholders** [libro 3.1.1 + verificado en el código de 2.1.0-M1]: `{x}` en el texto y `.param("x", valor)`. El renderizador (`StTemplateRenderer`) valida por defecto en modo `THROW`: si falta un valor, lanza `IllegalStateException: Not all variables were replaced in the template. Missing variable names are: [x]`.
  > ⚠️ **Errata del libro**: el listado 3.2 usa `{game}` en la plantilla pero pasa `.param("gameTitle", …)`. Con la validación por defecto, ese código lanza la excepción anterior. En 3.1.2 ya usa `{gameTitle}` correctamente.
- **El system se renderiza solo si tiene params** [verificado en `DefaultChatClientUtils`]: sin `.param()`, el texto va literal. Si se le agregan params, cualquier `{…}` literal del texto (p. ej. un ejemplo JSON) se interpretaría como placeholder y fallaría la validación.
- **Orden de los mensajes** [libro 3.3 + verificado]: da igual en qué orden se llamen `.system()` y `.user()`: Spring AI arma la lista como system → historial (si hay memoria) → user.
- **Prompt con contexto y "No sé"** [clase + libro 3.1.2–3.2]: el system pide responder "No tengo información al respecto" si el sílabo no cubre la pregunta. Es la técnica de Walls (decir "I don't know"), y sigue sin ser garantía: el modelo puede alucinar igual (§2). Meter el sílabo en el system es **prompt stuffing**; con muchos sílabos no cabría ni convendría por costo → RAG (U3).
- **`SimpleLoggerAdvisor`** [práctica + complemento]: advisor (interceptor del `ChatClient`, ver U3 §2) que escribe `request: …` y `response: …` en nivel DEBUG; por eso el `application.yml` sube a DEBUG el logger `org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor`. Muestra los objetos `Prompt`/`ChatResponse` de Spring AI, no el JSON HTTP; para el JSON crudo Walls usa Logbook (recuadro de 3.3).
- **Inyección por campo** [complemento]: los `Resource` con `@Value` en campos se asignan **después** del constructor. Por eso no se pueden usar en el constructor (p. ej. `builder.defaultSystem(systemPrompt)` recibiría `null`). Para eso, recibirlos como parámetros del constructor: `ChatController(ChatClient.Builder b, @Value("classpath:/prompts/system-prompt.st") Resource sys)`.
- **Correcciones a la práctica**: (1) la API key estaba escrita en `application.yml` → ahora `${GROQ_API_KEY}`; (2) un body sin `message` daba 500 (`.param()` no acepta `null`) → ahora 400; (3) el system mencionaba la sección "SILABOS" pero la cabecera decía "SILABO" → unificado (que el nombre coincida ayuda al modelo a ubicar el contexto).
- **Probar en Windows** [verificado]: con `curl -d '{"message":"¿…?"}'` en Git Bash, los acentos pueden no viajar en UTF-8 y Spring responde 400 (`Invalid UTF-8 start byte`). Usar `--data-binary @body.json` con el archivo en UTF-8, o Postman.

**En Java** [práctica]:
```java
@Value("classpath:/prompts/system-prompt.st") Resource systemPrompt;
@Value("classpath:/prompts/user-prompt.st")   Resource userPrompt;   // "La pregunta es: {pregunta}"

public ChatController(ChatClient.Builder builder) {
    this.chatClient = builder.defaultAdvisors(new SimpleLoggerAdvisor()).build();
}

@PostMapping("/chat")
public String chat(@RequestBody ChatRequest request) {        // record ChatRequest(String message)
    return chatClient.prompt()
            .system(s -> s.text(systemPrompt))
            .user(u -> u.text(userPrompt).param("pregunta", request.message()))
            .call()
            .content();
}
```
Ejecutar: `GROQ_API_KEY=… ./gradlew :05.spring-prompt:bootRun`.

**Leer en el libro.** Walls-AI 3.1 (listados 3.1–3.2, fig. 3.2) · 3.1.2 (`.st` como recurso) · 3.3 (fig. 3.3, JSON con roles separados, recuadro Logbook).

**Preguntas de repaso.** 7.1 · 7.2 · 7.3 · 7.4

---

## 8. Configuración de generación: temperature, top-p, top-k, penalties, stop, max tokens  [clase] [libro: Walls-AI, cap. 3.4.1] [libro: Raschka, cap. 5.3]
**Resumen.** El modelo no "elige" la siguiente palabra: produce **logits** para todo el vocabulario, softmax los convierte en probabilidades y se **sortea** un token según ellas (decoding). Las opciones de generación cambian ese sorteo: temperature cambia la forma de la distribución, top-k y top-p recortan los candidatos, las penalties castigan repeticiones, y stop y max tokens deciden cuándo parar.

**Conceptos clave.** logits · decoding strategy · greedy decoding (argmax) · muestreo multinomial · temperature scaling · top-k sampling · top-p (nucleus) sampling · frequency/presence penalty · stop sequence · max tokens · `ChatOptions`

**Explicación.**
```
logits ──(÷T)──▶ softmax ──▶ probabilidades ──[top-k / top-p: recorta y renormaliza]──▶ sorteo ──▶ token
                                                                                          │
              se repite token a token hasta: stop sequence · token de fin · max tokens ◀──┘
```
- **Greedy frente a muestreo** [Raschka 5.3]: elegir siempre el más probable (`argmax`, *greedy decoding*) da siempre el mismo texto y tiende a repetir lo memorizado. Muestrear en proporción a la probabilidad (multinomial) da variedad: en el ejemplo de Raschka, "forward" sale ~57 % de las veces y "toward" ~36 %.
- **Temperature** [Raschka 5.3.1 + Walls]: divide los logits por T antes del softmax: `p_i = softmax(z_i / T)`.
  | T | Efecto | Ejemplo de Raschka ("every effort moves you …") |
  |---|---|---|
  | → 0 | Distribución "picuda": casi siempre el más probable (≈ greedy) | T = 0.1: forward 99 % |
  | 1 | Probabilidades sin cambio | forward 57 %, toward 36 %, closer 6 % |
  | > 1 | Se aplana: más variedad, más incoherencias | T = 5: forward 24 %, "pizza" 4 % |
  Rango 0–2 en OpenAI y Groq (Walls; doc. de Groq). Baja (0.2–0.5) para extracción, código o respuestas factuales; más alta (0.7–1.0) para texto creativo [clase].
  > ⚠️ **T = 0 no garantiza determinismo**: Groq convierte 0 en 1e-8 (doc. de Groq) y en GPUs los cálculos en paralelo pueden variar entre llamadas [complemento]. Para pruebas no se compara el texto exacto (u2 §6, WireMock).
- **Top-k** [Raschka 5.3.2 + Walls]: deja solo los k tokens más probables, pone los demás a −∞ (el mismo truco de la máscara causal, U1 §13) y renormaliza. Con k = 3, el ejemplo de Raschka queda en forward 0.57, toward 0.36, closer 0.06. Evita que un token absurdo salga por azar con T alta.
  > ⚠️ **La API de OpenAI no tiene top-k**, y Groq tampoco lo documenta. Walls: con Spring AI 1.0 da error. En 2.1.0-M1 cambió: `OpenAiChatOptions.getTopK()` devuelve siempre `null` y `OpenAiChatModel` lo **ignora con un warning** ("The topK option is not supported by OpenAI chat models") [verificado en el código fuente]. Ollama sí lo soporta (`spring.ai.ollama.chat.options.top-k`).
- **Top-p (nucleus sampling)** [Walls 3.4.1]: deja el **conjunto más pequeño** de tokens cuya probabilidad acumulada llega a p, y renormaliza. Ejemplo de Walls con p = 0.8: books 0.475 + coins 0.236 + records 0.129 = 0.84 ≥ 0.8 → quedan esos tres (renormalizados: 0.565, 0.281, 0.154); arts y stamps salen. Diferencia con top-k: el número de candidatos se **adapta**. Si el modelo está seguro, quedan pocos; si duda, quedan muchos. Recomendación de Walls y de Groq: ajustar temperature **o** top-p, no ambos.
- **Frequency penalty y presence penalty** [clase + complemento, doc. de OpenAI]: rango −2 a 2. *Frequency* resta en proporción a **cuántas veces** ya apareció el token (contra repetir palabras); *presence* resta una cantidad fija si apareció **al menos una vez** (empuja a temas nuevos). Valores positivos reducen la repetición.
  > ⚠️ Groq indica que frequency y presence penalty "no están soportadas todavía por ningún modelo" (doc. de Groq, 2026-12-05). En la práctica no tienen efecto: probarlas con Ollama u OpenAI.
- **Stop sequences** [clase]: textos que, al generarse, cortan la respuesta; el texto de corte no se incluye. Máximo 4 en OpenAI y Groq. Útil para formatos controlados (p. ej. cortar en `"\n\n"` o en una etiqueta).
- **Max tokens** [clase + §1]: tope de tokens **de salida**. Si se alcanza, la respuesta se corta y `finishReason = length` (§5). Controla costo y longitud, pero no hace que el modelo "resuma": solo corta.
  > ⚠️ En la API de OpenAI y en Groq, `max_tokens` está **deprecado** en favor de `max_completion_tokens`. Spring AI 2.x tiene las dos propiedades (`chat.max-tokens`, `chat.max-completion-tokens`). Con modelos de razonamiento como gpt-oss, el razonamiento también gasta tokens de salida: un tope muy bajo puede dejar la respuesta vacía [complemento; no lo verifiqué en la doc. de Groq].
- **Dónde se configuran en Spring AI** [Walls 3.4.1 + verificado en 2.1.0-M1], de menor a mayor prioridad:
  1. `application.yml`: `spring.ai.openai.chat.temperature`, `chat.top-p`, `chat.max-completion-tokens`, `chat.stop`… (en el libro, `chat.options.*`, deprecado en 2.x, §6).
  2. `ChatClient.Builder.defaultOptions(ChatOptions)`: para todas las llamadas de ese cliente.
  3. `.options(ChatOptions)` en cada `prompt()`: para una sola llamada.
  `ChatOptions` es portable (`model`, `temperature`, `topP`, `topK`, `maxTokens`, `frequencyPenalty`, `presencePenalty`, `stopSequences`); `OpenAiChatOptions` añade lo específico de OpenAI (`maxCompletionTokens`, `seed`, `logprobs`, `reasoningEffort`…).

**En Java** [complemento]. Opciones en Spring AI:
```java
ChatOptions opciones = ChatOptions.builder()
        .temperature(0.2)          // respuestas estables para preguntas sobre el sílabo
        .maxTokens(500)
        .stopSequences(List.of("FIN"))
        .build();
String r = chatClient.prompt().user(pregunta).options(opciones).call().content();
```
El mecanismo en Java puro (lo que hace el proveedor por cada token):
```java
static double[] softmax(double[] logits, double temperature) {
    double max = Arrays.stream(logits).max().orElseThrow();   // restar el máximo evita overflow en exp
    double[] p = new double[logits.length];
    double suma = 0;
    for (int i = 0; i < p.length; i++) { p[i] = Math.exp((logits[i] - max) / temperature); suma += p[i]; }
    for (int i = 0; i < p.length; i++) p[i] /= suma;
    return p;
}

static double[] topP(double[] p, double umbral) {             // nucleus: conjunto mínimo con Σp ≥ umbral
    Integer[] orden = IntStream.range(0, p.length).boxed()
            .sorted((a, b) -> Double.compare(p[b], p[a])).toArray(Integer[]::new);
    double[] q = new double[p.length];
    double acumulada = 0;
    for (int i : orden) { q[i] = p[i]; acumulada += p[i]; if (acumulada >= umbral) break; }
    double s = acumulada;
    for (int i = 0; i < q.length; i++) q[i] /= s;              // renormalizar
    return q;
}

static int muestrear(double[] p, Random rnd) {                // multinomial: sorteo ponderado
    double r = rnd.nextDouble(), acumulada = 0;
    for (int i = 0; i < p.length; i++) { acumulada += p[i]; if (r < acumulada) return i; }
    return p.length - 1;
}
```

**Leer en el libro.** Walls-AI 3.4.1 (fig. 3.4 temperature, fig. 3.5 top-p, top-k con Ollama) · Raschka 5.3.1–5.3.3 (fig. 5.14–5.15, función `generate` con `temperature` y `top_k`; ejercicios 5.1–5.3).

**Preguntas de repaso.** 8.1 · 8.2 · 8.3 · 8.4 · 8.5

---

## 9. Contexto en conversaciones y límites de la context window  [clase 01/12/2026] [libro: Walls-AI, cap. 3.2 y 5]
**Resumen.** Los LLM son **stateless**: para que "recuerden" una conversación, la aplicación debe reenviar el historial en cada petición. Como la context window es finita (y cada token cuesta), el historial no puede crecer sin límite: se resume, se recorta con una ventana deslizante o se reemplaza por recuperación de lo relevante (RAG).

**Conceptos clave.** stateless · historial · context window · resumen de la conversación · sliding window · RAG · costo por token

**Explicación.**
| Estrategia | Qué se envía | Ventaja | Desventaja |
|---|---|---|---|
| Historial completo | Todo | No pierde nada | Crece sin límite: costo y desborde de la context window |
| Resumen | Un resumen de lo anterior + los últimos mensajes | Conserva lo esencial en pocos tokens | El resumen pierde detalles y cuesta una llamada extra al LLM |
| Ventana deslizante | Los N mensajes **más recientes** (`MessageWindowChatMemory`, U3 §2) | Simple, costo acotado | Olvida lo antiguo aunque sea importante |
| RAG (U3) | Los fragmentos **más relevantes** para la pregunta actual | Escala a mucha información | Requiere embeddings y vector store; puede recuperar mal |
> ⚠️ La nota de clase decía que la ventana deslizante envía "las partes más relevantes". Envía las **más recientes**; elegir por relevancia es lo que hace RAG (o una memoria basada en vector store).
- La context window cuenta **entrada + salida**: el historial reenviado le quita espacio a la respuesta y, en una API de pago, se factura en cada turno (§5: los input tokens crecen turno a turno).
- En Spring AI, el reenvío lo hace un advisor de memoria (`MessageChatMemoryAdvisor`); en LangChain4j, `chatMemory(…)` del AI Service. Detalle en U3 §2.

**Leer en el libro.** Walls-AI 3.2 (límite de tokens del stuffing) · 5.1–5.3 (memoria conversacional) · LangChain cap. 3 *Short context windows* y *Understanding memory mechanisms* (solo visto el índice).

**Preguntas de repaso.** 9.1 · 9.2
