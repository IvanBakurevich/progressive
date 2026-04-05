dependencyManagement {
    imports {
        mavenBom(libs.spring.cloud.dependencies.get().toString())
    }
}

dependencies {
    compileOnly(libs.lombok)
    annotationProcessor(libs.lombok)

    implementation("io.swagger.parser.v3:swagger-parser:2.1.39")
    implementation(libs.springdoc.openapi.starter.webflux.ui)
    implementation("org.springframework.cloud:spring-cloud-starter-gateway-server-webflux")
    implementation("org.springframework.boot:spring-boot-starter-oauth2-client")
    implementation("org.springframework.boot:spring-boot-starter-security")
    implementation(libs.spring.boot.starter.actuator)
    implementation(libs.micrometer.prometheus)

    testCompileOnly(libs.lombok)
    testAnnotationProcessor(libs.lombok)
}
