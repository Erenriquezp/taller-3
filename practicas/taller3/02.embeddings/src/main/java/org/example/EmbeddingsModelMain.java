package org.example;

import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.model.embedding.onnx.OnnxEmbeddingModel;
import dev.langchain4j.model.output.Response;

public class EmbeddingsModelMain {
    static void main() {
        OnnxEmbeddingModel model = Modelos.e5Small();

        // e5 exige prefijo: "query: " para tareas simétricas o embeddings sueltos (ficha del modelo, FAQ 1)
        var text = "query: Hola, como estas?";

        Response<Embedding> response = model.embed(text);
        Embedding embedding = response.content();

        System.out.println("Embedding dimension = " + embedding.dimension());   // 384
        System.out.println("Embedding vector = " + embedding.vectorAsList());

        // LangChain4j normaliza el vector (norma L2 = 1): coseno = producto punto
        double norma = 0;
        for (float v : embedding.vector()) norma += v * v;
        System.out.printf("Norma L2 = %.4f%n", Math.sqrt(norma));
    }
}
