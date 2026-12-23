package com.programacion.taller3.test;

import io.qdrant.client.QdrantClient;
import io.qdrant.client.QdrantGrpcClient;
import io.qdrant.client.QueryFactory;
import io.qdrant.client.grpc.Points;
import org.springframework.ai.document.MetadataMode;
import org.springframework.ai.embedding.EmbeddingRequest;
import org.springframework.ai.embedding.EmbeddingResponse;
import org.springframework.ai.transformers.TransformersEmbeddingModel;

import java.util.List;

// Fase de consulta de RAG: pregunta -> embedding -> chunks más parecidos en Qdrant.
// Ejecutar antes VectorStoreMain para llenar la colección.
public class VectorStoreSearchMain {

    // Debe usar el mismo modelo con el que se indexaron los chunks
    static float[] embed(String text) throws Exception {
        try (TransformersEmbeddingModel embeddingModel = new TransformersEmbeddingModel(MetadataMode.ALL)) {
            embeddingModel.setModelResource("classpath:models/model.onnx");
            embeddingModel.setTokenizerResource("classpath:models/tokenizer.json");
            embeddingModel.afterPropertiesSet();

            EmbeddingRequest request = new EmbeddingRequest(List.of(text), null);
            EmbeddingResponse response = embeddingModel.call(request);

            return response.getResults().getFirst().getOutput();
        }
    }

    static void main(String[] args) throws Exception {
        String textToSearch = "¿Cuál es el procedimiento para la titulación de grado?";
        float[] point = embed(textToSearch);

        try (QdrantClient client = new QdrantClient(
                QdrantGrpcClient.newBuilder("localhost", 6334, false).build())) {
            // Pide los 3 puntos más cercanos, con su payload (el texto del chunk)
            var querySpec = Points.QueryPoints.newBuilder()
                    .setCollectionName("test-rag")
                    .setLimit(3)
                    .setQuery(QueryFactory.nearest(point))
                    .setWithPayload(Points.WithPayloadSelector.newBuilder().setEnable(true).build())
                    .build();

            List<Points.ScoredPoint> searchResult = client.queryAsync(querySpec).get();

            for (var it : searchResult) {
                var payload = it.getPayloadMap();
                System.out.println("Score: " + it.getScore());
                System.out.println("Text: " + payload.get("text").getStringValue());
                System.out.println();
            }
        }
    }
}
