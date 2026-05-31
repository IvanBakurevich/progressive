dependencyManagement {
	imports {
		mavenBom(libs.spring.cloud.dependencies.get().toString())
	}
}

dependencies {
	compileOnly(libs.lombok)
	annotationProcessor(libs.lombok)

	implementation(libs.spring.cloud.starter.netflix.eureka.server)
	implementation(libs.spring.boot.starter.actuator)
	implementation(libs.micrometer.prometheus)


	testCompileOnly(libs.lombok)
	testAnnotationProcessor(libs.lombok)

	testImplementation(libs.spring.boot.starter.test)
}

tasks.test {
	useJUnitPlatform()
}
