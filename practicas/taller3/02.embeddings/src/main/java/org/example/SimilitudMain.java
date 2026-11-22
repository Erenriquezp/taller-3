package org.example;

import dev.langchain4j.model.embedding.onnx.OnnxEmbeddingModel;
import dev.langchain4j.store.embedding.CosineSimilarity;

public class SimilitudMain {
    static void main() {
        OnnxEmbeddingModel model = Modelos.e5Small();

        // Similitud semántica = tarea simétrica: "query: " en las tres frases
        var embedding1 = model.embed("query: Cual es el area de un circulo?").content();
        var embedding2 = model.embed("query: Cual es el area de un cuadrado?").content();
        var embedding3 = model.embed("query: Que hora es?").content();

        // Calcular la similitud entre los embeddings
        double sim12 = CosineSimilarity.between(embedding1, embedding2);
        double sim13 = CosineSimilarity.between(embedding1, embedding3);
        double sim23 = CosineSimilarity.between(embedding2, embedding3);   // original: comparaba 1 con 3 otra vez

        System.out.println("sim12 = " + sim12);
        System.out.println("sim13 = " + sim13);
        System.out.println("sim23 = " + sim23);
        // e5 concentra los cosenos entre ~0.7 y 1.0 (temperatura 0.01 en el entrenamiento):
        // lo que importa es el orden relativo, no el valor absoluto.
    }
}
