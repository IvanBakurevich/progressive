package com.github.ivanbakurevich.progressive.swagger.aggregator;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ProgressiveSwaggerAggregatorApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProgressiveSwaggerAggregatorApplication.class, args);
    }

}
