package com.github.ivanbakurevich.progressive.repository;

import com.github.ivanbakurevich.progressive.entity.Workout;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;
import java.util.stream.Stream;

public interface WorkoutRepository extends JpaRepository<Workout, Long>, JpaSpecificationExecutor<Workout> {
    @EntityGraph(attributePaths = {
            "equipment",
            "items",
            "items.exercise",
            "items.sets"
    })
    Optional<Workout> findWithFullDetailsById(Long id);
}
