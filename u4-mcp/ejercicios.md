# U4 · Ejercicios y preguntas de repaso

Numeración = sección de `apuntes.md`.

## 1. Tool calling
**1.1** ¿El LLM ejecuta el método `obtenerFechaHora()`? Describe quién hace qué en cada paso.
> No. El LLM solo recibe la descripción de la tool y responde con un mensaje assistant con `tool_calls` (nombre + argumentos en JSON) y `finish_reason = tool_calls`. La aplicación (AiServices o ChatClient) ejecuta el método Java, agrega un mensaje `role: tool` con el resultado y el mismo `tool_call_id`, y reenvía todo. El LLM genera la respuesta final (`finish_reason = stop`).

**1.2** ¿Por qué la pregunta "¿qué hora es en Quito?" no se resuelve con RAG y sí con una tool?
> RAG recupera fragmentos de documentos indexados de antemano. La hora cambia a cada instante: no hay documento que indexar. Una tool obtiene el dato en el momento de la pregunta, desde la lógica de la aplicación. Además, una tool puede actuar (escribir en una BD), cosa que RAG no hace.

**1.3** ¿Por qué importa tanto el texto de `@Tool("…")`? ¿Qué estaba mal en la versión de clase?
> Es lo único (junto con el nombre y el esquema de parámetros) que el modelo ve para decidir si usa la tool y cómo interpretar su resultado: es parte del prompt. La versión de clase decía "hora en formato HH:MM:SS", pero el método devuelve fecha y hora ISO-8601. Una descripción incorrecta puede hacer que el modelo no use la tool cuando debe o que malinterprete el resultado.

**1.4** Una pregunta que usa una tool, ¿cuántas llamadas al modelo hace y por qué la segunda gasta más tokens de entrada?
> Al menos dos. La segunda reenvía el system, el user, el mensaje assistant con `tool_calls`, el mensaje `tool` con el resultado y otra vez las definiciones de tools. En el ejemplo de Walls: 78 tokens la primera y 128 la segunda.

**1.5** En Spring AI, ¿qué diferencia hay entre `.defaultTools(timeTools)` y `.tools(timeTools)`? ¿Y entre registrar un objeto con `@Tool` y un bean `Function` con `toolNames(...)`?
> `defaultTools` se fija al construir el `ChatClient` y vale para todas sus peticiones; `tools` se pasa en un `prompt()` y vale solo para esa. Un objeto con métodos `@Tool` se pasa como instancia (puede tener varias tools); un bean que implementa `Function<Req, Resp>` se describe con `@Description`, se registra por nombre de bean (`toolNames("gameTools")`) y su entrada debe ser un tipo propio (record), no un `String`.

## Ejercicios prácticos
- **E1** (03.langchain4j): agrega a `Herramientas` una tool con parámetro, `obtenerHoraEn(@P("Zona horaria IANA, p. ej. America/Guayaquil") String zona)`, y pregunta "¿qué hora es en Tokio?". En el log, mira qué zona eligió el modelo en `arguments` y cómo aparece el parámetro en el JSON Schema.
- **E2** (04.spring-ai): replica `FunctionCallingMain` en Spring AI: una clase `@Component` con un método `@Tool`, inyectada en `ChatController` y registrada con `builder.defaultTools(...)`. Comprueba con `curl "localhost:8090/chat?message=que+hora+es"` que la tool se ejecuta (pon un log dentro del método).
- **E3**: haz que la tool lance una excepción con un mensaje "interno" (p. ej. una ruta de archivo). Con los handlers de la práctica, ¿qué ve el LLM y qué recibe el usuario? Cambia a `throw ToolErrorVisibleToLlm.from("…")` y compara.
