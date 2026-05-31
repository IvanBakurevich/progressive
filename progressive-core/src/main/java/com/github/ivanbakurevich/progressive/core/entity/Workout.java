package com.github.ivanbakurevich.progressive.core.entity;

import com.github.ivanbakurevich.progressive.core.enums.DifficultyLevel;
import com.github.ivanbakurevich.progressive.core.enums.MuscleGroup;
import com.github.ivanbakurevich.progressive.core.enums.WorkoutStatus;
import com.github.ivanbakurevich.progressive.core.enums.WorkoutType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.BatchSize;

import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "workouts")
public class Workout extends BaseEntity {

    /**
     * Название тренировки (например, "Грудь + Трицепс", "Жиросжигающая №1")
     */
    @Column(name = "name", nullable = false)
    private String name;

    /**
     * Подробное описание программы, рекомендации или инвентарь
     */
    @Column(name = "description", length = 2048)
    private String description;

    /**
     * Тип выполнения: CLASSIC (упражнения по порядку) или CIRCUIT (круговая тренировка)
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private WorkoutType type;

    /**
     * Сложность тренировки
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "difficulty", nullable = false)
    private DifficultyLevel difficulty;

    /**
     * Статус публикации: DRAFT (в работе), PUBLISHED (видна всем), ARCHIVED (скрыта)
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private WorkoutStatus status;

    @BatchSize(size = 20)
    @ManyToMany
    @JoinTable(
            name = "workout_equipment",
            joinColumns = @JoinColumn(name = "workout_id"),
            inverseJoinColumns = @JoinColumn(name = "equipment_id")
    )
    private Set<Equipment> equipment = new HashSet<>();

    @BatchSize(size = 20)
    @ElementCollection(targetClass = MuscleGroup.class)
    @CollectionTable(
            name = "workout_muscle_groups",
            joinColumns = @JoinColumn(name = "workout_id")
    )
    @Column(name = "muscle_group", nullable = false)
    @Enumerated(EnumType.STRING)
    private Set<MuscleGroup> muscleGroups = new HashSet<>();

    /**
     * Список упражнений в этой тренировке, отсортированный по полю position
     */
    @BatchSize(size = 20)
    @OneToMany(mappedBy = "workout", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("position ASC")
    private Set<WorkoutItem> items = new LinkedHashSet<>();

}
