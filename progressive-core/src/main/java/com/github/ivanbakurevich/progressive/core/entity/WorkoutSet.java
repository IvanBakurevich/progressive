package com.github.ivanbakurevich.progressive.core.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.AssertTrue;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "workout_sets", uniqueConstraints = {
        @UniqueConstraint(name = "uc_workout_set_position", columnNames = {"workout_item_id", "position"})
})
public class WorkoutSet extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "workout_item_id", nullable = false)
    private WorkoutItem workoutItem;

    /**
     * Номер подхода в рамках упражнения. Уникален для этого workout_item_id
     */
    @Column(name = "position", nullable = false)
    private Integer position;

    /**
     * Рабочий вес в кг (может быть дробным, например 17.5)
     */
    @Column(name = "weight")
    private Double weight;

    /**
     * Кол-во повторений
     */
    @Column(name = "reps")
    private Integer reps;

    /**
     * Длительность в секундах (для статики или бега)
     */
    @Column(name = "duration")
    private Integer duration;

    /**
     * Дистанция (м). Для бега/плавания
     */
    @Column(name = "distance")
    private Integer distance;

    /**
     * Флаг выполнения до отказа (заменяет целевой показатель reps/duration/distance)
     */
    @Column(name = "is_to_failure", nullable = false)
    private boolean toFailure = false;

    /**
     * Время отдыха (сек) ПОСЛЕ этого подхода
     */
    @Column(name = "rest_time")
    private Integer restTime;

    /**
     * Проверка консистентности: хотя бы один из параметров нагрузки должен быть задан.
     * Вес (weight) может быть 0 или null, но reps/duration/distance/toFailure определяют суть.
     */
    @AssertTrue(message = "At least one performance metric (reps, duration, distance or toFailure) must be specified")
    public boolean hasAtLeastOnePerformanceMetric() {
        return reps != null || duration != null || distance != null || toFailure;
    }
}
