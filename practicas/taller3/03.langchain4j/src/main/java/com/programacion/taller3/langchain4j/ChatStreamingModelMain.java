package com.programacion.taller3.langchain4j;

import com.programacion.taller3.langchain4j.utils.MyStreamingChatResponseHandler;
import dev.langchain4j.model.openai.OpenAiStreamingChatModel;

import java.util.concurrent.atomic.AtomicInteger;

import static com.programacion.taller3.langchain4j.ChatModelMain.*;

public class ChatStreamingModelMain {
    static void main() throws InterruptedException {
        AtomicInteger count = new AtomicInteger(1);

        var chatModel = OpenAiStreamingChatModel.builder()
                .baseUrl(BASE_URL)
                .apiKey(KEY)
                .modelName(MODEL)
                .maxTokens(1000)
                .logRequests(true)
                .logResponses(true)
                .build();

        chatModel.chat("¿qué es LangChain4j?", new MyStreamingChatResponseHandler(count));
        while (count.get() > 0) {
            Thread.sleep(100);
        }
    }
}
