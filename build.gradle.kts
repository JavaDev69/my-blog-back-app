plugins {
    java
    war
    id("io.freefair.aspectj.post-compile-weaving") version "9.8.3"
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
    compileOnly(libs.lombok)
    testAnnotationProcessor(libs.lombok)
    testCompileOnly(libs.lombok)

    testImplementation(libs.junit.jupiter)
    testImplementation(libs.h2database)
    testImplementation(libs.spring.test)
    testImplementation(libs.mockito.core)
    testImplementation(libs.mockito.junit.jupiter)
    testImplementation(libs.hamcrest)
    testImplementation(libs.json.path)

    testRuntimeOnly(libs.junit.platform.launcher)

    implementation(platform(libs.spring.bom))
    implementation(platform(libs.jackson.bom))
    implementation(libs.spring.webmvc)
    implementation(libs.spring.data.jdbc)
    providedCompile(libs.servlet.api)
    implementation(libs.jackson.databind)
    implementation(libs.jackson.core)
    implementation(libs.jackson.annotations)
    implementation(libs.mapstruct)
    implementation(libs.hibernate.validator)
    implementation(libs.jakarta.validation.api)
    implementation(libs.aspectjrt)
    implementation(libs.aspectjweaver)
    implementation(libs.logback.classic)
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
