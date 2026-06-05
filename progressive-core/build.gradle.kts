dependencyManagement {
    imports {
        mavenBom(libs.spring.cloud.dependencies.get().toString())
    }
}

dependencies {
    compileOnly(libs.lombok)
    annotationProcessor(libs.lombok)
    annotationProcessor(libs.mapstruct.processor)

    implementation(libs.mapstruct)
    implementation(libs.spring.boot.starter.web)
    implementation(libs.spring.boot.starter.validation)
    implementation(libs.spring.boot.starter.data.jpa)
    implementation(libs.spring.boot.starter.actuator)
    implementation(libs.spring.boot.starter.flyway)
    implementation(libs.spring.boot.starter.oauth2.resource.server)
    implementation(libs.spring.cloud.starter.netflix.eureka.client)
    implementation(libs.springdoc.openapi.starter.webmvc.ui)
    implementation(libs.flyway.database.postgresql)
    implementation(libs.micrometer.prometheus)
    implementation("org.springframework.boot:spring-boot-starter-cache")
    implementation("org.springframework.boot:spring-boot-starter-data-redis")

    runtimeOnly(libs.postgresql)

    testCompileOnly(libs.lombok)
    testAnnotationProcessor(libs.lombok)

    testImplementation(libs.spring.boot.starter.test)
    testImplementation(libs.spring.boot.starter.data.jpa.test)
    testImplementation(libs.spring.boot.webtestclient)
    testImplementation(libs.spring.boot.testcontainers)
    testImplementation(libs.testcontainers.junit.jupiter)
    testImplementation(libs.testcontainers.postgresql)
    testImplementation(libs.instancio.junit)

    testRuntimeOnly(libs.h2)
}

tasks {

    withType<Test> {
        testClassesDirs = sourceSets["test"].output.classesDirs
        classpath = sourceSets["test"].runtimeClasspath

        systemProperty("user.language", "en")
    }

    named<Test>("test") {
        useJUnitPlatform {
            excludeTags.add("e2e")
        }
        systemProperty("user.language", "en")
    }

    register<Test>("integrationTest") {
        group = "verification"
        useJUnitPlatform {
            includeTags.add("integration")
        }
    }

    named<JacocoReport>("jacocoTestReport") {
        dependsOn(named("test"), named("integrationTest"))
        reports {
            xml.required.set(true)
            html.required.set(true)
        }
    }
}
