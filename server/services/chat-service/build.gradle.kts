plugins {
    `java-library`
}

dependencies {
    implementation(project(":server:services:conversation-service"))
    implementation(project(":server:services:kafka:config"))
    implementation(project(":server:services:kafka:producer"))

    implementation("org.springframework.ai:spring-ai-starter-model-google-genai")
    implementation("org.springframework.ai:spring-ai-rag")
    implementation(project(":server:services:rag-analytics"))
    implementation("org.springframework.boot:spring-boot-starter-webmvc")
}