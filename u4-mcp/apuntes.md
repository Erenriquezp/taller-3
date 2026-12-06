# U4 · Model Context Protocol (MCP)

> Sem. 13 (tools) se adelantó en clase; sem. 14–16 (MCP: introducción, clientes, servidores) pendientes. Entra en la sumativa 2.

---

## 1. Tool calling (function calling)  [clase] [práctica 03.langchain4j] [libro: Walls-AI, cap. 6]
**Resumen.** Un LLM no conoce datos en tiempo real ni puede actuar. Con **tools**, la aplicación describe en el request qué funciones tiene; el modelo, en vez de responder, **pide** ejecutar una con ciertos argumentos; la aplicación la ejecuta y le devuelve el resultado; con eso el modelo responde. **El LLM nunca ejecuta código**: solo genera un JSON con qué llamar.

**Conceptos clave.** tool definition (name + description + JSON Schema) · `tool_calls` · `finish_reason` · mensaje `tool` · `tool_call_id` · `@Tool` · tools frente a RAG

**Explicación.**
```mermaid
sequenceDiagram
  participant App as App (framework)
  participant LLM
  App->>LLM: 1. system + user + "tools": [{name, description, parameters}]
  LLM-->>App: 2. assistant: tool_calls [{id, name, arguments}]  (finish_reason = tool_calls)
  Note over App: 3. el framework ejecuta el método Java
  App->>LLM: 4. historial + {role: tool, tool_call_id, content: resultado}
  LLM-->>App: 5. respuesta en texto  (finish_reason = stop)
```
- **Tools frente a RAG** [libro 6.1]: RAG trae información de **documentos** indexados de antemano; las tools la traen de la **lógica de la aplicación**: datos que cambian (la hora, el clima, una BD) y **acciones** (actualizar un registro, llamar a una API).
- **La descripción es parte del prompt**: el modelo decide si usa la tool solo por su nombre, descripción y esquema de parámetros. Una descripción que no dice la verdad lleva a usarla mal o a no usarla. ⚠️ La de clase decía "hora en formato HH:MM:SS" y el método devolvía fecha y hora ISO-8601; corregida.
- **Parámetros**: el modelo **deduce los argumentos** de la pregunta (Walls: "Jal, New Mexico" → `timeZone = America/Denver`).
- **Costo**: al menos **2 llamadas** al modelo; la segunda reenvía todo el historial más el resultado (Walls: 78 tokens la primera y 128 la segunda).
- **El framework hace el bucle**: LangChain4j (`AiServices`) y Spring AI (`ChatClient`) detectan `tool_calls`, ejecutan el método, arman el mensaje `tool` y reenvían. No todos los modelos soportan tools (gpt-oss en Groq sí).
- **Seguridad**: si la tool lanza una excepción, su mensaje puede filtrar datos internos (rutas, SQL, credenciales) al proveedor. Conviene no reenviar las excepciones al LLM salvo las que sean seguras (Walls-AI 10.2, no leído).

**LangChain4j ↔ Spring AI** [práctica + libro 6.1–6.3]:
| | LangChain4j | Spring AI |
|---|---|---|
| Declarar | `@Tool("descripción")` | `@Tool(name, description)` |
| Parámetro | `@P("…")` | `@ToolParam(description = "…")` |
| Registrar | `AiServices.builder(…).tools(obj)` | `.defaultTools(obj)` (todas las peticiones) o `.tools(obj)` en un `prompt()` (solo esa) |
| Como función | — | bean `Function<Req, Resp>` + `@Description`, registrado por nombre con `toolNames(…)` |

**Leer en el libro.** Walls-AI cap. 6 (6.1 ejemplo de la hora con los JSON de cada fase, fig. 6.1) · LangChain cap. 5 *What is a tool?*.

**Preguntas de repaso.** 1.1 · 1.2 · 1.3 · 1.4

---

## Anexo: prácticas (no entra en el examen teórico)
- **03.langchain4j `FunctionCallingMain`**: `@Tool` sobre `obtenerFechaHora()` (sin parámetros: `"parameters": {"type": "object", "properties": {}}`), registrado con `.tools(new Herramientas())`. Handlers configurados: `ToolArgumentsErrorHandler.sendExceptionMessageToLlm()` (argumentos inválidos → el LLM reintenta) y `ToolExecutionErrorHandler.failInvocationUnlessVisibleToLlm()` (excepción → falla, salvo `ToolErrorVisibleToLlm`).
- **Dudas abiertas**: comportamiento con varias tools pedidas a la vez (`parallel-tool-calls`) y límite de rondas del framework.
