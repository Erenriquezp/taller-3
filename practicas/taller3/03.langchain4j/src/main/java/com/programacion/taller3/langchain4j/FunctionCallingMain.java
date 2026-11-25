package com.programacion.taller3.langchain4j;

import dev.langchain4j.agent.tool.Tool;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.tool.ToolArgumentsErrorHandler;
import dev.langchain4j.service.tool.ToolExecutionErrorHandler;

import java.time.LocalDateTime;

import static com.programacion.taller3.langchain4j.ChatModelMain.*;

class Herramientas {
    // La descripción es lo que el LLM lee para decidir si usa la tool: tiene que decir la verdad
    // sobre lo que devuelve (LocalDateTime.toString() da fecha Y hora ISO-8601, no "HH:MM:SS").
    @Tool("Obtiene la fecha y hora actuales del sistema en formato ISO-8601 (p. ej. 2026-11-24T15:17:03.123)")
    public String obtenerFechaHora() {
        return LocalDateTime.now().toString();
    }
}

interface MiAsistente {
    @SystemMessage("Eres un asistente útil y servicial que ayuda a los usuarios. " +
            "Utiliza la herramienta disponible para responder.")
    String chat(String message);
}

public class FunctionCallingMain {
    static void main() {

        var chatModel = OpenAiChatModel.builder()
                .baseUrl(BASE_URL)
                .apiKey(KEY)
                .modelName(MODEL)
                .maxTokens(1000)
                .logRequests(true)
                .logResponses(true)
                .build();

        var asistente = AiServices.builder(MiAsistente.class)
                .chatModel(chatModel)
                .tools(new Herramientas())
                // Manejo de errores explícito (LangChain4j 1.23 avisa que los defaults van a cambiar):
                // argumentos mal generados -> se le explica al LLM para que reintente;
                // excepción de la tool -> falla la llamada, salvo que la tool lance ToolErrorVisibleToLlm
                // (evita filtrar al proveedor mensajes internos: rutas, SQL, credenciales).
                .toolArgumentsErrorHandler(ToolArgumentsErrorHandler.sendExceptionMessageToLlm())
                .toolExecutionErrorHandler(ToolExecutionErrorHandler.failInvocationUnlessVisibleToLlm())
                .build();

        var respuesta = asistente.chat("que fecha y hora es?");
        System.out.println(respuesta);
    }
}


// Flujo (con logRequests/logResponses se ve en consola):
// 1. request: system + user + "tools": [{name: "obtenerFechaHora", description: ..., parameters: {}}]
// 2. response: assistant con "tool_calls" (finish_reason = tool_calls), sin texto
// 3. AiServices ejecuta Herramientas.obtenerFechaHora() y reenvía el historial + un mensaje role "tool" con el resultado
// 4. response final: assistant con la respuesta en texto (finish_reason = stop)
// Notas de clase sobre Spring AI vs LangChain4j y modelos locales (llama.cpp): u4-mcp/apuntes.md §1 y u2 §6.
