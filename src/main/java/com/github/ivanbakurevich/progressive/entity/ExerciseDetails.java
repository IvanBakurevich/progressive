package com.github.ivanbakurevich.progressive.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "exercise_details")
public class ExerciseDetails extends BaseEntity {

    @OneToOne(mappedBy = "details")
    private Exercise exercise;

    @Column(name = "description", length = 2048)
    private String description;

    @OneToMany(mappedBy = "exerciseDetails", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Instruction> instructions = new HashSet<>();

    @OneToMany(mappedBy = "exerciseDetails", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Tip> tips = new HashSet<>();

    @Column(name = "image_url", length = 500)
    private String imageUrl;

    @Column(name = "video_url", length = 500)
    private String videoUrl;

    public void setInstructions(Set<Instruction> instructions) {
        this.instructions = instructions;
        if (instructions != null) {
            instructions.forEach(instruction -> instruction.setExerciseDetails(this));
        }
    }

    public void setTips(Set<Tip> tips) {
        this.tips = tips;
        if (tips != null) {
            tips.forEach(tip -> tip.setExerciseDetails(this));
        }
    }
}
