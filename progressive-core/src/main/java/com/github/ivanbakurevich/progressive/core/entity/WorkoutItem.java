package com.github.ivanbakurevich.progressive.core.entity;

import com.github.ivanbakurevich.progressive.core.enums.TrainingPhase;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "workout_items", uniqueConstraints = {
        @UniqueConstraint(name = "uc_workout_item_position", columnNames = {"workout_id", "position"})
})
public class WorkoutItem extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "workout_id", nullable = false)
    private Workout workout;

    /** Ссылка на конкретное упражнение из справочника */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "exercise_id", nullable = false)
    private Exercise exercise;

    /** Порядковый номер в тренировке. Уникален в рамках одного workout_id */
    @Column(name = "position", nullable = false)
    private Integer position;

    /** Блок тренировки: WARM_UP, MAIN, ACCESSORY, COOLDOWN */
    @Enumerated(EnumType.STRING)
    @Column(name = "phase", nullable = false)
    private TrainingPhase phase;

    @OneToMany(mappedBy = "workoutItem", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("position ASC")
    private Set<WorkoutSet> sets = new LinkedHashSet<>();
}
