plugins {
    alias(libs.plugins.spring.boot) apply false
    alias(libs.plugins.spring.dependency.management) apply false
}

subprojects {
    group = "com.github.ivanbakurevich"
    version = "0.0.1-SNAPSHOT"

    apply(plugin = "java")
    apply(plugin = "jacoco")
    apply(plugin = "org.springframework.boot")
    apply(plugin = "io.spring.dependency-management")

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
}
