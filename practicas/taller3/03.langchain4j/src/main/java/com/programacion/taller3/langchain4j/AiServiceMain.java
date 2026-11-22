package com.programacion.taller3.langchain4j;

import com.programacion.taller3.langchain4j.utils.AsistenteProgramacion;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.service.AiServices;

import static com.programacion.taller3.langchain4j.ChatModelMain.*;

public class AiServiceMain {

    static void main() {
        var chatModel = OpenAiChatModel.builder()
                .baseUrl(BASE_URL)
                .apiKey(KEY)
                .modelName(MODEL)
                .maxTokens(1000)
                .logRequests(true)
                .logResponses(true)
                .build();

        var asistente = AiServices.create(AsistenteProgramacion.class, chatModel);
        var respuesta = asistente.responderPregunta("¿qué es LangChain4j?");
        System.out.println(respuesta);

        System.out.println("-----------------------------------");
        String contexto = """
                Para obtener el titulo de Ingenieria en Sistemas Computacionales,
                se deben cumplir los siguientes requisitos:
                1. Aprobar todas las materias del plan de estudios.
                2. Realizar y aprobar el servicio social.
                3. Realizar y aprobar la residencia profesional.
                """;
        // Pregunta que el modelo ya sabe responder: el contexto no tiene nada que ver y se ignora
        var respuesta2 = asistente.consultar("¿qué es Springboot?", contexto);
        System.out.println(respuesta2);

        System.out.println("-----------------------------------");
        // Pregunta que solo se responde con el contexto inyectado (la idea base de RAG, U3)
        var respuesta3 = asistente.consultar(
                "¿Qué requisitos hay para obtener el título de Ingeniería en Sistemas Computacionales?", contexto);
        System.out.println(respuesta3);
    }
}
