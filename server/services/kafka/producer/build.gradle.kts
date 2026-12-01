plugins {
    `java-library`
}

dependencies {
    implementation(project(":server:services:kafka:config"))
    implementation("org.springframework.boot:spring-boot-starter-data-jdbc")
    implementation("org.springframework.boot:spring-boot-starter-aspectj")
    implementation("org.springframework.boot:spring-boot-starter-jackson")
}
