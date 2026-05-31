package com.github.ivanbakurevich.progressive.core.config.properties;

import jakarta.annotation.PostConstruct;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.annotation.Validated;

@Getter
@Setter
@Validated
@Slf4j
@Configuration
//TODO change app -> progressive
@ConfigurationProperties(prefix = "app.workout.difficulty")
public class WorkoutDifficultyProperties {

    /** Weight value assigned to BEGINNER exercises. Default: 0.0 */
    @PositiveOrZero
    private Double beginnerWeight = 0.0;

    /** Weight value assigned to INTERMEDIATE exercises. Default: 1.0 */
    @PositiveOrZero
    private Double intermediateWeight = 1.0;

    /** Weight value assigned to ADVANCED exercises. Default: 2.0 */
    @PositiveOrZero
    private Double advancedWeight = 2.0;

    /** Average weight threshold to classify workout as INTERMEDIATE. Default: 0.7 */
    @PositiveOrZero
    private Double intermediateThreshold = 0.7;

    /** Average weight threshold to classify workout as ADVANCED. Default: 1.5 */
    @PositiveOrZero
    private Double advancedThreshold = 1.7;

    @PostConstruct
    public void logConfig() {
        log.info("Workout Difficulty Configuration loaded: weights[BEGINNER: {}, INTERMEDIATE: {}, ADVANCED: {}], " +
                        "thresholds[INTERMEDIATE: {}, ADVANCED: {}]",
                beginnerWeight, intermediateWeight, advancedWeight,
                intermediateThreshold, advancedThreshold);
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


