package com.github.ivanbakurevich.progressive.core.swagger.aggregator;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ProgressiveOpenapiAggregatorApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProgressiveOpenapiAggregatorApplication.class, args);
    }

}
