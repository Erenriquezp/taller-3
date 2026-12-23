package com.programacion.taller3;

import com.pgvector.PGvector;
import org.springframework.ai.document.Document;
import org.springframework.ai.document.MetadataMode;
import org.springframework.ai.embedding.EmbeddingRequest;
import org.springframework.ai.embedding.EmbeddingResponse;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.transformers.TransformersEmbeddingModel;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

// Fase de carga: PDF -> chunks -> embeddings -> PGVector.
public class VectorStoreMain {

    static void main(String[] args) throws Exception {
        // 1. Leer el PDF: Tika extrae todo el texto en un solo Document
        Resource pdfResource = new ClassPathResource("docs/2023-10-24-INSTRUCTIVO GENERAL DE TITULACIÓN DE GRADO-signed.pdf");
        TikaDocumentReader reader = new TikaDocumentReader(pdfResource);
        List<Document> documents = reader.get();
        System.out.println("Number of documents read: " + documents.size());

        // 2. Dividir el texto en chunks de unos 300 tokens (e5 admite 512 como máximo)
        TokenTextSplitter splitter = TokenTextSplitter.builder()
                .withChunkSize(300)
                .build();
        List<Document> chunks = splitter.apply(documents);
        System.out.println("Number of chunks: " + chunks.size());

        // 3. Cargar el modelo e5 local (ONNX). El try lo cierra al terminar
        try (TransformersEmbeddingModel embeddingModel = new TransformersEmbeddingModel(MetadataMode.ALL)) {
            embeddingModel.setModelResource("classpath:models/model.onnx");
            embeddingModel.setTokenizerResource("classpath:models/tokenizer.json");
            embeddingModel.afterPropertiesSet();

            // 4. Convertir cada chunk en un vector de 384 números
            var textos = chunks.stream().map(Document::getText).toList();
            EmbeddingRequest request = new EmbeddingRequest(textos, null);
            EmbeddingResponse response = embeddingModel.call(request);
            System.out.println("Number of embeddings: " + response.getResults().size());
            System.out.println("Dimension of embedding: " + response.getResults().getFirst().getOutput().length);

            // 5. Conectarse a PostgreSQL por JDBC
            try (Connection connection = DriverManager.getConnection(
                    "jdbc:postgresql://localhost:5433/rag", "postgres", "postgres")) {

                // Activar PGVector y crear la tabla; la dimensión debe ser la del modelo
                try (Statement statement = connection.createStatement()) {
                    statement.execute("CREATE EXTENSION IF NOT EXISTS vector");
                    statement.execute("""
                            CREATE TABLE IF NOT EXISTS test_rag (
                                id        INTEGER PRIMARY KEY,
                                text      TEXT NOT NULL,
                                embedding VECTOR(384) NOT NULL
                            )
                            """);
                }
                PGvector.registerTypes(connection);

                // Inserta la fila, o la reemplaza si el id ya existe
                String sql = """
                        INSERT INTO test_rag (id, text, embedding) VALUES (?, ?, ?)
                        ON CONFLICT (id) DO UPDATE SET text = EXCLUDED.text, embedding = EXCLUDED.embedding
                        """;
                try (PreparedStatement insert = connection.prepareStatement(sql)) {
                    // Los embeddings vienen en el mismo orden que los textos
                    int index = 1;
                    for (var it : response.getResults()) {
                        insert.setInt(1, index);
                        insert.setString(2, textos.get(index - 1));
                        insert.setObject(3, new PGvector(it.getOutput()));
                        insert.executeUpdate();
                        index++;
                    }
                    System.out.println("Number of rows saved: " + (index - 1));
                }
            }
        }
    }
}
