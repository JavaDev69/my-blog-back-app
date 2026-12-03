plugins {
    java
    war
}

group = "ru.yandex.practicum"
version = "0.0.1-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    annotationProcessor(libs.lombok)
    annotationProcessor(libs.mapstructProcessor)
    annotationProcessor(libs.lombokMapstructBinding)

    runtimeOnly(libs.postgresql)

    testImplementation(libs.junit.jupiter)
    testImplementation(libs.h2database)

    testRuntimeOnly(libs.junit.platform.launcher)

    implementation(platform(libs.spring.bom))
    implementation(platform(libs.jackson.bom))
    implementation(libs.guava)
    implementation(libs.spring.webmvc)
    implementation(libs.spring.data.jdbc)
    implementation(libs.servlet.api)
    implementation(libs.jackson.databind)
    implementation(libs.jackson.core)
    implementation(libs.jackson.annotations)
    implementation(libs.mapstruct)
    implementation(libs.lombok)
    implementation(libs.hibernate.validator)


    providedCompile(libs.jakarta.validation.api)
}

// Apply a specific Java toolchain to ease working on different environments.
java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

tasks.named<Test>("test") {
    // Use JUnit Platform for unit tests.
    useJUnitPlatform()
}
