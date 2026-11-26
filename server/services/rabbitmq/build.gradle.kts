plugins {
    `java-library`
}

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-webmvc")
    implementation("org.springframework.boot:spring-boot-starter-data-jdbc")
    implementation("org.springframework.boot:spring-boot-starter-aspectj")
    implementation("com.rabbitmq:amqp-client:5.37.0")

    testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
}
