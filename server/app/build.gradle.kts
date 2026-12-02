plugins {
    java
    id("org.springframework.boot")
}

description = "RAG example application"

dependencies {
    implementation(project(":server:services:chat-service"))
    implementation(project(":server:services:conversation-service"))
    implementation(project(":server:services:file-service"))
    implementation(project(":server:services:kafka:config"))
    implementation(project(":server:services:kafka:consumer"))
    implementation(project(":server:services:kafka:producer"))
    implementation(project(":server:services:rag-analytics"))

    // runtime wiring shared by the services: embeddings + pgvector-backed VectorStore, schema, API docs
    implementation("org.springframework.ai:spring-ai-starter-model-google-genai")
    implementation("org.springframework.ai:spring-ai-google-genai-embedding")
    implementation("org.springframework.ai:spring-ai-pgvector-store")
    implementation("org.springframework.ai:spring-ai-autoconfigure-vector-store-pgvector")
    implementation("org.springframework.boot:spring-boot-starter-data-jdbc")
    implementation("org.springframework.boot:spring-boot-starter-webmvc")
    implementation("org.springframework.boot:spring-boot-starter-liquibase")
    implementation("org.springframework.boot:spring-boot-starter-restclient")
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:3.0.2")
    runtimeOnly("org.postgresql:postgresql")
}
