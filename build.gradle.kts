group = "com.github.ivanbakurevich"
version = "0.0.1-SNAPSHOT"

val lombokVersion = "1.18.42"
val mapstructVersion = "1.6.3"
val flywayVersion = "12.1.0"
val postgreDriverVersion = "42.7.3"
val h2DriverVersion = "2.2.224"
val springdocVersion = "3.0.2"
val instancioVersion = "5.5.1"


plugins {
    java
    jacoco
    id("org.springframework.boot") version "4.0.3"
    id("io.spring.dependency-management") version "1.1.7"
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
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
    compileOnly("org.projectlombok:lombok:$lombokVersion")
    annotationProcessor("org.projectlombok:lombok:$lombokVersion")
    annotationProcessor("org.mapstruct:mapstruct-processor:$mapstructVersion")


    implementation("org.mapstruct:mapstruct:$mapstructVersion")
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:$springdocVersion")
    implementation("org.springframework.boot:spring-boot-starter-actuator")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-flyway")
    implementation("org.flywaydb:flyway-database-postgresql:${flywayVersion}")
    implementation("io.micrometer:micrometer-registry-prometheus")

    runtimeOnly("org.postgresql:postgresql:$postgreDriverVersion")

    testCompileOnly("org.projectlombok:lombok:$lombokVersion")
    testAnnotationProcessor("org.projectlombok:lombok:$lombokVersion")

    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.springframework.boot:spring-boot-starter-data-jpa-test")
    testImplementation("org.springframework.boot:spring-boot-webtestclient")
    testImplementation("org.springframework.boot:spring-boot-testcontainers")
    testImplementation("org.testcontainers:testcontainers-junit-jupiter")
    testImplementation("org.testcontainers:testcontainers-postgresql")
    testImplementation("org.instancio:instancio-junit:$instancioVersion")

    testRuntimeOnly("com.h2database:h2:$h2DriverVersion")
}

jacoco {
    toolVersion = "0.8.14"
}

tasks {
    withType<Test> {
        testClassesDirs = sourceSets["test"].output.classesDirs
        classpath = sourceSets["test"].runtimeClasspath
        systemProperty("user.language", "en")
    }

    test {
        useJUnitPlatform {
            excludeTags.add("e2e")
        }
    }

    register<Test>("integrationTest") {
        group = "verification"
        description = "Runs all integration tests including E2E"
        useJUnitPlatform {
            includeTags.add("integration")
        }
    }

    jacocoTestReport {
        dependsOn(test, named("integrationTest"))
        reports {
            xml.required.set(true) // для Sonar
            html.required.set(true)
        }
    }
}
