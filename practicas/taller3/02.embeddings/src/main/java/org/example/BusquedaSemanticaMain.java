package org.example;

import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.model.embedding.onnx.OnnxEmbeddingModel;
import dev.langchain4j.model.output.Response;
import dev.langchain4j.store.embedding.CosineSimilarity;

import java.util.List;

public class BusquedaSemanticaMain {
    static void main() {
        OnnxEmbeddingModel model = Modelos.e5Small();

        var documentos = List.of(
                "Java es un lenguaje de programacion orientado a objetos",
                "Python es un lenguaje popular en inteligencia artificial",
                "Los embeddings representan texto como vectores"
        );

        // Búsqueda = tarea asimétrica: documentos con "passage: ", consulta con "query: "
        List<Embedding> embeddings = documentos.stream()
                .map(d -> "passage: " + d)
                .map(model::embed)
                .map(Response::content)
                .toList();

        var consulta = "programacion orientada a objetos";
        var embeddingConsulta = model.embed("query: " + consulta).content();

        int mejorIndice = 0;
        double mejorScore = -1.0;   // coseno mínimo posible

        for (int i = 0; i < embeddings.size(); i++) {
            double score = CosineSimilarity.between(embeddingConsulta, embeddings.get(i));
            System.out.printf("Documento %d - similitud: %.4f%n", i, score);
            if (score > mejorScore) {
                mejorScore = score;
                mejorIndice = i;
            }
        }
        System.out.printf("Mejor resultado: [%d] - %s%n", mejorIndice, documentos.get(mejorIndice));
        System.out.println("Similitud = " + mejorScore);
    }
}
