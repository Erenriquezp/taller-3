# U4 · Model Context Protocol (MCP)

Temas del sílabo:

- Sem. 13: Generación basada en herramientas (tool/function calling) → §1 (adelantado en clase, ~2026-11-24)
- Sem. 14: MCP: introducción
- Sem. 15: Clientes MCP
- Sem. 16: Servidores MCP

Lecturas: ver `bibliografia.md` § U4.

---

## 1. Tool calling (function calling)  [clase] [práctica 03.langchain4j `FunctionCallingMain`] [libro: Walls-AI, cap. 6]
**Resumen.** Un LLM no sabe nada en tiempo real (hora, clima, precios, el estado de tu BD) ni puede actuar. Con **tools**, la aplicación le describe en el prompt qué funciones tiene disponibles; el modelo, en lugar de responder, **pide** que se ejecute una con ciertos argumentos; la aplicación la ejecuta y le reenvía el resultado; con eso el modelo responde. **El LLM nunca ejecuta código**: solo genera un JSON que dice qué llamar.

**Conceptos clave.** tool / function · tool definition (name + description + JSON schema) · `tool_calls` · `finish_reason` · mensaje `role: tool` · `tool_call_id` · `@Tool` · `@P` / `@ToolParam` · tools vs RAG

**Explicación.**
```mermaid
sequenceDiagram
  participant App as App (AiServices / ChatClient)
  participant LLM
  App->>LLM: 1. system + user + "tools": [{name, description, parameters}]
  LLM-->>App: 2. assistant: tool_calls [{id, name, arguments}]  (finish_reason = tool_calls)
  Note over App: 3. el framework ejecuta el método Java
  App->>LLM: 4. historial + assistant(tool_calls) + {role: tool, tool_call_id, content: resultado}
  LLM-->>App: 5. assistant: respuesta en texto  (finish_reason = stop)
```
- **Por qué tools y no RAG** [libro 6.1]: RAG aporta información desde **documentos** (estáticos, indexados de antemano). Las tools la aportan desde **lógica de la aplicación**: datos que cambian a cada momento y, además, **acciones** (actualizar un registro, llamar a una API). La hora actual no se puede indexar en un vector store.
- **Qué viaja en el request** [libro 6.1.2; verificado con el log de la práctica]: cada tool se describe con `name`, `description` y `parameters` (un **JSON Schema** de los argumentos). El modelo decide si usarla **solo por el nombre y la descripción**: la descripción es parte del prompt.
  > ⚠️ El código de clase tenía `@Tool("Obtiene la hora actual en formato HH:MM:SS")`, pero `LocalDateTime.now().toString()` devuelve fecha **y** hora ISO-8601 (`2026-11-24T22:05:59.035`). Corregido: una descripción que miente sobre lo que hace la tool lleva al modelo a usarla mal o a no usarla.
- **Dos ida y vuelta** [libro]: una pregunta con tool cuesta (al menos) **2 llamadas** al modelo. En el ejemplo del libro: 78 tokens la primera y 128 la segunda, porque la segunda reenvía todo el historial más el resultado. Si el modelo pide varias tools, puede haber más rondas.
- **El framework hace el bucle** [clase + libro]: ni LangChain4j (`AiServices`) ni Spring AI (`ChatClient`) obligan a programar la invocación. Detectan `tool_calls`, ejecutan el método, arman el mensaje `tool` y reenvían. Sin framework habría que hacerlo a mano con el JSON de la API.
- **No todos los modelos soportan tools** [libro 6.1]: Walls lista proveedores con soporte (OpenAI, Anthropic, Gemini, **Groq**, Mistral, Ollama con algunos modelos…). `gpt-oss-120b` en Groq lo soporta.
- **Errores y seguridad** [práctica; aviso de LangChain4j 1.23]: hay dos fallos posibles: (a) el LLM genera argumentos inválidos; (b) la tool lanza una excepción. Por defecto, LangChain4j envía al LLM el mensaje de la excepción, que puede filtrar detalles internos (rutas, SQL, credenciales) al proveedor y a la memoria. La práctica configura lo recomendado: argumentos inválidos → se le explica al LLM para que reintente; excepción → falla la llamada, salvo que la tool lance `ToolErrorVisibleToLlm` a propósito. Más en Walls-AI 10.2 *Securing tools* (no leído).
- **Memoria** (U3 §2): si la ventana desaloja un mensaje assistant con `tool_calls`, también desaloja sus mensajes `tool`; una respuesta de tool sin su llamada rompe el formato que espera la API.

**LangChain4j ↔ Spring AI** [práctica + libro 6.1–6.3]:
| | LangChain4j | Spring AI |
|---|---|---|
| Declarar tool | `@Tool("descripción")` en un método | `@Tool(name = "…", description = "…")` (nombre por defecto = nombre del método) |
| Describir parámetro | `@P("…")` | `@ToolParam(description = "…")` |
| Registrar | `AiServices.builder(…).tools(new Herramientas())` | `.defaultTools(obj)` al construir el `ChatClient` (todas las peticiones) o `.tools(obj)` en un `prompt()` (solo esa) |
| Tool como función | — | Bean que implementa `Function<Req, Resp>` (o `Supplier`/`Consumer`) + `@Description`; se registra por nombre de bean con `toolNames("gameTools")`. La entrada debe ser un tipo propio (record), no `String` |
| Instancia | `new Herramientas()` | `@Component` inyectado por Spring |

**En Java** [práctica, LangChain4j]:
```java
class Herramientas {
    @Tool("Obtiene la fecha y hora actuales del sistema en formato ISO-8601 (p. ej. 2026-11-24T15:17:03.123)")
    public String obtenerFechaHora() { return LocalDateTime.now().toString(); }
}

interface MiAsistente {
    @SystemMessage("Eres un asistente útil y servicial… Utiliza la herramienta disponible para responder.")
    String chat(String message);
}

var asistente = AiServices.builder(MiAsistente.class)
        .chatModel(chatModel)
        .tools(new Herramientas())
        .toolArgumentsErrorHandler(ToolArgumentsErrorHandler.sendExceptionMessageToLlm())
        .toolExecutionErrorHandler(ToolExecutionErrorHandler.failInvocationUnlessVisibleToLlm())
        .build();
asistente.chat("que fecha y hora es?");
```
Mismo ejemplo en Spring AI [libro, listados 6.2–6.3]:
```java
@Component
public class TimeTools {
    @Tool(name = "getCurrentTime", description = "Get the current time in the specified time zone.")
    public String getCurrentTime(String timeZone) {          // el LLM elige la zona: "America/Denver"
        return LocalDateTime.now(ZoneId.of(timeZone)).toString();
    }
}
// en el controller:
this.chatClient = builder.defaultTools(timeTools).build();
```
Fíjate en la diferencia: la tool del libro recibe un parámetro (`timeZone`), y el LLM **deduce el argumento** a partir de la pregunta ("Jal, New Mexico" → `America/Denver`). La de clase no tiene parámetros: `"parameters": {"type": "object", "properties": {}}`.

**Spring AI frente a LangChain4j** [clase]: ambos llaman a las tools automáticamente. Spring AI es lo más común en aplicaciones empresariales porque se integra con Spring Boot (autoconfiguración, inyección de dependencias, beans `@Component` como tools). LangChain4j es más flexible y da control más fino sobre la interacción con el modelo y la gestión de memoria. Ambos soportan modelos locales y en la nube (U2 §6).

**Leer en el libro.** Walls-AI cap. 6 completo (6.1 ejemplo de la hora con los JSON de las 4 fases, fig. 6.1; 6.2 tool con BD; 6.3 tools como `Function`) · 10.2 *Securing tools* · LangChain cap. 5 *What is a tool?*, *Defining tools*.

**Preguntas de repaso.** 1.1 · 1.2 · 1.3 · 1.4 · 1.5

**Dudas abiertas.** ¿Qué pasa si el modelo pide dos tools a la vez (`parallel-tool-calls`)? ¿Cuántas rondas de tools permite el framework antes de cortar? Probar con logs.
