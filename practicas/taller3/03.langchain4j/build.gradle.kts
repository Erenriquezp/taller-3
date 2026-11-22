plugins {
    id("java")
}

group = "org.example"
version = "unspecified"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

repositories {
    mavenCentral()
}

val langchain4jVersion = "1.23.0"

dependencies {
    // Source: https://mvnrepository.com/artifact/dev.langchain4j/langchain4j
    implementation("dev.langchain4j:langchain4j:$langchain4jVersion")

    implementation("dev.langchain4j:langchain4j-open-ai:${langchain4jVersion}")
    // Source: https://mvnrepository.com/artifact/dev.langchain4j/langchain4j-embeddings
    implementation("dev.langchain4j:langchain4j-embeddings:${langchain4jVersion}-beta33")

    implementation("ch.qos.logback:logback-classic:1.6.6")
}

tasks.test {
    useJUnitPlatform()
}