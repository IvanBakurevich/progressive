package com.github.ivanbakurevich.progressive.discovery;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

@SpringBootApplication
@EnableEurekaServer
//TODO избавиться от eureka в пользу k8s discovery (gateway lb, swagger-aggregator правки)
public class ProgressiveDiscoveryServerApplication {

	public static void main(String[] args) {
		SpringApplication.run(ProgressiveDiscoveryServerApplication.class, args);
	}

}
