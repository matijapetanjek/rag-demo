plugins {
    `java-library`
}

dependencies {
    implementation(project(":server:services:kafka:config"))
    implementation(project(":server:services:rag-analytics"))
    implementation("org.springframework.boot:spring-boot-starter-jackson")
}
