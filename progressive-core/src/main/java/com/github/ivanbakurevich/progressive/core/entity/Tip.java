package com.github.ivanbakurevich.progressive.core.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "tips")
public class Tip extends BaseEntity {

    @ManyToOne
    @JoinColumn(name = "exercise_details_id", nullable = false)
    private ExerciseDetails exerciseDetails;

    @Column(name = "content", nullable = false, length = 500)
    private String content;

}
