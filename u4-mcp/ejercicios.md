# U4 · Ejercicios y preguntas de repaso

Numeración = sección de `apuntes.md`. Responde antes de leer la solución.

## 1. Tool calling
**1.1** ¿El LLM ejecuta el método de la tool? Describe quién hace qué en cada paso.
> No. El LLM recibe la definición de la tool y responde con `tool_calls` (nombre + argumentos JSON, `finish_reason = tool_calls`). La aplicación ejecuta el método, agrega un mensaje `tool` con el resultado y el mismo `tool_call_id`, y reenvía. El LLM genera la respuesta final (`finish_reason = stop`).

**1.2** ¿Por qué "¿qué hora es en Quito?" no se resuelve con RAG y sí con una tool?
> RAG recupera documentos indexados de antemano; la hora cambia a cada instante. Una tool obtiene el dato en el momento, desde la lógica de la aplicación, y además puede actuar (escribir en una BD).

**1.3** ¿Por qué importa tanto la descripción de `@Tool`? ¿Qué estaba mal en la de clase?
> Junto con el nombre y el esquema de parámetros, es lo único que el modelo ve para decidir si usa la tool e interpretar su resultado. La de clase decía "HH:MM:SS" y el método devolvía fecha y hora ISO-8601.

**1.4** ¿Cuántas llamadas al modelo hace una pregunta que usa una tool? ¿Por qué la segunda gasta más tokens?
> Al menos dos. La segunda reenvía system, user, el mensaje con `tool_calls`, el mensaje `tool` con el resultado y otra vez las definiciones de tools (Walls: 78 → 128 tokens).

## Ejercicios prácticos
- **E1** (03.langchain4j): agrega una tool con parámetro, `obtenerHoraEn(@P("Zona horaria IANA") String zona)`, pregunta "¿qué hora es en Tokio?" y mira en el log qué zona eligió el modelo.
- **E2** (04.spring-ai): replica la tool en Spring AI con un `@Component` y `builder.defaultTools(...)`.
