package com.programacion.taller3.langchain4j;

import dev.langchain4j.model.openai.OpenAiChatModel;

public class ChatModelMain {

    // Groq exposes an OpenAI-compatible API under this path.
    final static String BASE_URL = "https://api.groq.com/openai/v1";
    // La key NO va en el código: se lee de la variable de entorno GROQ_API_KEY (https://console.groq.com/keys)
    final static String KEY = requireEnv("GROQ_API_KEY");
    final static String MODEL = "openai/gpt-oss-120b";

    static void main() {

        OpenAiChatModel chatModel = OpenAiChatModel.builder()
                .baseUrl(BASE_URL)
                .apiKey(KEY)
                .modelName(MODEL)
                .maxTokens(1000)
                .logRequests(true)
                .logResponses(true)
                .build();

        var respuesta = chatModel.chat("¿qué es LangChain4j?");
        System.out.println(respuesta);
    }

    static String requireEnv(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Define la variable de entorno " + name + " antes de ejecutar");
        }
        return value;
    }
}
