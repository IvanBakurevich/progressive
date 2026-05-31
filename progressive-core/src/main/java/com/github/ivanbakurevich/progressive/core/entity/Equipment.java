package com.github.ivanbakurevich.progressive.core.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "equipments")
public class Equipment extends BaseEntity {

    @Column(unique = true, nullable = false)
    private String name;

    @Column(name = "description")
    private String description;
}
