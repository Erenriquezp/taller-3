package org.example;

import dev.langchain4j.model.embedding.onnx.OnnxEmbeddingModel;
import dev.langchain4j.model.embedding.onnx.PoolingMode;

import java.nio.file.Files;
import java.nio.file.Path;

final class Modelos {
    static final String ONNX = "multilingual-e5-small.onnx";
    static final String TOKENIZER = "multilingual-e5-small-tokenizer.json";

    private Modelos() {}

    static OnnxEmbeddingModel e5Small() {
        Path dir = dir();
        return new OnnxEmbeddingModel(dir.resolve(ONNX), dir.resolve(TOKENIZER), PoolingMode.MEAN);
    }

    static Path dir() {
        String explicit = System.getProperty("modelos.dir", System.getenv("MODELOS_DIR"));
        if (explicit != null) return Path.of(explicit);
        for (Path p = Path.of("").toAbsolutePath(); p != null; p = p.getParent()) {
            Path candidate = p.resolve("modelos");
            if (Files.exists(candidate.resolve(ONNX))) return candidate;
        }
        throw new IllegalStateException(
                "No se encontró modelos/" + ONNX + ". Descárgalo (ver resources/modelo.txt) o usa -Dmodelos.dir=<ruta>");
    }
}
