package com.github.ivanbakurevich.progressive.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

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
    private List<Instruction> instructions = new ArrayList<>();

    @OneToMany(mappedBy = "exerciseDetails", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Tip> tips = new ArrayList<>();

    @Column(name = "image_url", length = 500)
    private String imageUrl;

    @Column(name = "video_url", length = 500)
    private String videoUrl;
}
