package com.github.ivanbakurevich.progressive.core.config.properties;

import jakarta.annotation.PostConstruct;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

@Getter
@Setter
@ToString
@Validated
@Slf4j
@Component
@ConfigurationProperties(prefix = WorkoutDifficultyProperties.PREFIX)
public class WorkoutDifficultyProperties {

    public static final String PREFIX = "progressive.workout.difficulty";

    /**
     * Weight value assigned to BEGINNER exercises
     */
    @NotNull
    @PositiveOrZero
    private Double beginnerWeight = 0.0;

    /**
     * Weight value assigned to INTERMEDIATE exercises
     */
    @NotNull
    @PositiveOrZero
    private Double intermediateWeight = 1.0;

    /**
     * Weight value assigned to ADVANCED exercises
     */
    @NotNull
    @PositiveOrZero
    private Double advancedWeight = 2.0;

    /**
     * Average weight threshold to classify workout as INTERMEDIATE
     */
    @NotNull
    @PositiveOrZero
    private Double intermediateThreshold = 0.7;

    /**
     * Average weight threshold to classify workout as ADVANCED
     */
    @NotNull
    @PositiveOrZero
    private Double advancedThreshold = 1.7;

    //TODO избавиться от логгировани в конфигах. Если нужно, сделать единую точку, которая логгирует нужные настройки старта приложения
    @PostConstruct
    public void logConfig() {
        log.info("Loaded configuration: {}", this);
    }

    @AssertTrue(message = "Difficulty weights and thresholds must follow the order: " +
            "beginner <= intermediate_threshold <= intermediate <= advanced_threshold <= advanced")
    public boolean isValidChain() {
        return beginnerWeight <= intermediateThreshold
                && intermediateThreshold <= intermediateWeight
                && intermediateWeight <= advancedThreshold
                && advancedThreshold <= advancedWeight;
    }
}


