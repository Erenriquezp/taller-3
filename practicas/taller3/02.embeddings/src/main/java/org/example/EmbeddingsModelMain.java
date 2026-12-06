package org.example;

import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.model.embedding.onnx.OnnxEmbeddingModel;
import dev.langchain4j.model.output.Response;

public class EmbeddingsModelMain {
    static void main() {
        OnnxEmbeddingModel model = Modelos.e5Small();

        var text = "query: Hola, como estas?";

        Response<Embedding> response = model.embed(text);
        Embedding embedding = response.content();

        System.out.println("Embedding dimension = " + embedding.dimension());
        System.out.println("Embedding vector = " + embedding.vectorAsList());

        double norma = 0;
        for (float v : embedding.vector()) norma += v * v;
        System.out.printf("Norma L2 = %.4f%n", Math.sqrt(norma));
    }
}
