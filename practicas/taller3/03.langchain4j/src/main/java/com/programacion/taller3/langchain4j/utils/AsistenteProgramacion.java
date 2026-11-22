package com.programacion.taller3.langchain4j.utils;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

@SystemMessage(
        """
         Eres un asistente de programación que responde preguntas sobre programación y desarrollo de software.
         Proporciona respuestas claras y concisas. Si no sabes la respuesta, di "No sé" en lugar de inventar una respuesta.
         Evita dar explicaciones largas o irrelevantes. Mantén tus respuestas breves.
         Responde maximo con un párrafo de 5 lineas.
         """
)
public interface AsistenteProgramacion {
    String responderPregunta(String pregunta);

    @UserMessage(
            """
             Responde la pregunta: {{pregunta}}
             Si no sabes la respuesta, utiliza el siguiente contexto para responder: {{contexto}}
             """
    )
    String consultar(@V("pregunta") String pregunta, @V("contexto") String contexto);

}
