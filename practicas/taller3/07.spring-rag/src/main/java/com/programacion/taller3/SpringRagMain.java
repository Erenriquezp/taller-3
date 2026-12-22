package com.programacion.taller3;

import io.qdrant.client.PointIdFactory;
import io.qdrant.client.QdrantClient;
import io.qdrant.client.QdrantGrpcClient;
import io.qdrant.client.ValueFactory;
import io.qdrant.client.VectorsFactory;
import io.qdrant.client.grpc.Points;
import org.springframework.ai.document.Document;
import org.springframework.ai.document.MetadataMode;
import org.springframework.ai.embedding.Embedding;
import org.springframework.ai.embedding.EmbeddingRequest;
import org.springframework.ai.embedding.EmbeddingResponse;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.transformers.TransformersEmbeddingModel;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

@SpringBootApplication
public class SpringRagMain {

    static void main(String[] args) {
        SpringApplication.run(SpringRagMain.class, args);
    }

    // Fase de indexación de RAG: PDF -> chunks -> embeddings -> Qdrant.
    // Spring ejecuta este CommandLineRunner automáticamente al arrancar.
    @Bean
    public CommandLineRunner test() {
        return args -> {
            System.out.println("Spring Boot Application started!");

            // 1. Leer el PDF: Tika extrae todo el texto en un solo Document
            Resource pdfResource = new ClassPathResource("docs/2023-10-24-INSTRUCTIVO GENERAL DE TITULACIÓN DE GRADO-signed.pdf");
            TikaDocumentReader reader = new TikaDocumentReader(pdfResource);
            List<Document> documents = reader.get();
            System.out.println("Number of documents read: " + documents.size());

            // 2. Dividir el texto en chunks de unos 300 tokens (e5 admite 512 como máximo)
            TokenTextSplitter splitter = TokenTextSplitter.builder()
                    .withChunkSize(300)
                    .build();
            List<Document> customChunks = splitter.apply(documents);
            System.out.println("Number of custom chunks: " + customChunks.size());

            // Mostrar el primer chunk para comprobar la lectura y el corte
            System.out.println();
            var chunk0 = customChunks.getFirst();
            System.out.println("Chunk 0 metadata: ");
            chunk0.getMetadata().forEach((key, value) -> System.out.println(key + ": " + value));
            System.out.println("Chunk 0 text: " + chunk0.getText());

            // 3. Cargar el modelo e5 local (ONNX). El try lo cierra al terminar
            try (TransformersEmbeddingModel embeddingModel = new TransformersEmbeddingModel(MetadataMode.ALL)) {
                embeddingModel.setModelResource("classpath:models/model.onnx");
                embeddingModel.setTokenizerResource("classpath:models/tokenizer.json");
                // Carga el modelo en memoria; Spring lo llamaría solo si fuera un @Bean
                embeddingModel.afterPropertiesSet();

                // 4. Convertir cada chunk en un vector de 384 números
                var textos = customChunks.stream().map(Document::getText).toList();
                EmbeddingRequest request = new EmbeddingRequest(textos, null);
                EmbeddingResponse response = embeddingModel.call(request);

                Embedding embedding = response.getResults().getFirst();
                System.out.println("Number of embeddings: " + response.getResults().size());
                System.out.println("Dimension of embedding: " + embedding.getOutput().length);
                System.out.println("Embedding values: " + Arrays.toString(embedding.getOutput()));

                // 5. Conectarse a Qdrant por gRPC (6334); false = sin TLS
                try (QdrantClient client = new QdrantClient(
                        QdrantGrpcClient.newBuilder("localhost", 6334, false).build())) {
                    // Los embeddings vienen en el mismo orden que los textos
                    int index = 1;
                    for (var it : response.getResults()) {
                        var vector = it.getOutput();
                        System.out.println("Embedding size " + vector.length);

                        // Punto = id + vector (para buscar) + payload (el texto que se dará al LLM)
                        var puntos = List.of(
                                Points.PointStruct.newBuilder()
                                        .setId(PointIdFactory.id(index))
                                        .setVectors(VectorsFactory.vectors(vector))
                                        .putAllPayload(Map.of("text", ValueFactory.value(textos.get(index - 1))))
                                        .build()
                        );
                        // upsert inserta o reemplaza si el id ya existe; get() espera a que termine.
                        // La colección "test-rag" debe existir (384 dimensiones, Cosine)
                        client.upsertAsync("test-rag", puntos).get();
                        index++;
                    }
                }
            }
        };
    }
}
