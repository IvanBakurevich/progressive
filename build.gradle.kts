plugins {
    alias(libs.plugins.spring.boot) apply false
    alias(libs.plugins.spring.dependency.management) apply false
    alias(libs.plugins.sonar)
}

sonar {
    properties {
        property("sonar.projectKey", "progressive")
        property("sonar.organization", "bakurevich-ivan")
        property("sonar.projectName", "Progressive Microservices")
    }
}

subprojects {
    group = "com.github.ivanbakurevich"
    version = "0.0.1-SNAPSHOT"

    apply(plugin = "java")
    apply(plugin = "jacoco")
    apply(plugin = "org.springframework.boot")
    apply(plugin = "io.spring.dependency-management")
    apply(plugin = "org.sonarqube")

    configure<JavaPluginExtension> {
        toolchain {
            languageVersion = JavaLanguageVersion.of(25)
        }
    }

    configurations {
        named("compileOnly") {
            extendsFrom(configurations.named("annotationProcessor").get())
        }
    }

    repositories {
        mavenCentral()
    }

    configure<JacocoPluginExtension> {
        toolVersion = "0.8.14"
    }

    sonar {
        properties {
            property("sonar.projectKey", project.name)
            property("sonar.projectName", project.name)

            property(
                "sonar.coverage.jacoco.xmlReportPaths",
                "${layout.buildDirectory.get().asFile}/reports/jacoco/test/jacocoTestReport.xml"
            )
//            property("sonar.coverage.exclusions", "**/dto/*.java,**/entity/*.java,src/test/**")
        }
    }
}
