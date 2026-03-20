package com.github.ivanbakurevich.progressive.entity;

import com.github.ivanbakurevich.progressive.enums.DifficultyLevel;
import com.github.ivanbakurevich.progressive.enums.ExerciseType;
import com.github.ivanbakurevich.progressive.enums.MuscleGroup;
import com.github.ivanbakurevich.progressive.enums.TrainingPhase;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.BatchSize;

import java.util.HashSet;
import java.util.Set;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "exercises")
public class Exercise extends BaseEntity {

    @Column(name = "name", unique = true, nullable = false)
    private String name;

    @Column(name = "type")
    @Enumerated(EnumType.STRING)
    private ExerciseType type;

    @BatchSize(size = 30)
    @ElementCollection(targetClass = MuscleGroup.class)
    @CollectionTable(
            name = "exercise_muscle_groups",
            joinColumns = @JoinColumn(name = "exercise_id")
    )
    @Column(name = "muscle_group", nullable = false)
    @Enumerated(EnumType.STRING)
    private Set<MuscleGroup> muscleGroups = new HashSet<>();

    @ElementCollection(targetClass = TrainingPhase.class)
    @CollectionTable(
            name = "exercise_allowed_phases",
            joinColumns = @JoinColumn(name = "exercise_id")
    )
    @Column(name = "training_phase", nullable = false)
    @Enumerated(EnumType.STRING)
    private Set<TrainingPhase> allowedPhases = new HashSet<>();

    @ManyToMany
    @JoinTable(
            name = "exercise_equipment",
            joinColumns = @JoinColumn(name = "exercise_id"),
            inverseJoinColumns = @JoinColumn(name = "equipment_id")
    )
    private Set<Equipment> equipment = new HashSet<>();

    @Column(name = "difficulty", nullable = false)
    @Enumerated(EnumType.STRING)
    private DifficultyLevel difficulty;

    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "details_id", nullable = false, unique = true)
    private ExerciseDetails details;

}
