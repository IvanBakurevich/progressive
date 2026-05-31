package com.github.ivanbakurevich.progressive.core.discovery;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

@SpringBootApplication
@EnableEurekaServer
public class ProgressiveDiscoveryServerApplication {

	public static void main(String[] args) {
		SpringApplication.run(ProgressiveDiscoveryServerApplication.class, args);
	}

}
