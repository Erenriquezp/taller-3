# U2 · Ejercicios y preguntas de repaso

Numeración = sección de `apuntes.md`. Intenta responder antes de leer la solución.

## 1. ChatModel
**1.1** ¿Por qué `OpenAiChatModel` sirve para llamar a Groq, que no es OpenAI? ¿Qué hay que cambiar?
> Groq implementa la misma API HTTP que OpenAI (`/chat/completions`, mismo JSON de request y response). Basta con cambiar `baseUrl` a `https://api.groq.com/openai/v1`, la API key y el `modelName`.

**1.2** Haces dos llamadas seguidas a `chatModel.chat(...)`: "Me llamo Ana" y "¿Cómo me llamo?". ¿Qué responde y por qué?
> No lo sabe. El LLM es stateless: cada llamada es una petición HTTP independiente con un solo mensaje user. Para que lo recuerde hay que reenviar el historial (ChatMemory, U3 §2).

## 2. AI Services, plantillas y roles
**2.1** ¿Qué ventajas tiene una prompt template frente a concatenar strings?
> El prompt queda en un solo lugar, legible y mantenible (incluso en un archivo de recursos), separado del código. Los datos variables entran por placeholders con nombre, y se puede iterar el prompt engineering sin tocar la lógica.

**2.2** ¿Qué va en el mensaje system y qué en el user? ¿Por qué separarlos?
> System: instrucciones de la aplicación (rol del asistente, formato, "di No sé", contexto). User: lo que pregunta el usuario. Separarlos ayuda al modelo a distinguir órdenes de datos y suele mejorar las respuestas. También limita que el texto del usuario se confunda con las instrucciones.

**2.3** En `consultar("¿qué es Springboot?", contexto)` el contexto habla de requisitos de titulación. ¿Qué pasa y qué demuestra?
> El modelo responde sobre Spring Boot con lo que aprendió en el pretraining e ignora el contexto, que no es relevante. Muestra que el stuffing solo sirve si el contexto es **pertinente**. Elegir el contexto pertinente es justamente el trabajo del retrieval en RAG.

**2.4** Compara prompt stuffing con fine-tuning para que un LLM responda sobre un juego que salió ayer.
> Stuffing: inmediato, barato y sin entrenar; el límite es la context window y el costo en tokens por llamada. Fine-tuning: requiere datos, tiempo y conocimientos de data science, y hay que repetirlo con cada cambio. Para información nueva o cambiante gana el contexto en el prompt (y RAG cuando el material es grande).

## 3. Structured output
**3.1** ¿Cómo consigue LangChain4j que `extraerInformacionContacto` devuelva un `Persona`?
> Si el modelo no declara soporte de JSON schema, añade al mensaje user "You must answer strictly in the following JSON format: {…}" con los campos del record, y luego deserializa el JSON de la respuesta. Con `RESPONSE_FORMAT_JSON_SCHEMA`, en cambio, envía el esquema en `response_format` y el proveedor lo hace cumplir.

**3.2** ¿Por qué el structured output puede fallar con un modelo pequeño? ¿Qué lo hace más fiable?
> Con instrucciones en el prompt, el formato es solo una petición: el modelo puede añadir texto o markdown, y entonces falla el parseo. Es más fiable con JSON schema nativo (*strict*), modelos más capaces y temperatura baja.

## 4. Streaming
**4.1** ¿Qué mejora el streaming: la latencia total o la percibida? ¿Por qué?
> La percibida. El modelo tarda lo mismo en generar todos los tokens, pero el primero llega mucho antes y el usuario ve progreso.

**4.2** En `ChatStreamingModelMain`, ¿para qué sirve el `while (count.get() > 0) Thread.sleep(100)`? Propón una alternativa.
> `chat(prompt, handler)` es asíncrono y vuelve enseguida. Sin la espera, `main` podría terminar antes de que lleguen los fragmentos. El handler decrementa el contador en `onCompleteResponse` u `onError`. Alternativa: un `CountDownLatch(1)` con `latch.countDown()` en el handler y `latch.await()` en `main`, que bloquea sin polling.

## 5. Metadatos
**5.1** En el chat con memoria, ¿por qué los input tokens de `tokenUsage()` crecen en cada turno aunque tus mensajes sean cortos?
> Porque cada petición reenvía el system y el historial de la ventana de memoria. La entrada es la suma de todo lo que se envía, no solo el mensaje nuevo.

**5.2** En Spring AI, `content()` devuelve solo el texto. ¿Cómo obtienes el uso de tokens, y por qué podría salir vacío con otro proveedor?
> `call().chatResponse()` (o `responseEntity(Tipo.class)`, que trae también la entidad) y luego `getMetadata().getUsage()` → prompt, completion y total tokens. Depende de que el proveedor devuelva `usage` en su JSON: Walls señala que Ollama y Mistral no lo hacen, así que el `Usage` viene vacío.

## 6. Spring AI
**6.1** En `ChatController` nadie crea el `ChatClient.Builder` con `new`. ¿De dónde sale y qué lo configura?
> Lo crea la autoconfiguración que trae `spring-ai-starter-model-openai` al arrancar Spring Boot, y Spring lo inyecta por constructor. Lo configura con las propiedades `spring.ai.openai.*` de `application.yml` (base-url, api-key, chat.model) o sus equivalentes en variables de entorno.

**6.2** ¿Qué dos errores tenía el `application.yml` de clase y qué síntoma habría producido cada uno?
> `api-key: $(OPENAI_API_KEY)`: no es un placeholder de Spring (`${…}`), así que se envía el texto literal como key → 401 Unauthorized. Y `base-url` de OpenAI con el modelo `openai/gpt-oss-120b`, que es de Groq → aunque la key fuera válida, OpenAI no tiene ese modelo. Se corrigió apuntando a Groq con `${GROQ_API_KEY}`.

**6.3** Copias del libro `spring.ai.openai.base-url=https://api.groq.com/openai` y `spring.ai.openai.chat.options.model=…` a un proyecto con Spring AI 2.1. ¿Qué cambia?
> En 2.x el módulo de OpenAI usa el SDK oficial, que espera la URL base con `/v1` y solo añade `/chat/completions`: sin `/v1` la petición va a `…/openai/chat/completions`, que no existe en Groq. `chat.options.model` sigue funcionando pero está deprecada; la propiedad nueva es `spring.ai.openai.chat.model`.

**6.4** ¿Por qué no se puede escribir un test `assertEquals("Paris", servicio.ask("¿Capital de Francia?"))` contra el LLM real? ¿Qué hace Walls en su lugar?
> Las respuestas son probabilísticas: la misma pregunta puede dar "Paris", "La capital es París.", etc. Walls reemplaza la API por un mock (WireMock) que devuelve un JSON fijo, y así prueba que el servicio maneja bien la respuesta. Para juzgar la calidad de respuestas reales usa *evaluators* (cap. 2).

## 7. Prompt templates en Spring AI
**7.1** ¿Qué ventaja tiene poner el prompt en `resources/prompts/system-prompt.st` en lugar de un `String` en el código? ¿Por qué no hubo que cambiar la llamada a `text()`?
> El prompt se mantiene y versiona aparte del código: se puede ajustar (prompt engineering) sin tocar la lógica. `text()` está sobrecargado para `String` y `Resource`, así que solo cambia el tipo del campo inyectado con `@Value("classpath:…")`.

**7.2** La plantilla dice `Answer this question about {game}: {question}` y el código hace `.param("gameTitle", …).param("question", …)`. ¿Qué pasa?
> El renderizador de StringTemplate valida por defecto en modo `THROW`: falta el valor de `{game}`, así que lanza `IllegalStateException: Not all variables were replaced… [game]` antes de llamar al modelo. Es la errata del listado 3.2 de Walls. El param sobrante (`gameTitle`) no molesta.

**7.3** El sílabo va en el mensaje system y la pregunta en el user. ¿Por qué no todo en el user? ¿Garantiza la instrucción "responde No tengo información al respecto" que el modelo no invente?
> System = instrucciones y contexto de la aplicación; user = lo que pide el usuario. Separarlos ayuda al modelo a distinguir órdenes de datos y mejora las respuestas a medida que el prompt crece (Walls 3.3). No lo garantiza: el modelo puede alucinar igual. Reduce el riesgo, pero no lo elimina.

**7.4** ¿Por qué no se puede escribir `this.chatClient = builder.defaultSystem(systemPrompt).build();` en el constructor de `ChatController` tal como está?
> `systemPrompt` es un campo con `@Value`: Spring lo asigna después de construir el objeto, así que en el constructor vale `null`. Solución: recibir el `Resource` como parámetro del constructor con `@Value(...)`.

## 8. Configuración de generación
**8.1** Explica qué hace la temperature a nivel matemático y qué pasa con T → 0 y con T grande.
> Divide los logits por T antes del softmax. T < 1 exagera las diferencias: el token más probable se acerca a probabilidad 1 (≈ greedy). T > 1 las aplana: los tokens poco probables ganan peso (más variedad, y más texto incoherente: "every effort moves you pizza" con T = 5). T = 1 no cambia nada.

**8.2** Compara top-k y top-p. ¿Por qué se dice que top-p es adaptativo?
> Los dos recortan candidatos y renormalizan antes del sorteo. Top-k deja siempre k tokens. Top-p deja el conjunto mínimo cuya probabilidad acumulada llega a p: si el modelo está seguro (un token con 0.95), queda uno solo; si duda, quedan muchos. El número de candidatos se adapta a la confianza del modelo.

**8.3** Con las probabilidades books 0.475, coins 0.236, records 0.129, arts 0.096, stamps 0.064: ¿qué tokens quedan con top-p = 0.8? ¿Y con top-k = 2? ¿Cuál es la nueva probabilidad de books en cada caso?
> Top-p 0.8: books + coins = 0.711 < 0.8; con records, 0.84 ≥ 0.8 → quedan books, coins y records; books = 0.475/0.84 ≈ 0.565. Top-k 2: books y coins; books = 0.475/0.711 ≈ 0.668.

**8.4** Configuras `topK(40)` en un `ChatClient` que usa el starter de OpenAI apuntando a Groq. ¿Qué pasa en el libro (Spring AI 1.0) y qué pasa en la clase (2.1.0-M1)?
> La API de OpenAI no tiene top-k. Con 1.0, según Walls, da un error. En 2.1.0-M1, `OpenAiChatModel` lo ignora y solo registra un warning, así que la opción no tiene efecto. Para usar top-k hace falta un proveedor que lo soporte, como Ollama.

**8.5** ¿Qué diferencia hay entre frequency penalty y presence penalty? Pones `max-tokens: 50` y la respuesta llega a medias: ¿qué metadato lo confirma?
> Frequency penalty castiga un token en proporción a cuántas veces apareció; presence penalty, con una cantidad fija si apareció al menos una vez (empuja a temas nuevos). Con Groq ninguna tiene efecto todavía. La respuesta cortada se confirma con `finishReason = length` en los metadatos: el tope corta, no resume.

## 9. Contexto en conversaciones
**9.1** ¿Por qué un chat con LLM necesita que la aplicación guarde el historial? ¿Qué pasa con el costo si se envía completo?
> El LLM es stateless: cada petición es independiente. La aplicación reenvía los mensajes anteriores para que el modelo tenga el contexto. Si se envía completo, los input tokens crecen en cada turno: sube el costo y en algún momento se desborda la context window.

**9.2** Compara ventana deslizante, resumen y RAG para manejar una conversación larga. ¿Cuál recuerda un dato que el usuario dio en el primer mensaje, hace 50 turnos?
> La ventana deslizante envía los N más recientes: ese dato ya salió. El resumen lo conserva si el resumen lo incluyó (puede perder detalles). RAG o una memoria con vector store lo recupera si es relevante para la pregunta actual, porque elige por similitud y no por antigüedad.

## Ejercicios prácticos
- **E1** (03.langchain4j): mueve el `@SystemMessage` de `AsistenteProgramacion` a un archivo de recursos con `@SystemMessage(fromResource = "...")` y comprueba en el log (`logRequests`) que la petición no cambia.
- **E2**: crea un AI Service `Traductor` con `@UserMessage("Traduce al {{idioma}}: {{texto}}")` y dos parámetros `@V`. Observa en el log cómo queda el mensaje user.
- **E3**: cambia `Persona` para que incluya `List<String> habilidades` y extrae los datos de un texto con varias habilidades. Revisa en el log el JSON de formato que añade LangChain4j.
- **E4**: reescribe `ChatStreamingModelMain` con `CountDownLatch` en lugar del `AtomicInteger` y el polling.
- **E5** (04.spring-ai): agrega un `@PostMapping("/ask")` que reciba `record Question(String question)` y devuelva `record Answer(String answer)`, como en Walls-AI 1.1.2. Prueba con `curl -H "Content-type: application/json" -d '{"question":"..."}' localhost:8090/ask`.
- **E6** (04.spring-ai): agrega un mensaje system con `.system("…")` y una plantilla `{tema}` con `.user(u -> u.text("Explica {tema} en 3 líneas").param("tema", tema))`. Compara con `@SystemMessage`/`@V` de LangChain4j (§2).
- **E7** (opcional, modelo local): levanta `llama-server` (llama.cpp) u Ollama con un modelo pequeño y apunta `base-url` a él. Compara velocidad y calidad con `gpt-oss-120b`.
- **E8** (05.spring-prompt): agrega a `system-prompt.st` un placeholder `{materia}` y pásalo con `.param("materia", …)`. Luego quita el `.param` y observa la excepción del renderizador. Ojo: con params, el system se renderiza y cualquier `{…}` literal del sílabo se tomaría como placeholder.
- **E9** (05.spring-prompt): expón `POST /chat/usage` que devuelva `record Respuesta(String texto, Integer promptTokens, Integer completionTokens)` usando `call().chatResponse()` (§5). Compara los tokens con y sin el sílabo en el system.
- **E10** (05.spring-prompt): haz la misma pregunta 5 veces con `temperature: 0.1` y 5 con `1.5` (propiedad `spring.ai.openai.chat.temperature` en `application.yml`). Compara la variedad de las respuestas. Prueba también `max-completion-tokens: 30` y revisa `finishReason`.
- **E11** (Java puro): con los métodos `softmax`, `topP` y `muestrear` de §8, muestrea 1000 veces los logits de Raschka (`4.51, 0.89, -1.90, 6.75, 1.63, -1.62, -1.89, 6.28, 1.79`) con T = 0.1, 1 y 5, y cuenta cuántas veces sale cada índice (es el ejercicio 5.1 de Raschka).
