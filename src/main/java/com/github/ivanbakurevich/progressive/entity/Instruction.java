package com.github.ivanbakurevich.progressive.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "instructions", uniqueConstraints = {
        @UniqueConstraint(name = "uc_instructions_exercise_details_step", columnNames = {
                "exercise_details_id", "step_number"
        })
})
public class Instruction extends BaseEntity {

    @ManyToOne
    @JoinColumn(name = "exercise_details_id", nullable = false)
    private ExerciseDetails exerciseDetails;

    @Column(name = "step_number", nullable = false)
    private Integer stepNumber;

    @Column(name = "content", nullable = false, length = 1000)
    private String content;
}
