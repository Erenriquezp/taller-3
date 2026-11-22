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

## Ejercicios prácticos
- **E1** (03.langchain4j): mueve el `@SystemMessage` de `AsistenteProgramacion` a un archivo de recursos con `@SystemMessage(fromResource = "...")` y comprueba en el log (`logRequests`) que la petición no cambia.
- **E2**: crea un AI Service `Traductor` con `@UserMessage("Traduce al {{idioma}}: {{texto}}")` y dos parámetros `@V`. Observa en el log cómo queda el mensaje user.
- **E3**: cambia `Persona` para que incluya `List<String> habilidades` y extrae los datos de un texto con varias habilidades. Revisa en el log el JSON de formato que añade LangChain4j.
- **E4**: reescribe `ChatStreamingModelMain` con `CountDownLatch` en lugar del `AtomicInteger` y el polling.
