package com.programacion.taller3.langchain4j;

import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.Result;
import dev.langchain4j.service.SystemMessage;

import java.util.Scanner;

import static com.programacion.taller3.langchain4j.ChatModelMain.*;

@SystemMessage("Responde de manera concisa y clara a las preguntas que se te hagan.")
interface MiChat {
    Result<String> chat(String mensaje);
}
public class ChatMemoryMain {
    static void main() {
        var chatModel = OpenAiChatModel.builder()
                .baseUrl(BASE_URL)
                .apiKey(KEY)
                .modelName(MODEL)
                .maxTokens(1000)
                .logRequests(true)
                .logResponses(true)
                .build();

        // Ventana de 3 mensajes CONTANDO el SystemMessage, que nunca se desaloja:
        // quedan 2 mensajes de conversación (la pregunta actual + la respuesta anterior).
        // Con 3 el modelo "olvida" casi de inmediato; súbelo (p. ej. 10) para probar memoria real.
        ChatMemory memory = MessageWindowChatMemory.builder()
                .maxMessages(3)
                .build();

        var chat = AiServices.builder(MiChat.class)
                .chatModel(chatModel)
                .chatMemory(memory)
                .build();

        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.println("Escribe un mensaje (o 'salir' para terminar):");
            String mensaje = scanner.nextLine();
            if (mensaje.equalsIgnoreCase("salir")) {
                break;
            }
            Result<String> respuesta = chat.chat(mensaje);

            var texto = "Tokens: %s, respuesta: %s".formatted(respuesta.tokenUsage(), respuesta.content());
            System.out.println(texto);
        }
    }
}
