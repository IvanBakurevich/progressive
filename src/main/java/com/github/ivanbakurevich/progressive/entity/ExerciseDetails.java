package com.github.ivanbakurevich.progressive.entity;

import com.github.ivanbakurevich.progressive.enums.ParameterKey;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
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

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "default_parameters", columnDefinition = "jsonb")
    private Map<ParameterKey, Object> defaultParameters = new HashMap<>();
}
