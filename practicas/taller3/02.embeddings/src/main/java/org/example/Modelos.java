package org.example;

import dev.langchain4j.model.embedding.onnx.OnnxEmbeddingModel;
import dev.langchain4j.model.embedding.onnx.PoolingMode;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Carga multilingual-e5-small desde la carpeta {@code modelos/} del proyecto raíz.
 * Sustituye las rutas absolutas del laboratorio (/home/labcom/...), que no existen en otra máquina.
 * Orden de búsqueda: -Dmodelos.dir=..., variable MODELOS_DIR, o {@code modelos/} en el directorio
 * de trabajo o en cualquiera de sus padres (sirve si se ejecuta desde la raíz o desde el módulo).
 */
final class Modelos {
    static final String ONNX = "multilingual-e5-small.onnx";
    static final String TOKENIZER = "multilingual-e5-small-tokenizer.json";

    private Modelos() {}

    /** e5 se entrenó con mean pooling (average_pool en la ficha del modelo). */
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
