plugins {
    `java-library`
}

dependencies {
    api(project(":server:services:kafka:producer"))
    api("org.springframework.boot:spring-boot-starter-data-jdbc")
}
