package com.github.ivanbakurevich.progressive.core.repository;

import com.github.ivanbakurevich.progressive.core.entity.Exercise;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Collection;
import java.util.List;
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

    @EntityGraph(attributePaths = {"equipment", "muscleGroups"})
    List<Exercise> findAllWithEquipmentMuscleGroupsByIdIn(Collection<Long> ids);

    boolean existsByName(String name);
}
