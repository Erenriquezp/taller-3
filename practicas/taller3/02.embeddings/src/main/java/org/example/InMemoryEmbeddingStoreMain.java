package org.example;

import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.onnx.OnnxEmbeddingModel;
import dev.langchain4j.store.embedding.CosineSimilarity;
import dev.langchain4j.store.embedding.EmbeddingSearchRequest;
import dev.langchain4j.store.embedding.EmbeddingSearchResult;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;

import java.util.List;

public class InMemoryEmbeddingStoreMain {
    static void main() {
        OnnxEmbeddingModel model = Modelos.e5Small();

        var documentos = List.of(
                "Java es un lenguaje de programacion orientado a objetos",
                "Python es un lenguaje popular en inteligencia artificial",
                "Los embeddings representan texto como vectores"
        );
        InMemoryEmbeddingStore<TextSegment> store = new InMemoryEmbeddingStore<>(); // se puede reemplazar con una db

        documentos.forEach(it -> {
            String key = "doc" + (store.size() + 1);
            var embedding = model.embed("passage: " + it);       // el prefijo solo va al vector...
            store.add(key, embedding.content(), TextSegment.from(it)); // ...el texto guardado queda limpio
        });

        var consulta = "programacion orientada a objetos";
        var searchQuery = EmbeddingSearchRequest.builder()
                .queryEmbedding(model.embed("query: " + consulta).content())
                .maxResults(2) // top k
                // .minScore(0.85) // umbral opcional, en la escala de score (no de coseno)
                .build();

        EmbeddingSearchResult<TextSegment> searchResult = store.search(searchQuery);

        // score = (coseno + 1) / 2  (RelevanceScore.fromCosineSimilarity): rango [0, 1], no [-1, 1]
        for (var it : searchResult.matches()) {
            System.out.printf("Score: %.4f (coseno %.4f) - %s%n",
                    it.score(), CosineSimilarity.fromRelevanceScore(it.score()), it.embedded().text());
        }
    }
}
