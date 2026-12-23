plugins {
    java
}

group = "com.programacion.taller3"
version = "0.0.1-SNAPSHOT"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

repositories {
    mavenCentral()
}

dependencies {
    implementation(platform("org.springframework.ai:spring-ai-bom:2.1.0-M1"))

    // reader
    implementation("org.springframework.ai:spring-ai-tika-document-reader")

    // embeddings
    implementation("org.springframework.ai:spring-ai-transformers")

    // vector store (cliente directo: JDBC + tipo vector)
    implementation("org.postgresql:postgresql:42.7.15")
    implementation("com.pgvector:pgvector:0.1.6")
}
