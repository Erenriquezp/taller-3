package com.programacion.taller3.langchain4j;

import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

import static com.programacion.taller3.langchain4j.ChatModelMain.*;

record Persona(String nombre, int edad, String ciudad) {}

interface Extractor {
    @UserMessage("""
            Eres un extractor de información de personas.
            Dada una descripción de una persona, extrae su nombre, edad y ciudad.
            Devuelve la información en formato JSON con las claves: nombre, edad, ciudad. {{texto}}
            """)
    Persona extraerInformacionContacto(@V("texto") String texto);
}

public class StructuredOutputMain {
    static void main() {
        var chatModel = OpenAiChatModel.builder()
                .baseUrl(BASE_URL)
                .apiKey(KEY)
                .modelName(MODEL)
                .maxTokens(1000)
                .logRequests(true)
                .logResponses(true)
                .build();

        // Sin supportedCapabilities(RESPONSE_FORMAT_JSON_SCHEMA), AiServices añade al prompt
        // "You must answer strictly in the following JSON format: {...}" y parsea la respuesta a Persona.
        var extractor = AiServices.builder(Extractor.class).chatModel(chatModel).build();

        var texto = "Juan Pérez es un ingeniero de software de 30 años que vive en Madrid.";

        var persona = extractor.extraerInformacionContacto(texto);

        System.out.println("Nombre: " + persona.nombre());
        System.out.println("Edad: " + persona.edad());
        System.out.println("Ciudad: " + persona.ciudad());
        System.out.println("Información extraída: " + persona);
    }
}
