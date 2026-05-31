package com.github.ivanbakurevich.progressive.core.repository;

import com.github.ivanbakurevich.progressive.core.entity.Workout;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface WorkoutRepository extends JpaRepository<Workout, Long>, JpaSpecificationExecutor<Workout> {
    @EntityGraph(attributePaths = {
            "equipment",
            "items",
            "items.exercise",
            "items.sets"
    })
    Optional<Workout> findWithFullDetailsById(Long id);
}
