# U2 · Ejercicios y preguntas de repaso

Numeración = sección de `apuntes.md`. Responde antes de leer la solución.

## 1. Invocar un LLM
**1.1** ¿Por qué un cliente de OpenAI sirve para llamar a Groq? ¿Qué hay que cambiar?
> Groq implementa la misma API HTTP (`/chat/completions`, mismo JSON). Basta con cambiar la URL base, la API key y el nombre del modelo.

**1.2** En un `@RestController` de Spring AI nadie crea el `ChatClient.Builder` con `new`. ¿De dónde sale y qué lo configura? ¿Qué ventaja tiene?
> Lo crea la autoconfiguración del starter al arrancar Spring Boot y Spring lo inyecta por constructor. Lo configuran las propiedades `spring.ai.openai.*` de `application.yml`. Ventaja: cambiar de proveedor o modelo solo cambia la configuración (y el starter), no el código.

**1.3** ¿Por qué no se puede escribir `assertEquals("Paris", servicio.ask("¿Capital de Francia?"))` contra el LLM real? ¿Qué hace Walls?
> La generación es probabilística: la misma pregunta puede dar "Paris" o "La capital es París.". Walls reemplaza la API por un mock (WireMock) que devuelve un JSON fijo para probar el código; la calidad de las respuestas reales la mide con evaluators.

## 2. Prompt engineering
**2.1** Compara zero-shot y few-shot. ¿Por qué few-shot es difícil de combinar con RAG?
> Zero-shot solo describe la tarea; few-shot añade pares de ejemplo entrada→salida. Con RAG el prompt ya es largo por el contexto recuperado, y los ejemplos lo alargan aún más (costo y context window).

**2.2** ¿Qué es Chain of Thought y qué es self-consistency? ¿Cuándo usar cada uno?
> CoT: pedir al modelo que razone paso a paso antes de responder; mejora tareas de matemáticas, lógica y sentido común. Self-consistency: subir la temperature, generar varias respuestas y elegir la más frecuente; funciona bien con salidas cortas (clasificación, extracción). Con modelos de razonamiento no hace falta CoT.

**2.3** El system prompt dice "si no sabes, responde No tengo información". ¿Garantiza que el modelo no invente? ¿Qué lo hace más fiable?
> No: el modelo puede alucinar una respuesta convincente igual. Ayuda dar contexto pertinente (stuffing o RAG), ser específico en el rol y bajar la temperature.

## 3. Templates, roles y stuffing
**3.1** ¿Qué ventajas tiene una prompt template en un archivo `.st` frente a concatenar strings?
> El prompt queda en un solo lugar, legible y versionado aparte del código; los datos entran por placeholders con nombre (`{x}` + `.param`) y el prompt se puede ajustar sin tocar la lógica.

**3.2** ¿Qué va en el mensaje system y qué en el user? ¿Por qué separarlos? ¿Para qué sirven los roles assistant y tool?
> System: instrucciones de la aplicación (rol, reglas, formato, contexto). User: la pregunta. Separarlos ayuda al modelo a distinguir órdenes de datos y mejora las respuestas en prompts complejos. Assistant: respuestas anteriores del modelo, que se reenvían como historial. Tool: el resultado de ejecutar una herramienta.

**3.3** La plantilla dice `Answer this question about {game}: {question}` y el código hace `.param("gameTitle", …).param("question", …)`. ¿Qué pasa?
> Spring AI valida la plantilla: falta el valor de `{game}`, así que lanza una excepción antes de llamar al modelo. Es la errata del listado 3.2 de Walls.

**3.4** Compara prompt stuffing con fine-tuning para que un LLM responda sobre un juego que salió ayer. ¿Qué limita al stuffing?
> Stuffing: inmediato, barato y sin entrenar. Fine-tuning: requiere datos, tiempo y conocimientos de data science, y hay que repetirlo con cada cambio. Al stuffing lo limitan la context window y el costo en tokens por llamada, y solo sirve si el contexto es pertinente; RAG lo resuelve metiendo solo los fragmentos relevantes.

## 4. Contexto en conversaciones
**4.1** ¿Por qué un chat necesita que la aplicación guarde el historial? ¿Qué pasa con el costo si se envía completo?
> El LLM es stateless. La aplicación reenvía los mensajes anteriores para que el modelo tenga el contexto. Enviado completo, los input tokens crecen en cada turno: sube el costo y en algún momento se desborda la context window.

**4.2** Compara ventana deslizante, resumen y RAG. ¿Cuál recuerda un dato que el usuario dio hace 50 turnos?
> La ventana envía lo más reciente: ese dato ya salió. El resumen lo conserva si lo incluyó (puede perder detalles). RAG lo recupera si es relevante para la pregunta actual, porque elige por similitud y no por antigüedad.

## 5. Configuración de generación
**5.1** ¿Qué hace la temperature matemáticamente? ¿Qué pasa con T → 0 y con T grande?
> Divide los logits por T antes del softmax. T < 1 concentra la probabilidad en el token más probable (≈ greedy); T > 1 la aplana (más variedad e incoherencias: "every effort moves you pizza" con T = 5); T = 1 no cambia nada.

**5.2** Compara top-k y top-p. ¿Por qué se dice que top-p es adaptativo?
> Ambos recortan candidatos y renormalizan antes del sorteo. Top-k deja siempre k tokens; top-p deja el conjunto mínimo cuya probabilidad acumulada llega a p. Si el modelo está seguro queda un solo token; si duda, quedan muchos.

**5.3** Con books 0.475, coins 0.236, records 0.129, arts 0.096, stamps 0.064: ¿qué queda con top-p = 0,8 y con top-k = 2? ¿Cuánto vale books en cada caso?
> Top-p: books + coins = 0.711 < 0.8; con records, 0.84 → quedan los tres; books = 0.475/0.84 ≈ 0.565. Top-k 2: books y coins; books = 0.475/0.711 ≈ 0.668.

**5.4** Diferencia entre frequency y presence penalty. Pones `max tokens = 50` y la respuesta llega a medias: ¿por qué y qué metadato lo confirma?
> Frequency resta según cuántas veces apareció el token; presence, una cantidad fija si apareció al menos una vez (empuja a temas nuevos). Max tokens corta la generación, no la resume: `finish_reason = length`.

## 6. Salida estructurada
**6.1** ¿Cómo consigue el framework devolver un objeto Java a partir de la respuesta del LLM?
> Añade al prompt instrucciones de formato con el JSON Schema del tipo y deserializa el JSON de la respuesta. Si el modelo soporta JSON Schema nativo, se envía en `response_format` y el proveedor lo hace cumplir.

**6.2** ¿Por qué puede fallar con un modelo pequeño? ¿Por qué hace falta `ParameterizedTypeReference` para una lista?
> Con instrucciones en el prompt, el formato es solo una petición: el modelo puede añadir texto y el parseo falla. `List<String>.class` no existe por type erasure; `ParameterizedTypeReference` conserva el tipo genérico.

## 7. Streaming
**7.1** ¿Qué mejora el streaming: la latencia total o la percibida?
> La percibida: el modelo tarda lo mismo en generar todo, pero el primer token llega mucho antes y el usuario ve progreso.

**7.2** ¿Por qué no conviene combinar streaming con salida estructurada?
> El JSON llega en fragmentos y no se puede parsear hasta tenerlo completo, así que se pierde la ventaja del streaming.

**7.3** ¿Qué es SSE y en qué se diferencia de WebSocket? ¿Por qué SSE alcanza para un chat con un LLM?
> Una respuesta HTTP (`text/event-stream`) que queda abierta y por la que el servidor envía bloques `data:`. Va solo de servidor a cliente; WebSocket es bidireccional. Alcanza porque el usuario manda un mensaje completo (un POST) y lo único que llega poco a poco es la respuesta.

**7.4** ¿Qué problema resuelve AG-UI que no resuelve un `Flux<String>`? Ordena los eventos de una respuesta de solo texto.
> El `Flux<String>` solo transporta texto. AG-UI tipa los eventos (texto, tools, estado, errores), así que una misma interfaz sirve para cualquier agente compatible. Orden: `RUN_STARTED` → `TEXT_MESSAGE_START` → `TEXT_MESSAGE_CONTENT` (varios, cada uno con un `delta`) → `TEXT_MESSAGE_END` → `RUN_FINISHED`. Si falla a mitad, `RUN_ERROR`.

**7.5** Compara MCP, A2A y AG-UI. ¿Un `ChatClient` con un system prompt es un agente?
> MCP: agente ↔ herramientas y datos. A2A: agente ↔ agente. AG-UI: agente ↔ usuario. Son complementarios. Con la definición de Anthropic no es un agente: no planifica pasos ni usa tools; ni siquiera llega a *augmented LLM* (le faltan retrieval, tools y memoria). Con la de Walls (un flujo que usa un LLM para un objetivo) podría llamarse así.

## 8. Metadatos
**8.1** En Spring AI, `content()` devuelve solo el texto. ¿Cómo obtienes el uso de tokens? ¿Por qué podría venir vacío?
> Con `call().chatResponse()` (o `responseEntity(Tipo.class)`) y `getMetadata().getUsage()`: prompt, completion y total tokens. Viene vacío si el proveedor no devuelve `usage` (Walls: Ollama, Mistral).

**8.2** ¿Qué son los logprobs y para qué sirven? ¿Qué indica un logprob de −0,01 frente a uno de −4?
> El logaritmo de la probabilidad que el modelo asignó a cada token generado; con `top_logprobs`, también las alternativas. −0,01 ≈ probabilidad 0,99 (seguro); −4 ≈ 0,018 (dudoso). Sirven para medir la confianza de una respuesta.

**8.3** ¿Qué relación hay entre log-probs, cross-entropy y perplexity?
> La cross-entropy es el promedio negativo de los log-probs de los tokens correctos. La perplexity es e^(cross-entropy): el número de tokens entre los que el modelo "duda" en cada paso. Menor es mejor.

## Ejercicios prácticos
- **E1** (05.spring-prompt): agrega un placeholder `{materia}` al system y pásalo con `.param`. Luego quita el `.param` y observa la excepción.
- **E2** (05.spring-prompt): expón `POST /chat/usage` que devuelva el texto y los tokens de entrada y salida con `call().chatResponse()`. Compara los tokens con y sin el sílabo en el system.
- **E3**: haz la misma pregunta 5 veces con `spring.ai.openai.chat.temperature` en 0,1 y en 1,5 y compara la variedad. Prueba `max-completion-tokens: 30` y revisa `finishReason`.
- **E4**: agrega a una plantilla 3 ejemplos few-shot de clasificación de sentimiento y compara con la versión zero-shot.
- **E5** (05 + 06): con el chat abierto, mira en DevTools → Network la petición `/agent`: compara `messages` en el primer y el tercer turno y sigue los eventos SSE.
