package com.github.ivanbakurevich.progressive.repository;

import com.github.ivanbakurevich.progressive.entity.Exercise;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface ExerciseRepository extends JpaRepository<Exercise, Long>, JpaSpecificationExecutor<Exercise> {

    @EntityGraph(attributePaths = {
            "muscleGroups",
            "allowedPhases",
            "equipment",
            "details",
            "details.instructions",
            "details.tips"
    })
    Optional<Exercise> findWithFullDetailsById(Long id);

    boolean existsByName(String name);
}
