# U2 · Generación de Texto

> Entra en la **sumativa 1**. RA del sílabo: estrategias de decodificación y técnicas de prompt engineering para controlar coherencia, tono y precisión. Framework: Spring AI (prácticas también en LangChain4j).

---

## 1. Invocar un LLM desde Java  [clase] [práctica 03.langchain4j, 04.spring-ai] [libro: Walls-AI, cap. 1, 3.1]
**Resumen.** Un LLM remoto se consume por HTTP. La API de OpenAI (`POST /chat/completions` con una lista de `messages`) es un estándar de facto: Groq, Ollama, vLLM o llama.cpp la imitan, así que el mismo cliente sirve cambiando la URL base, la key y el modelo. Spring AI es una **abstracción de cliente** sobre los proveedores, integrada con Spring Boot.

**Conceptos clave.** API compatible con OpenAI · `ChatClient` · autoconfiguración · starter · BOM · stateless · no determinismo · modelo local

**Explicación.**
```
ChatClient.prompt().user("hola").call().content()
   └─ autoconfiguración (spring-ai-starter-model-openai) lee spring.ai.openai.* de application.yml
      └─ POST {base-url}/chat/completions {"model": …, "messages": [{"role": "user", …}]} → Groq
```
- **`ChatClient`** [libro 1.1.2]: se inyecta el `ChatClient.Builder` que crea la autoconfiguración y se llama a `build()`. `prompt()` empieza el prompt; `system()`/`user()` agregan mensajes; `call()` lo cierra; `content()` devuelve el texto. Variantes: `entity(Clase)` (§6), `stream()` (§7), `chatResponse()` (§8).
- **Configuración fuera del código**: proveedor, modelo y key en `application.yml`; cambiar de proveedor cambia el starter y la configuración, no el código. El **BOM** (`spring-ai-bom`) fija versiones coherentes de todos los módulos.
- **API key**: credencial con costo; siempre en una variable de entorno (`${GROQ_API_KEY}`), nunca en el repositorio.
- **Stateless**: cada llamada es independiente; la "memoria" la simula la aplicación (§4).
- **No determinismo** [libro 1.1.3–1.1.4]: la misma pregunta da respuestas distintas (§5), así que no se puede hacer `assertEquals` sobre la respuesta. Walls prueba el servicio con un **mock de la API** (WireMock) que devuelve un JSON fijo; la calidad se mide con *evaluators* (cap. 2).
- **Modelos locales** [clase + libro 1.2.2]: Ollama (starter propio, sin key) o llama.cpp (`llama-server`, API compatible con OpenAI). Gratis y sin enviar datos a terceros; a cambio, hardware y menor calidad en modelos pequeños.
- **Elegir modelo** [libro 1.2]: precio por token, context window, datos y fecha de entrenamiento, capacidades (streaming, tools, structured output).

**LangChain4j ↔ Spring AI** [práctica + clase]:
| | LangChain4j | Spring AI |
|---|---|---|
| Cliente | `ChatModel` (`OpenAiChatModel.builder()`) | `ChatClient` (autoconfigurado) |
| Interfaz declarativa | AI Services: interfaz con `@SystemMessage`/`@UserMessage` | No hay; API fluida |
| Placeholders | `{{x}}` + `@V("x")` | `{x}` + `.param("x", v)` |
| Salida estructurada | retorno `record` del método | `.entity(Clase.class)` |
| Memoria | `chatMemory(…)` en el AI Service | advisors (U3 §2) |
| Configuración | builder en código | `application.yml` |

Spring AI es lo más común en aplicaciones empresariales (inyección de dependencias, autoconfiguración); LangChain4j da control más fino [clase].

**Leer en el libro.** Walls-AI 1.1 (proyecto, `ChatClient`, test con WireMock) · 1.2 (elegir modelo, Ollama).

**Preguntas de repaso.** 1.1 · 1.2 · 1.3

---

## 2. Prompt engineering  [clase] [libro: LangChain, cap. 3] [libro: Walls-AI, cap. 3.1]
**Resumen.** Los LLM resuelven tareas descritas en lenguaje natural (*in-context learning*), pero son sensibles a cómo se describe la tarea. **Prompt engineering** = mejorar un prompt (o plantilla) para una tarea concreta; **prompt design** = prompts generales que mejoran las respuestas en muchas tareas.

**Conceptos clave.** prompt simple / con contexto · zero-shot · few-shot · rol (persona) · Chain of Thought · self-consistency · alucinación

**Explicación.**
| Técnica | Qué es | Cuándo |
|---|---|---|
| **Zero-shot** | Solo la descripción de la tarea, sin ejemplos | Punto de partida |
| **Rol / persona** | "Eres un asistente experto en…" + instrucciones (conciso, factual, formato) | Casi siempre; en chat va en el mensaje system |
| **Few-shot** | Pares de ejemplo entrada→salida en el prompt | Clasificación, extracción; difícil con entradas largas (RAG). *Dynamic few-shot*: elegir los ejemplos más parecidos a la entrada |
| **Chain of Thought (CoT)** | Pedir el razonamiento paso a paso antes de la respuesta ("Let's think step by step") | Matemáticas, lógica, sentido común. Suele ser zero-shot por lo largo de la salida |
| **Self-consistency** | Subir la temperature, muestrear varias respuestas y quedarse con la más frecuente | Salidas cortas (clasificación, extracción) |

- **Prompt simple frente a con contexto** [clase]: una pregunta directa se responde con lo aprendido en el entrenamiento; con contexto, el modelo responde sobre información que se le da en el prompt (stuffing, §3).
- **Estructura recomendada** (guía de Gemini, citada en LangChain): persona + tarea + contexto relevante + formato deseado.
- **"Si no sabes, di No sé"** [libro 3.1.2]: reduce las alucinaciones pero **no las elimina**: el modelo puede inventar una respuesta convincente igual.
- **Depende del modelo**: cada proveedor tiene sus recomendaciones (Anthropic: etiquetas XML); con **modelos de razonamiento** no se recomienda CoT ni few-shot, porque ya razonan antes de responder. Al cambiar de modelo hay que reevaluar los prompts.
- Guía de referencia de Walls y de la clase: promptingguide.ai.

**Leer en el libro.** LangChain cap. 3 *Prompt engineering* (zero/few-shot, CoT, self-consistency) · Walls-AI 3.1.1.

**Preguntas de repaso.** 2.1 · 2.2 · 2.3

---

## 3. Prompt templates, roles y prompt stuffing  [clase] [práctica 03, 05.spring-prompt] [libro: Walls-AI, cap. 3.1–3.3]
**Resumen.** Una **prompt template** es texto fijo con placeholders que se rellenan en cada llamada. Los modelos de chat reciben una **lista de mensajes con roles**: las instrucciones van en *system* y la pregunta en *user*. Meter información extra en el prompt (**prompt stuffing**) permite responder sobre lo que el modelo no vio al entrenar.

**Conceptos clave.** prompt template · placeholder · StringTemplate (`.st`) · roles system/user/assistant/tool · prompt stuffing · alucinación · context window

**Explicación.**
- **Plantilla frente a concatenar strings** [libro 3.1]: el prompt queda en un solo lugar, legible y mantenible; en un archivo `.st` (StringTemplate) se versiona aparte del código y se ajusta sin tocar la lógica. Spring AI: `{x}` + `.param("x", valor)`; el archivo se inyecta como `Resource` con `@Value("classpath:/prompts/…st")` y `text()` acepta `String` o `Resource`.
- **Validación**: si a la plantilla le falta un valor, Spring AI lanza una excepción antes de llamar al modelo ("Not all variables were replaced…"). ⚠️ Errata del libro: el listado 3.2 usa `{game}` pero pasa `param("gameTitle")`, así que fallaría.
- **Roles** [libro 3.3]:

  | Rol | Quién lo escribe | Spring AI |
  |---|---|---|
  | system | La aplicación: comportamiento, reglas, límites, contexto | `SystemMessage` · `.system(…)` |
  | user | El usuario (o la app en su nombre) | `UserMessage` · `.user(…)` |
  | assistant | El modelo: respuestas anteriores (historial) | `AssistantMessage` |
  | tool | Resultado de una herramienta (U4) | `ToolResponseMessage` |

  Separar instrucciones (system) de la pregunta (user) mejora las respuestas, y más cuanto más complejo es el prompt. El orden en que se llaman `.system()` y `.user()` no importa: Spring AI arma system → historial → user. Si un proveedor no soporta el rol system, Spring AI pega su texto en el user.
- **Prompt stuffing** [libro 3.2]: "examen a libro abierto". Formas de evitar alucinaciones: entrenar un modelo, hacer fine-tuning o **dar contexto en el prompt**; las dos primeras exigen datos, tiempo y conocimientos de data science, y hay que repetirlas con cada cambio; el contexto es inmediato y barato.
  - Solo sirve si el contexto es **pertinente**: con una pregunta ajena al contexto, el modelo lo ignora y responde con lo que sabe [práctica].
  - **Costo y límite**: más contexto = más tokens de entrada (Walls: 75 tokens sin contexto frente a 315 con un fragmento de reglas) y puede no caber en la context window. RAG (U3) mete solo los fragmentos relevantes.

**En Java** [práctica 05.spring-prompt]:
```java
@Value("classpath:/prompts/system-prompt.st") Resource systemPrompt;   // rol, reglas y el sílabo como contexto
@Value("classpath:/prompts/user-prompt.st")   Resource userPrompt;     // "La pregunta es: {pregunta}"

chatClient.prompt()
        .system(s -> s.text(systemPrompt))
        .user(u -> u.text(userPrompt).param("pregunta", request.message()))
        .call()
        .content();
```

**Leer en el libro.** Walls-AI 3.1 (fig. 3.2) · 3.2 · 3.3 (fig. 3.3, JSON con roles separados).

**Preguntas de repaso.** 3.1 · 3.2 · 3.3 · 3.4

---

## 4. Contexto en conversaciones y context window  [clase 01/12] [libro: LangChain, cap. 3] [libro: Walls-AI, cap. 5]
**Resumen.** Como el LLM es stateless, para conversar la aplicación **reenvía el historial** en cada petición. La context window (entrada + salida) es finita y cada token cuesta, así que el historial no puede crecer sin límite.

**Conceptos clave.** stateless · historial · context window · trimming · ventana deslizante · resumen · RAG · map-reduce

**Explicación.**
| Estrategia | Qué se envía | Contra |
|---|---|---|
| Historial completo | Todo | Crece sin límite: costo y desborde |
| Ventana deslizante / trimming | Los N mensajes (o tokens) **más recientes** | Olvida lo antiguo aunque sea importante |
| Resumen | Un resumen de lo anterior + los últimos mensajes | Pierde detalles; cuesta una llamada extra |
| Ventana + resumen | Lo reciente literal y lo antiguo resumido | Más complejo |
| RAG (U3) | Los fragmentos **más relevantes** para la pregunta | Requiere embeddings y vector store |

> ⚠️ La nota de clase decía que la ventana deslizante envía "lo más relevante": envía lo **más reciente**; elegir por relevancia es RAG.

- **Al recortar** [LangChain 3]: conservar el system y que el historial empiece por un mensaje user (muchos proveedores lo exigen).
- **Documentos más largos que la ventana** [LangChain 3]: *stuff* (todo en un prompt) si cabe; si no, **map-reduce**: resumir cada trozo por separado (map) y combinar los resúmenes (reduce).
- **Ventanas grandes no eliminan el problema**: hay modelos (abiertos, locales) con ventanas pequeñas, y entradas más cortas reducen costo y latencia.

**Leer en el libro.** LangChain cap. 3 *Working with short context windows* y *Trimming chat history* · Walls-AI 5.1.

**Preguntas de repaso.** 4.1 · 4.2

---

## 5. Configuración de generación: decoding  [clase] [libro: Walls-AI, cap. 3.4.1] [libro: Raschka, cap. 5.3]
**Resumen.** El modelo produce **logits** para todo el vocabulario; softmax (U1 §8) los convierte en probabilidades y se **sortea** el siguiente token. Temperature cambia la forma de la distribución; top-k y top-p recortan los candidatos; las penalties castigan repeticiones; stop y max tokens deciden cuándo parar.

**Conceptos clave.** logits · greedy decoding · muestreo multinomial · temperature · top-k · top-p (nucleus) · frequency/presence penalty · stop sequence · max tokens

**Explicación.**
```
logits ──÷T──▶ softmax ──▶ probabilidades ──[top-k / top-p: recorta y renormaliza]──▶ sorteo ──▶ token
                                         (se repite hasta stop sequence, token de fin o max tokens)
```
- **Greedy frente a muestreo** [Raschka 5.3]: elegir siempre el más probable (argmax) da siempre el mismo texto y repite lo memorizado; muestrear según la probabilidad da variedad.
- **Temperature**: `p = softmax(z / T)`. Rango 0–2 en OpenAI y Groq.

  | T | Efecto | Raschka: "every effort moves you …" |
  |---|---|---|
  | → 0 | Casi siempre el más probable (≈ greedy) | T = 0.1: forward 99 % |
  | 1 | Sin cambio | forward 57 %, toward 36 % |
  | > 1 | Más uniforme: variedad e incoherencias | T = 5: forward 24 %, "pizza" 4 % |

  Baja (0,2–0,5) para extracción, código o datos; alta (0,7–1) para texto creativo. ⚠️ T = 0 no garantiza la misma respuesta (Groq la convierte en 1e-8; hay variación numérica en GPU).
- **Top-k** [Raschka 5.3.2]: deja los k más probables, pone el resto a −∞ (mismo truco que la máscara causal, U1 §10) y renormaliza. ⚠️ **La API de OpenAI no tiene top-k** (Ollama sí).
- **Top-p (nucleus)** [Walls]: deja el **conjunto más pequeño** cuya probabilidad acumulada llega a p. Walls, p = 0,8: books 0.475 + coins 0.236 + records 0.129 = 0.84 → quedan esos tres (books renormalizado = 0.565). Es **adaptativo**: si el modelo está seguro quedan pocos candidatos, si duda quedan muchos. Recomendación: ajustar temperature **o** top-p, no ambos.
- **Frequency penalty** (−2 a 2): resta según **cuántas veces** apareció el token (contra repetir palabras). **Presence penalty**: resta lo mismo si apareció **al menos una vez** (empuja a temas nuevos).
- **Stop sequences**: textos que cortan la generación (no aparecen en la respuesta; máx. 4).
- **Max tokens**: tope de tokens de **salida**; al alcanzarlo la respuesta se **corta** (`finish_reason = length`), no se resume.
- **Dónde se configuran en Spring AI** (de menor a mayor prioridad): `application.yml` → `ChatClient.Builder.defaultOptions(ChatOptions)` (todas las llamadas) → `.options(ChatOptions)` en un `prompt()` (una llamada). `ChatOptions` es portable (`temperature`, `topP`, `topK`, `maxTokens`, `stopSequences`, penalties).

**Leer en el libro.** Walls-AI 3.4.1 (fig. 3.4 temperature, fig. 3.5 top-p) · Raschka 5.3 (fig. 5.14–5.15, función `generate`).

**Preguntas de repaso.** 5.1 · 5.2 · 5.3 · 5.4

---

## 6. Salida estructurada (structured output)  [práctica] [libro: Walls-AI, cap. 3.4.2]
**Resumen.** Pedir la respuesta como JSON con la forma de un tipo Java y convertirla en un objeto. Sirve para extraer información de texto libre.

**Conceptos clave.** structured output · format instructions · JSON Schema · output converter

**Explicación.**
- **Dos mecanismos**: (1) **instrucciones de formato en el prompt** ("Your response should be in JSON format… JSON Schema…") y luego parsear; (2) **JSON Schema nativo** de la API (`response_format`), donde el proveedor obliga al modelo a cumplirlo [complemento].
- **Por qué puede fallar** [libro]: con el mecanismo 1, el formato es solo una petición; un modelo pequeño puede devolver texto no-JSON y el parseo lanza una excepción. Más fiable con esquema nativo, modelos grandes y temperatura baja.
- **Spring AI**: `.call().entity(Answer.class)`; para listas, `entity(new ParameterizedTypeReference<List<String>>() {})`, porque por *type erasure* `List<String>.class` no existe. LangChain4j: el método del AI Service devuelve un `record`.

**Leer en el libro.** Walls-AI 3.4.2.

**Preguntas de repaso.** 6.1 · 6.2

---

## 7. Streaming  [práctica] [libro: Walls-AI, cap. 3.4.3]
**Resumen.** El modelo genera token a token (autorregresivo); con streaming, cada fragmento se envía apenas se genera. Mejora la **latencia percibida**, no la total.

**Conceptos clave.** streaming · `Flux<String>` · SSE (`text/event-stream`) · callback asíncrono

**Explicación.**
- **Spring AI**: `.stream().content()` devuelve un `Flux<String>` (Project Reactor); en un endpoint web, `text/event-stream` (SSE). **LangChain4j**: `StreamingChatResponseHandler` con `onPartialResponse`, `onCompleteResponse` y `onError`; la llamada es asíncrona, así que `main` tiene que esperar (p. ej. con un `CountDownLatch`).
- **No combinar con salida estructurada** [libro]: el JSON llega roto en fragmentos y no se puede parsear hasta el final, lo que anula la ventaja del streaming.

**Leer en el libro.** Walls-AI 3.4.3.

**Preguntas de repaso.** 7.1 · 7.2

---

## 8. Metadatos de respuesta: tokens y logprobs  [clase] [libro: Walls-AI, cap. 3.5] [libro: Raschka, cap. 5.1]
**Resumen.** Además del texto, la respuesta trae metadatos: **uso de tokens** (lo que se factura), **finish reason**, modelo y, si se piden, **logprobs** (probabilidad de cada token generado).

**Conceptos clave.** token usage (prompt / completion / total) · finish_reason · logprobs · top_logprobs · cross-entropy · perplexity

**Explicación.**
- **Uso de tokens** [libro 3.5]: en Spring AI, `call().chatResponse().getMetadata().getUsage()` → `getPromptTokens()`, `getCompletionTokens()`, `getTotalTokens()`; o `call().responseEntity(Answer.class)`, que devuelve la entidad y el `ChatResponse`. Sirve para monitoreo y costos. No todos los proveedores lo reportan (Walls: Ollama y Mistral no). Con memoria, los tokens de entrada **crecen en cada turno** (§4).
- **finish_reason**: `stop` (terminó), `length` (cortada por max tokens), `tool_calls` (pide ejecutar tools, U4).
- **Logprobs** [complemento]: el **logaritmo** de la probabilidad que el modelo asignó a cada token generado (0 = seguro, muy negativo = improbable); `top_logprobs` da también las alternativas más probables en cada posición. Se piden explícitamente (`logprobs: true`). Sirven para medir la **confianza** de la respuesta (p. ej. detectar respuestas dudosas o calibrar una clasificación). ⚠️ Groq no los soporta.
- **Relación con el entrenamiento** [Raschka 5.1.2]: se trabaja con logaritmos porque es más estable numéricamente. La **cross-entropy** es el promedio negativo de los log-probs de los tokens correctos; la **perplexity** = e^(cross-entropy) y se interpreta como el número de tokens entre los que el modelo "duda" en cada paso: menor perplexity = mejor modelo.

**Leer en el libro.** Walls-AI 3.5 (listado 3.9) · Raschka 5.1.2 (log-probs, cross-entropy, recuadro de perplexity).

**Preguntas de repaso.** 8.1 · 8.2 · 8.3

---

## Anexo: prácticas (no entra en el examen teórico)
- **Versiones**: el libro usa Spring Boot 3.5 / Spring AI 1.0.3; la clase, Spring Boot 4.2 / **Spring AI 2.1.0-M1** (milestone). En 2.x: `spring-boot-starter-webmvc`; todas las propiedades `spring.ai.openai.chat.options.*` están deprecadas (usar `chat.model`, `chat.temperature`…); `base-url` lleva `/v1` porque el módulo usa el SDK oficial de OpenAI; top-k se ignora con un warning (en 1.0 daba error).
- **Groq** (consultado el 2026-12-05): no soporta `logprobs`, `top_logprobs`, `logit_bias` ni (todavía) frequency/presence penalty; `max_tokens` está deprecado en favor de `max_completion_tokens`; gpt-oss acepta `reasoning_effort` low/medium/high.
- **Correcciones**: el `application.yml` de clase tenía `$(OPENAI_API_KEY)` (no es sintaxis de Spring: es `${…}`) y apuntaba a OpenAI con un modelo de Groq; 05.spring-prompt traía la key escrita en el archivo y daba 500 si faltaba `message` (ahora 400).
- **05.spring-prompt**: `SimpleLoggerAdvisor` registra request y response en DEBUG (logger `org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor`); los `Resource` con `@Value` en campos se asignan después del constructor (no usarlos dentro de él). El system se renderiza como plantilla solo si se le pasan params.
- **Ejecutar**: `GROQ_API_KEY=… ./gradlew :05.spring-prompt:bootRun` y `curl -H "Content-Type: application/json" --data-binary @body.json localhost:8090/chat`. En Git Bash, `-d '{"message":"¿…?"}'` puede no enviar UTF-8 → 400. La key de Groq se crea en https://console.groq.com/keys. 04 y 05 usan el puerto 8090 (llama.cpp usa 8080).
- **Java 25**: `static void main()` sin `public` ni `String[]` (JEP 512).
