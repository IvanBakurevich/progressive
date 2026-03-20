package com.github.ivanbakurevich.progressive.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "exercise_details")
public class ExerciseDetails extends BaseEntity {

    @OneToOne(mappedBy = "details")
    private Exercise exercise;

    @Column(name = "description")
    private String description;

    @OneToMany(mappedBy = "exerciseDetails", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Instruction> instructions = new HashSet<>();

    @OneToMany(mappedBy = "exerciseDetails", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Tip> tips = new HashSet<>();

    @Column(name = "image_url", length = 500)
    private String imageUrl;

    @Column(name = "video_url", length = 500)
    private String videoUrl;
}
