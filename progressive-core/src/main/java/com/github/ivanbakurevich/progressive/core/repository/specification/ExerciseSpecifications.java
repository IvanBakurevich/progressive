package com.github.ivanbakurevich.progressive.core.repository.specification;

import com.github.ivanbakurevich.progressive.core.dto.ExerciseFilter;
import com.github.ivanbakurevich.progressive.core.entity.Exercise;
import com.github.ivanbakurevich.progressive.core.enums.DifficultyLevel;
import com.github.ivanbakurevich.progressive.core.enums.ExerciseType;
import com.github.ivanbakurevich.progressive.core.enums.MuscleGroup;
import lombok.experimental.UtilityClass;
import org.springframework.data.jpa.domain.Specification;

import java.util.Objects;
import java.util.Set;
import java.util.stream.Stream;

@UtilityClass
public class ExerciseSpecifications {

    //TODO typesafe

    public Specification<Exercise> fromFilter(ExerciseFilter filter) {
        if (filter == null) {
            return Specification.unrestricted();
        }

        return Stream.of(
                        ExerciseSpecifications.hasExerciseType(filter.type()),
                        ExerciseSpecifications.hasDifficultyLevel(filter.difficulty()),
                        ExerciseSpecifications.nameLike(filter.name()),
                        ExerciseSpecifications.hasAnyMuscleGroup(filter.muscleGroups())
                )
                .filter(Objects::nonNull)
                .reduce(Specification.unrestricted(), Specification::and);
    }

    public Specification<Exercise> hasExerciseType(ExerciseType type) {
        return (root, query, criteriaBuilder) ->
                type == null ? null : criteriaBuilder.equal(root.get("type"), type);
    }

    public Specification<Exercise> hasDifficultyLevel(DifficultyLevel difficultyLevel) {
        return (root, query, criteriaBuilder) ->
                difficultyLevel == null ? null : criteriaBuilder.equal(root.get("difficulty"), difficultyLevel);
    }

    public Specification<Exercise> hasAnyMuscleGroup(Set<MuscleGroup> muscleGroups) {
        return (root, query, criteriaBuilder) -> {
            if (muscleGroups == null || muscleGroups.isEmpty()) {
                return null;
            }
            query.distinct(true);
            return root.join("muscleGroups").in(muscleGroups);
        };
    }

    public Specification<Exercise> nameLike(String name) {
        return (root, query, criteriaBuilder) ->
                (name == null || name.isBlank()) ? null :
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("name")), "%" + name.toLowerCase() + "%");
    }
}
