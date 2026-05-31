package com.github.ivanbakurevich.progressive.core.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "instructions")
public class Instruction extends BaseEntity {

    @ManyToOne
    @JoinColumn(name = "exercise_details_id", nullable = false)
    private ExerciseDetails exerciseDetails;

    @Column(name = "step_number", nullable = false)
    private Integer stepNumber;

    @Column(name = "content", nullable = false, length = 1000)
    private String content;
}
