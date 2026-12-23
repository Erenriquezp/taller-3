package com.programacion.taller3;

import com.pgvector.PGvector;
import org.springframework.ai.document.MetadataMode;
import org.springframework.ai.embedding.EmbeddingRequest;
import org.springframework.ai.embedding.EmbeddingResponse;
import org.springframework.ai.transformers.TransformersEmbeddingModel;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.List;

// Fase de consulta: pregunta -> embedding -> chunks más parecidos en PGVector.
// Ejecutar antes VectorStoreMain para llenar la tabla.
public class VectorStoreSearchMain {

    // Debe usar el mismo modelo con el que se cargaron los chunks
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
        PGvector vector = new PGvector(embed(textToSearch));

        try (Connection connection = DriverManager.getConnection(
                "jdbc:postgresql://localhost:5433/rag", "postgres", "postgres")) {
            PGvector.registerTypes(connection);

            // <=> es la distancia coseno (menor = más parecido); score = 1 - distancia
            String sql = """
                    SELECT text, 1 - (embedding <=> ?) AS score
                    FROM test_rag
                    ORDER BY embedding <=> ?
                    LIMIT 3
                    """;
            try (PreparedStatement query = connection.prepareStatement(sql)) {
                query.setObject(1, vector);
                query.setObject(2, vector);

                try (ResultSet result = query.executeQuery()) {
                    while (result.next()) {
                        System.out.println("Score: " + result.getDouble("score"));
                        System.out.println("Text: " + result.getString("text"));
                        System.out.println();
                    }
                }
            }
        }
    }
}
