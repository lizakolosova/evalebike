plugins {
    java
    id("org.springframework.boot") version "3.4.2"
    id("io.spring.dependency-management") version "1.1.7"
}

group = "kdg.be"
version = "0.0.1-SNAPSHOT"

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

configurations {
    compileOnly {
        extendsFrom(configurations.annotationProcessor.get())
    }
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-thymeleaf")
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.postgresql:postgresql:42.7.2")
    compileOnly("org.projectlombok:lombok")
    developmentOnly("org.springframework.boot:spring-boot-docker-compose")
    annotationProcessor("org.projectlombok:lombok")
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")


    implementation ("org.springframework.boot:spring-boot-starter-validation")
    implementation ("jakarta.validation:jakarta.validation-api:3.0.2")

    // MapStruct
    implementation("org.mapstruct:mapstruct:1.6.3")
    annotationProcessor("org.mapstruct:mapstruct-processor:1.6.3")

    // 🔐 Spring Security for Authentication & Authorization
    implementation("org.springframework.boot:spring-boot-starter-security")
    implementation ("org.thymeleaf.extras:thymeleaf-extras-springsecurity6")
    // 🔐 Password Encoding (BCrypt)
    implementation("org.springframework.security:spring-security-crypto")
    implementation ("org.thymeleaf.extras:thymeleaf-extras-springsecurity6")
    // Spring Boot Actuator (Optional - for monitoring and security insights)
    implementation("org.springframework.boot:spring-boot-starter-actuator")



}

tasks.withType<Test> {
    useJUnitPlatform()
}
