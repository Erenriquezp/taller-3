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
                .toolArgumentsErrorHandler(ToolArgumentsErrorHandler.sendExceptionMessageToLlm())
                .toolExecutionErrorHandler(ToolExecutionErrorHandler.failInvocationUnlessVisibleToLlm())
                .build();

        var respuesta = asistente.chat("que fecha y hora es?");
        System.out.println(respuesta);
    }
}
